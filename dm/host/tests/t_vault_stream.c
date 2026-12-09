#include "vault_ahead.h"
#include <assert.h>
#include <stdio.h>
int main(void) {
    vault_seq p={0};
    assert(!vault_seq_ahead(&p,1,4096,1024*1024,0,32768));
    assert(vault_seq_ahead(&p,1,4096,1024*1024,32768,32768)==131072);
    assert(!vault_seq_ahead(&p,2,4096,1024*1024,65536,32768));
    assert(!vault_seq_ahead(&p,2,4096,1024*1024,131072,32768));
    assert(vault_seq_ahead(&p,2,4096,1024*1024,163840,32768)==131072);
    assert(!vault_seq_ahead(&p,2,8192,1024*1024,196608,32768));
    assert(vault_seq_ahead(&p,3,4096,262144,0,131072)==131072);
    assert(!vault_seq_ahead(&p,3,4096,262144,131072,131072));
    assert(!vault_seq_ahead(&p,3,4096,262144,262144,1));
    assert(!vault_seq_ahead(&p,4,INT64_MAX,1024*1024,0,131072));
    assert(vault_seq_ahead(&p,5,4096,196608,0,131072)==65536);
    assert(!vault_seq_ahead(&p,6,4096,196607,0,131072));
    puts("Vault stream: 12 sequential and bounds assertions passed");
    return 0;
}
