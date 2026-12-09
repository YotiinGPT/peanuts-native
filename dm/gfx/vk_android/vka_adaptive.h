#ifndef VKA_ADAPTIVE_H
#define VKA_ADAPTIVE_H
#include "vka_efficiency.h"
/* A policy only: the existing encoder keeps all command order and flushes. */
enum { VKA_ENC_NORMAL, VKA_ENC_PRESSURE, VKA_ENC_ECO };
typedef struct { int mode, good; } vka_adaptive;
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
static inline int vkeff_fast_bad(double budget, double elapsed) {
    return !(budget>=16.0 && budget<=17.5) || elapsed>budget*2.5;
}
#endif
