#include "vka_adaptive.h"
#include "vault_ahead.h"
#include <assert.h>
#include <math.h>
#include <stdio.h>
int main(void) {
    vka_adaptive a={0};
    assert(vka_adaptive_step(&a,60,10,15,7,300)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step(&a,60,10,15,7,300)==VKA_ENC_ECO);
    assert(vka_adaptive_batch(a.mode,8192)==16384);
    assert(vka_adaptive_spin(a.mode,100)==50);
    assert(vka_adaptive_batch(a.mode,4096)==4096);
    assert(vka_adaptive_spin(a.mode,200)==200);
    assert(vka_adaptive_step(&a,60,11,19,11,300)==VKA_ENC_PRESSURE);
    assert(vka_adaptive_batch(a.mode,8192)==4096);
    assert(vka_adaptive_spin(a.mode,100)==100);
    assert(vka_adaptive_step(&a,60,NAN,15,7,300)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step(&a,60,10,15,7,0)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step(&a,60,10,15,7,300)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step(&a,60,10,15,7,300)==VKA_ENC_ECO);
    assert(vka_adaptive_step(&a,57,10,15,7,300)==VKA_ENC_PRESSURE);
    vkeff_state e={0};
    assert(!vkeff_step2(&e,16.666667,60.1,11,17.3,9,300));
    assert(vkeff_step2(&e,16.666667,60.1,11,17.3,9,300));
    assert(!vkeff_step2(&e,16.666667,60,11,20,9,300));
    assert(!vkeff_step2(&e,16.666667,60,11,17,9,300));
    assert(!vkeff_step2(&e,16.666667,60,11,17,9,0));
    assert(!vkeff_fast_bad(16.666667,33));
    assert(vkeff_fast_bad(16.666667,42));
    assert(vkeff_fast_bad(33.333333,33));
    assert(vault_ahead_len(4096,1024*1024,0,128*1024)==256*1024);
    assert(vault_ahead_len(4096,256*1024,0,192*1024)==64*1024);
    assert(!vault_ahead_len(4096,256*1024,0,256*1024));
    assert(!vault_ahead_len(4096,256*1024,1,256*1024));
    assert(!vault_ahead_len(4096,1024*1024,0,4096));
    assert(!vault_ahead_len(INT64_MAX,1024*1024,0,128*1024));
    puts("Vault adaptive policy and read-ahead bounds: 28 checks passed");
    return 0;
}
