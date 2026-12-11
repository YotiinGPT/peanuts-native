#ifndef VKA_ADAPTIVE_H
#define VKA_ADAPTIVE_H
#include "vka_efficiency.h"
#include <stdint.h>
/* A policy only: the existing encoder keeps all command order and flushes. */
enum { VKA_ENC_NORMAL, VKA_ENC_PRESSURE, VKA_ENC_ECO };
typedef struct { int mode, good, bad; } vka_adaptive;
static inline int vka_window_valid(double fps, double gpu90, double span90, double rec, int samples) {
    return samples >= 60 && fps > 0 && fps <= 240 &&
           gpu90 > 0 && gpu90 <= 1000 && span90 > 0 && span90 <= 1000 &&
           rec > 0 && rec <= 1000;
}
static inline int vka_adaptive_step(vka_adaptive *s, double fps, double gpu90, double span90, double rec, int samples) {
    if (!vka_window_valid(fps,gpu90,span90,rec,samples)) { s->mode=VKA_ENC_NORMAL; s->good=0; }
    else if (fps < 58.8 || rec > 10.5 || span90 > 18.5) { s->mode=VKA_ENC_PRESSURE; s->good=0; }
    else if (fps >= 59.4 && gpu90 <= 12.0 && span90 <= 16.67 && rec <= 8.0) {
        if (s->good < 2) ++s->good;
        if (s->good >= 2) s->mode=VKA_ENC_ECO;
        else s->mode=VKA_ENC_NORMAL;
    } else { s->mode=VKA_ENC_NORMAL; s->good=0; }
    return s->mode;
}
/* V2: a long recording-to-GPU-end span is evidence of pipeline latency,
 * not by itself a missed present. Do not shrink batches for healthy delivered
 * FPS, or when GPU time suggests a GPU-bound window. Require two consecutive
 * CPU-pressure windows (one for a severe FPS drop). Leave pressure immediately
 * when the actual delivered rate recovers. Eco retains the original strict
 * two-window entry conditions. No resource ordering changes. */
static inline int vka_adaptive_step2(vka_adaptive *s, double fps, double gpu90, double span90, double rec, int samples) {
    if (!vka_window_valid(fps,gpu90,span90,rec,samples)) {
        *s=(vka_adaptive){0}; return s->mode;
    }
    int cpu_pressure=fps<58.8 && gpu90<=12.5 && (rec>8.5 || span90>18.5);
    if (cpu_pressure) {
        s->good=0;
        if (s->bad<2) ++s->bad;
        s->mode=(fps<55.0 || s->bad>=2) ? VKA_ENC_PRESSURE : VKA_ENC_NORMAL;
    } else {
        s->bad=0;
        if (fps>=59.4 && gpu90<=12.0 && span90<=16.67 && rec<=8.0) {
            if (s->good<2) ++s->good;
            s->mode=s->good>=2 ? VKA_ENC_ECO : VKA_ENC_NORMAL;
        } else { s->good=0; s->mode=VKA_ENC_NORMAL; }
    }
    return s->mode;
}
/* V3: opt-in normalized policy for explicit 30/40/60 FPS windows.
 * Preserve V2 thresholds as fractions of the frame budget, not absolute ms.
 * Callers reset history on target changes. Never change frame rate or quality. */
static inline int vka_adaptive_step3(vka_adaptive *s, int target, double fps, double gpu90, double span90, double rec, int samples) {
    if ((target != 30 && target != 40 && target != 60) || !vka_window_valid(fps,gpu90,span90,rec,samples)) {
        *s=(vka_adaptive){0}; return s->mode;
    }
    double scale=target/60.0;
    return vka_adaptive_step2(s,fps/scale,gpu90*scale,span90*scale,rec*scale,samples);
}
/* Core 03: react only to measured encoder blocking, not GPU or I/O stalls.
 * At most four drained boundaries within 120ms, then 250ms cooldown.
 * No forced clocks, extra workers, changes to spin, or resource ordering. */
