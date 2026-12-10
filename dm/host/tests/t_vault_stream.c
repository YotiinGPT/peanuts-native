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
    vault_multi_seq m={0};
    const uint64_t size=1024*1024;
    assert(!vault_multi_ahead(&m,1,4096,size,0,32768));
    assert(!vault_multi_ahead(&m,2,8192,size,0,32768));
    assert(vault_multi_ahead(&m,1,4096,size,32768,32768)==131072);
    assert(vault_multi_ahead(&m,2,8192,size,32768,32768)==131072);
    assert(!vault_multi_ahead(&m,1,4096,size,65536,0));
    assert(!vault_multi_ahead(&m,1,4096,size,65536,32768));
    assert(!vault_multi_ahead(&m,3,4096,size,0,32768));
    assert(!vault_multi_ahead(&m,4,4096,size,0,32768));
    assert(!vault_multi_ahead(&m,5,4096,size,0,32768));
    assert(!vault_multi_ahead(&m,2,8192,size,65536,32768)); /* evicted */
    assert(vault_multi_ahead(&m,5,4096,size,32768,32768)==131072);
    assert(!vault_multi_ahead(&m,5,8192,size,65536,32768));
    assert(!vault_multi_ahead(&m,5,4096,size,UINT64_MAX,32768));
    assert(!vault_multi_ahead(&m,6,INT64_MAX,size,0,131072));
    assert(vault_multi_ahead(&m,7,4096,196608,0,131072)==65536);
    assert(!vault_multi_ahead(&m,7,4096,196608,131072,65536));
    puts("Vault stream: 28 sequential, interleaved, eviction and bounds assertions passed");
    return 0;
}
