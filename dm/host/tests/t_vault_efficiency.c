#include "vka_efficiency.h"
#include <assert.h>
#include <math.h>
#include <stdio.h>
#define STEP(f,g,s,r,n) vkeff_step(&st, 1000.0/60.0, f,g,s,r,n)
int main(void) {
    vkeff_state st = {0};
    assert(!STEP(60,12,15,8,300));
    assert(STEP(60,12,15,8,300));
    assert(STEP(59.5,14,18,11,300));
    assert(!STEP(55,12,15,8,300));
    assert(!STEP(60,12,15,8,300));
    assert(!STEP(60,12,21,8,300));
    assert(!STEP(60,12,15,8,300));
    assert(STEP(60,12,15,8,300));
    assert(!STEP(60,12,15,8,0));
    assert(!STEP(60,NAN,15,8,300));
    assert(!STEP(60,12,15,8,300));
    assert(STEP(60,12,15,8,300));
    assert(!vkeff_step(&st, 1000.0/40.0,40,12,15,8,300));
    assert(!STEP(60,13.7,20.1,6.5,300));
    puts("14 Vault adaptive efficiency checks passed");
    return 0;
}