typedef struct { uint64_t last_ns, until_ns, cooldown_ns; unsigned remaining; } vka_burst;
static inline int vka_burst_step(vka_burst *b, uint64_t now, uint64_t wait_ns, int enabled) {
    if (!enabled || !now || now > UINT64_MAX-370000000ull ||
        (b->last_ns && (now < b->last_ns || now-b->last_ns > 500000000ull))) {
        *b=(vka_burst){0}; return 0;
    }
    b->last_ns=now;
    if (b->remaining && now >= b->until_ns) b->remaining=0;
    if (!b->remaining && now >= b->cooldown_ns && wait_ns >= 2000000ull && wait_ns < 100000000ull) {
        b->remaining=4; b->until_ns=now+120000000ull; b->cooldown_ns=now+370000000ull;
    }
    if (!b->remaining) return 0;
    --b->remaining; return 1;
}
/* Core 04: soft thermal guard, independent of the OS's hard thermal cap.
 * Headroom is a dimensionless vendor prediction, not degrees Celsius.
 * Experimental thresholds: enter at .60 or light thermal status, leave
 * after two cool windows at <= .50 with status NONE. Invalid data cannot
 * grant a low-spin mode. Never change FPS cap, CPU/GPU clocks or priority. */
enum { VKA_THERM_NO_BURST=1, VKA_THERM_LOW_SPIN=2 };
typedef struct { int warm, cool; } vka_thermal_guard;
static inline unsigned vka_thermal_step(vka_thermal_guard *s, int enabled, int status, double head,
        int target, double fps, double gpu90, double span90, double rec, int samples) {
    if (!enabled) { *s=(vka_thermal_guard){0}; return 0; }
    int known_head = head >= 0 && head <= 10;
    if (status < 0 && !known_head) { *s=(vka_thermal_guard){0}; return 0; }
    if (status >= 1 || (known_head && head >= .60)) { s->warm=1; s->cool=0; }
    else if (s->warm && status == 0 && known_head && head <= .50) {
        if (++s->cool >= 2) *s=(vka_thermal_guard){0};
    } else s->cool=0;
    if (!s->warm) return 0;
    unsigned flags=VKA_THERM_NO_BURST;
    if (status >= 0 && status < 3 && (target == 30 || target == 40 || target == 60) &&
        vka_window_valid(fps,gpu90,span90,rec,samples)) {
        double budget=1000.0/target;
        if (fps >= .99*target && gpu90 <= .80*budget && span90 <= 1.15*budget && rec <= .65*budget)
            flags |= VKA_THERM_LOW_SPIN;
    }
    return flags;
}
/* Core 07 battery policy: target 34–36 C, not a hard safety limit.
 * Timestamp in monotonic seconds; low 16 bits encode tenths + 201.
 * Invalid or stale readings never supply a battery hint. */
static inline uint64_t vka_battery_pack(uint64_t sec,int temp) {
    return temp >= -200 && temp <= 1000 ? (sec<<16)|(uint64_t)(temp+201) : 0;
}
static inline int vka_battery_read(uint64_t packed,uint64_t sec) {
    uint64_t at=packed>>16;
    if (!packed || sec<at || sec-at>45 || !(packed&65535) || (packed&65535)>1201) return -10000;
    return (int)(packed&65535)-201;
}
typedef struct { int warm, last, seen; uint64_t at; } vka_battery_guard;
static inline unsigned vka_battery_step(vka_battery_guard *s,int temp,uint64_t at,
        int target,double fps,double gpu90,double span90,double rec,int samples) {
    if (temp < -200 || temp > 1000) { *s=(vka_battery_guard){0}; return 0; }
    if (!s->seen || at != s->at) {
        int rising=s->seen && at>s->at && at-s->at<=60 && temp>=330 && temp-s->last>=5;
        if (temp>=340 || rising) s->warm=1;
        else if (temp<=325) s->warm=0;
        s->seen=1; s->at=at; s->last=temp;
    }
    if (!s->warm) return 0;
    unsigned flags=VKA_THERM_NO_BURST;
    /* A longer pipelined span alone does not mean missed presents.
     * Still require strict throughput and measured CPU/GPU slack. */
    if ((target==30 || target==40 || target==60) && vka_window_valid(fps,gpu90,span90,rec,samples)) {
        double budget=1000.0/target;
        if (fps>=.995*target && gpu90<=.75*budget && span90<=1.35*budget && rec<=.60*budget)
            flags|=VKA_THERM_LOW_SPIN;
    }
    return flags;
}
static inline int vka_thermal_spin(unsigned flags, int mode, int configured, int spin) {
    return (flags & VKA_THERM_LOW_SPIN) && mode != VKA_ENC_PRESSURE && configured == 100 && spin > 50 ? 50 : spin;
}
static inline int vka_adaptive_batch(int mode, int batch) {
    if (batch != 8192) return batch; /* preserve custom tuning */
    return mode == VKA_ENC_PRESSURE ? 4096 : mode == VKA_ENC_ECO ? 16384 : batch;
}
static inline int vka_adaptive_spin(int mode, int spin) {
    return mode == VKA_ENC_ECO && spin == 100 ? 50 : spin;
}
/* The new hint entry has slightly more tolerance for the pipelined span, but
 * demands GPU slack and real delivered FPS. Never alter the actual frame cap. */
