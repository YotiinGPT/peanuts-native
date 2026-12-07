#include "../vault_fasttravel_policy.h"
#include <assert.h>
#include <stdio.h>
static int check(int enabled,const char *build,const char *path,const char *cls,const char *prop,const char *type,size_t size,size_t off,uint32_t mask,uint32_t old,uint32_t *out) {
    return vault_ft_propose(enabled,build,path,cls,prop,type,size,off,mask,old,out);
}
int main(void) {
    uint32_t out=0;
    for(size_t i=0;i<sizeof(vault_ft_targets)/sizeof(vault_ft_targets[0]);i++){
        assert(check(1,VAULT_FT_BUILD,vault_ft_targets[i],"FastTravelStationDefinition","bSendOnly","BoolProperty",128,64,4,0xffffffffu,&out)==1);
        assert(out==0xfffffffbu);
        assert(check(1,VAULT_FT_BUILD,vault_ft_targets[i],"FastTravelStationDefinition","bSendOnly","BoolProperty",128,64,4,out,&out)==0);
    }
    const char *p="gd_anemone_fasttravel.helios_oneway";
    assert(check(1,VAULT_FT_BUILD,p,"FastTravelStationDefinition","bSendOnly","BoolProperty",128,64,0x80000000u,0xffffffffu,&out)==1 && out==0x7fffffffu);
    assert(check(0,VAULT_FT_BUILD,p,"FastTravelStationDefinition","bSendOnly","BoolProperty",128,64,4,7,&out)==0 && out==7);
    assert(check(1,"unknown",p,"FastTravelStationDefinition","bSendOnly","BoolProperty",128,64,4,7,&out)==0 && out==7);
    assert(check(1,VAULT_FT_BUILD,"GD_Anemone_FastTravel.Helios_OneWay_Extra","FastTravelStationDefinition","bSendOnly","BoolProperty",128,64,4,7,&out)==0 && out==7);
    assert(check(1,VAULT_FT_BUILD,p,"TravelStationDefinition","bSendOnly","BoolProperty",128,64,4,7,&out)==-1 && out==7);
    assert(check(1,VAULT_FT_BUILD,p,"FastTravelStationDefinition","bSendOnly","IntProperty",128,64,4,7,&out)==-1 && out==7);
    assert(check(1,VAULT_FT_BUILD,p,"FastTravelStationDefinition","bOther","BoolProperty",128,64,4,7,&out)==-1 && out==7);
    assert(check(1,VAULT_FT_BUILD,p,"FastTravelStationDefinition","bSendOnly","BoolProperty",128,64,3,7,&out)==-1 && out==7);
    assert(check(1,VAULT_FT_BUILD,p,"FastTravelStationDefinition","bSendOnly","BoolProperty",128,128,4,7,&out)==-1 && out==7);
    assert(check(1,VAULT_FT_BUILD,p,"FastTravelStationDefinition","bSendOnly","BoolProperty",128,65,4,7,&out)==-1 && out==7);
    puts("Vault fast-travel policy: 9 targets; negative tests passed");
    return 0;
}
