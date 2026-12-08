// SPDX-License-Identifier: MIT
// BL2 ECHO gesture prototype. Call only on game thread; monotonic milliseconds.
// Keep existing input unchanged unless a verified fast-travel bridge is installed.
#ifndef VAULT_ECHO_GESTURE_H
#define VAULT_ECHO_GESTURE_H
#include <stdint.h>
#define VAULT_ECHO_HOLD_MS 1500u

typedef enum { VAULT_ECHO_NONE, VAULT_ECHO_SHORT, VAULT_ECHO_TRAVEL } vault_echo_action;
typedef struct { uint64_t start_ms; unsigned state; } vault_echo_gesture;
// state: 0 idle, 1 armed, 2 consumed, 3 cancelled (wait for release).
// Pass ready=0 on pause, disconnect, menu transition, or invalid player context.
// A short action is a request for the original ECHO, not a HID pulse.
static inline vault_echo_action vault_echo_step(vault_echo_gesture *g,
                                                uint64_t now_ms, int down, int ready) {
    if (!ready) { g->state = down ? 3u : 0u; return VAULT_ECHO_NONE; }
    if (g->state == 3u || g->state == 2u) {
        if (!down) g->state = 0;
        return VAULT_ECHO_NONE;
    }
    if (g->state == 0u) {
        if (down) { g->start_ms = now_ms; g->state = 1u; }
        return VAULT_ECHO_NONE;
    }
    if (now_ms < g->start_ms) { g->state = down ? 3u : 0u; return VAULT_ECHO_NONE; }
    if (now_ms - g->start_ms >= VAULT_ECHO_HOLD_MS) {
        g->state = down ? 2u : 0u;
        return VAULT_ECHO_TRAVEL;
    }
    if (!down) { g->state = 0; return VAULT_ECHO_SHORT; }
    return VAULT_ECHO_NONE;
}
#endif
