#include "vault_skip_intro.h"
#include <assert.h>
#include <stdlib.h>
#include <stdio.h>
int main(void) {
    const unsigned size=VAULT_INTRO_OFFSET+32;
    static const uint8_t original[16]={0xf3,0x7b,0xbf,0xa9,0xf3,0x03,0x00,0xaa,0x40,0xce,0x01,0xd0,0x00,0x20,0x0b,0x91};
    static const uint8_t ret[4]={0xc0,0x03,0x5f,0xd6};
    uint8_t *image=calloc(1,size);
    assert(image);
    uint8_t *site=image+VAULT_INTRO_OFFSET;
    memcpy(site,original,16);
    assert(vault_skip_intro_patch("different",image,size)==0);
    assert(!memcmp(site,original,16));
    assert(vault_skip_intro_patch(VAULT_INTRO_BUILD,image,VAULT_INTRO_OFFSET+15)==-1);
    assert(!memcmp(site,original,16));
    site[15]^=1;
    assert(vault_skip_intro_patch(VAULT_INTRO_BUILD,image,size)==-2);
    assert(!memcmp(site,original,15));
    site[15]^=1;
    assert(vault_skip_intro_patch(VAULT_INTRO_BUILD,image,size)==1);
    assert(!memcmp(site,ret,4));
    assert(!memcmp(site+4,original+4,12));
    assert(site[-1]==0 && site[16]==0);
    free(image);
    puts("Vault guarded startup patch checks passed");
    return 0;
}
