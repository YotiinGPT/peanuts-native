// SPDX-License-Identifier: MIT
#include "echo_gesture.h"
#include <assert.h>
#include <stdio.h>
int main(void) {
    vault_echo_gesture g = {0};
    assert(vault_echo_step(&g, 100, 1, 1) == VAULT_ECHO_NONE);
    assert(vault_echo_step(&g, 150, 0, 1) == VAULT_ECHO_SHORT);
    assert(vault_echo_step(&g, 200, 1, 1) == VAULT_ECHO_NONE);
    assert(vault_echo_step(&g, 1699, 1, 1) == VAULT_ECHO_NONE);
    assert(vault_echo_step(&g, 1700, 1, 1) == VAULT_ECHO_TRAVEL);
    assert(vault_echo_step(&g, 5200, 1, 1) == VAULT_ECHO_NONE);
    assert(vault_echo_step(&g, 5300, 0, 1) == VAULT_ECHO_NONE);
    assert(vault_echo_step(&g, 5400, 1, 1) == VAULT_ECHO_NONE);
    assert(vault_echo_step(&g, 7000, 0, 1) == VAULT_ECHO_TRAVEL);
    assert(vault_echo_step(&g, 7100, 1, 1) == VAULT_ECHO_NONE);
    assert(vault_echo_step(&g, 7200, 1, 0) == VAULT_ECHO_NONE);
    assert(vault_echo_step(&g, 9000, 1, 1) == VAULT_ECHO_NONE);
    assert(vault_echo_step(&g, 9100, 0, 1) == VAULT_ECHO_NONE);
    assert(vault_echo_step(&g, 9200, 1, 1) == VAULT_ECHO_NONE);
    assert(vault_echo_step(&g, 9199, 1, 1) == VAULT_ECHO_NONE);
    assert(vault_echo_step(&g, 11000, 0, 1) == VAULT_ECHO_NONE);
    assert(vault_echo_step(&g, 11100, 1, 1) == VAULT_ECHO_NONE);
    assert(vault_echo_step(&g, 11200, 0, 1) == VAULT_ECHO_SHORT);
    puts("PASS: short, long, boundary, no repeat, cancel, clock regression, rearm");
}