static inline int vkeff_step2(vkeff_state *s, double budget, double fps, double gpu90, double span90, double rec, int samples) {
    if (!(budget >= 16.0 && budget <= 17.5) || !vka_window_valid(fps,gpu90,span90,rec,samples)) {
        *s = (vkeff_state){0}; return 0;
    }
    double rate=fps*budget/1000.0;
    int good=rate>=.99 && gpu90<=budget*.75 && span90<=budget*1.05 && rec<=budget*.65;
    int bad=rate<.98 || gpu90>budget*.85 || span90>budget*1.15 || rec>budget*.72;
    if (s->enabled) { if (bad) *s=(vkeff_state){0}; }
    else if (good) { if (++s->good >= 2) { s->enabled=1; s->good=0; } }
    else s->good=0;
    return s->enabled;
}
/* Diagnostic bitmask only. These are the SAME entry thresholds as step2;
 * never make the hint eligible merely to improve a benchmark. */
enum { VKEFF_BLOCK_INVALID=1, VKEFF_BLOCK_FPS=2, VKEFF_BLOCK_GPU=4,
       VKEFF_BLOCK_SPAN=8, VKEFF_BLOCK_RECORD=16 };
static inline unsigned vkeff_block2(double budget, double fps, double gpu90, double span90, double rec, int samples) {
    if (!(budget>=16.0 && budget<=17.5) || !vka_window_valid(fps,gpu90,span90,rec,samples))
        return VKEFF_BLOCK_INVALID;
    unsigned mask=0;
    if (fps*budget/1000.0<.99) mask|=VKEFF_BLOCK_FPS;
    if (gpu90>budget*.75) mask|=VKEFF_BLOCK_GPU;
    if (span90>budget*1.05) mask|=VKEFF_BLOCK_SPAN;
    if (rec>budget*.65) mask|=VKEFF_BLOCK_RECORD;
    return mask;
}
/* Core 06: actual delivered rate and CPU/GPU slack remain strict.
 * Recording-to-GPU-end spans include queue latency, so permit up to
 * 1.50 budgets on entry and 1.65 on exit, not unlimited latency.
 * Require two good windows and retain the fast present-interval release.
 * Only 60 Hz budget for now; preserve V2 as rollback. */
static inline unsigned vkeff_block3(double budget,double fps,double gpu90,double span90,double rec,int samples) {
    if (!(budget>=16.0 && budget<=17.5) || !vka_window_valid(fps,gpu90,span90,rec,samples))
        return VKEFF_BLOCK_INVALID;
    unsigned mask=0;
    if (fps*budget/1000.0<.995) mask|=VKEFF_BLOCK_FPS;
    if (gpu90>budget*.75) mask|=VKEFF_BLOCK_GPU;
    if (span90>budget*1.50) mask|=VKEFF_BLOCK_SPAN;
    if (rec>budget*.65) mask|=VKEFF_BLOCK_RECORD;
    return mask;
}
static inline int vkeff_step3(vkeff_state *s,double budget,double fps,double gpu90,double span90,double rec,int samples) {
    unsigned block=vkeff_block3(budget,fps,gpu90,span90,rec,samples);
    if (block & VKEFF_BLOCK_INVALID) { *s=(vkeff_state){0}; return 0; }
    if (s->enabled) {
        if (fps*budget/1000.0<.98 || gpu90>budget*.85 || span90>budget*1.65 || rec>budget*.72)
            *s=(vkeff_state){0};
    } else if (!block) {
        if (++s->good>=2) { s->enabled=1; s->good=0; }
    } else s->good=0;
    return s->enabled;
}
static inline int vkeff_fast_bad(double budget, double elapsed) {
    return !(budget>=16.0 && budget<=17.5) || elapsed>budget*2.5;
}
#endif
