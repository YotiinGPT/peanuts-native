#ifndef VKA_EFFICIENCY_H
#define VKA_EFFICIENCY_H
/* Conservative window-based power hint. No affinity, clock or frame cap changes. */
typedef struct { int enabled, good; } vkeff_state;
static inline int vkeff_step(vkeff_state *s, double budget, double fps,
                            double gpu90, double span90, double record_ms, int samples) {
    int valid = budget >= 14.0 && budget <= 19.0 && samples >= 60 &&
                fps > 0 && gpu90 > 0 && span90 > 0 && record_ms > 0;
    double rate = fps * budget / 1000.0;
    int safe = valid && rate >= .98 && gpu90 <= budget * .80 &&
               span90 <= budget && record_ms <= budget * .60;
    int bad = !valid || rate < .97 || gpu90 > budget * .90 ||
              span90 > budget * 1.15 || record_ms > budget * .75;
    if (s->enabled) {
        if (bad) { s->enabled = 0; s->good = 0; }
    } else if (safe) {
        if (++s->good >= 2) { s->enabled = 1; s->good = 0; }
    } else s->good = 0;
    return s->enabled;
}
#endif
