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
    /* Build 51 observed healthy FPS with long span: no pressure solely from span. */
    vka_adaptive b={0};
    assert(vka_adaptive_step2(&b,60.1,10.9,18.8,8.8,300)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step2(&b,60.0,12.4,29.2,9.6,300)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step2(&b,60.1,10.7,22.0,10.3,300)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step2(&b,58.0,11,20,9,300)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step2(&b,58.0,11,20,9,300)==VKA_ENC_PRESSURE);
    assert(vka_adaptive_step2(&b,60.1,11,21,9,300)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step2(&b,54,15,22,10,300)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step2(&b,54,11,22,10,300)==VKA_ENC_PRESSURE);
    assert(vka_adaptive_step2(&b,53.3,12.6,16.7,5.1,300)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step2(&b,60,10,15,7,300)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step2(&b,60,10,15,7,300)==VKA_ENC_ECO);
    assert(vka_adaptive_step2(&b,60,10,21,7,300)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step2(&b,60,NAN,15,7,300)==VKA_ENC_NORMAL && !b.good && !b.bad);
    assert(vka_adaptive_step2(&b,60,10,15,7,0)==VKA_ENC_NORMAL);
    assert(vkeff_block2(16.666667,60.1,10.9,18.8,8.8,300)==VKEFF_BLOCK_SPAN);
    assert(vkeff_block2(16.666667,60.1,11,17.3,9,300)==0);
    assert(vkeff_block2(16.666667,58,14,20,12,300)==(VKEFF_BLOCK_FPS|VKEFF_BLOCK_GPU|VKEFF_BLOCK_SPAN|VKEFF_BLOCK_RECORD));
    assert(vkeff_block2(33.333333,30,10,15,7,300)==VKEFF_BLOCK_INVALID);
    assert(vkeff_block2(16.666667,60,10,15,7,0)==VKEFF_BLOCK_INVALID);
    vka_adaptive c={0};
    assert(vka_adaptive_step3(&c,30,30,20,30,14,150)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step3(&c,30,30,20,30,14,150)==VKA_ENC_ECO);
    assert(vka_adaptive_step3(&c,30,28,20,40,18,150)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step3(&c,30,28,20,40,18,150)==VKA_ENC_PRESSURE);
    assert(vka_adaptive_step3(&c,30,30,20,40,18,150)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step3(&c,40,40,15,22.5,10.5,200)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step3(&c,40,40,15,22.5,10.5,200)==VKA_ENC_ECO);
    assert(vka_adaptive_step3(&c,40,35,23,28,16,200)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step3(&c,40,35,15,28,16,200)==VKA_ENC_PRESSURE);
    assert(vka_adaptive_step3(&c,60,60,10,15,7,300)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step3(&c,60,60,10,15,7,300)==VKA_ENC_ECO);
    assert(vka_adaptive_step3(&c,45,45,10,15,7,300)==VKA_ENC_NORMAL && !c.good && !c.bad);
    assert(vka_adaptive_step3(&c,30,30,NAN,30,14,150)==VKA_ENC_NORMAL);
    assert(vka_adaptive_step3(&c,30,30,20,30,14,20)==VKA_ENC_NORMAL);
    puts("Vault adaptive policy, multi-rate policy and read-ahead bounds: 61 checks passed");
    return 0;
}
