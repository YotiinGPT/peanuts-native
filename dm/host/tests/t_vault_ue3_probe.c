#include "vault_ue3_probe.h"
#include <assert.h>
#include <stdio.h>
/* Sparse mock memory: addresses match the verified structure fields, not a game dump. */
static uint8_t mem[0x10000], globals[0x5000000];
static int read_mock(void *ctx,uint64_t a,void *p,size_t n) {
    (void)ctx;
    if(a>=0x10000000 && a-0x10000000<=sizeof globals && n<=sizeof globals-(a-0x10000000)) {
        memcpy(p,globals+(a-0x10000000),n);return 1;
    }
    if(a>=4096 && a<=sizeof mem && n<=sizeof mem-a) {memcpy(p,mem+a,n);return 1;}
    return 0;
}
static void put(uint64_t a,const void *p,size_t n) {
    if(a>=0x10000000) memcpy(globals+(a-0x10000000),p,n); else memcpy(mem+a,p,n);
}
static void p64(uint64_t a,uint64_t v){put(a,&v,8);}
static void p32(uint64_t a,uint32_t v){put(a,&v,4);}
int main(void) {
    const uint64_t base=0x10000000,p=0x2000,c=0x4000,player=0x5000,in=0x6000,objects=0x7000,names=0x7100;
    vu_reader r={NULL,read_mock,base};
    vu_array a={objects,4,4};put(base+VU_OBJECTS,&a,sizeof a);
    uint64_t ids[]={p,c,player,in};put(objects,ids,sizeof ids);
    for(int i=0;i<4;i++)p32(ids[i]+0x38,(uint32_t)i);
    p64(base+VU_PAWN_CLASS,0x8000);p64(p+0x50,0x8000);
    p64(base+VU_CONTROLLER_CLASS,0x8100);p64(c+0x50,0x8100);
    p64(base+VU_LOCAL_CLASS,0x8200);p64(player+0x50,0x8200);
    p64(base+VU_INPUT_CLASS,0x8300);p64(in+0x50,0x8300);
    p64(p+0x240,c);p64(c+0x218,p);p64(c+0x828,player);p64(in+0x40,c);
    mem[p+0xd4]=2;p64(p+0x268,0x10);
    float v[]={300,400,200};put(p+0x168,v,sizeof v);
    vu_pawn q;assert(vu_snapshot(&r,p,&q)&&q.alive&&q.crouched&&q.physics==2&&q.velocity[1]==400);
    uint64_t ctrl;assert(vu_input_controller(&r,in,&ctrl)&&ctrl==c);
    p64(c+0x218,0x2010);assert(!vu_snapshot(&r,p,&q));p64(c+0x218,p);
    p64(p+0x268,UINT64_C(1)<<61);assert(vu_snapshot(&r,p,&q)&&!q.alive);
    p64(objects,0);assert(!vu_snapshot(&r,p,&q));p64(objects,p);
    a=(vu_array){names,2,2};put(base+VU_NAMES,&a,sizeof a);
    p64(names,0x9000);p64(names+8,0x9100);
    memcpy(mem+0x9010,"Gamepad_FaceButton_Bottom",26);
    mem[0x9100]=1;p32(0x9110,'J');p32(0x9114,'u');p32(0x9118,'m');p32(0x911c,'p');
    char text[64];assert(vu_name(&r,0,text)&&!strcmp(text,"Gamepad_FaceButton_Bottom"));
    assert(vu_name(&r,1,text)&&!strcmp(text,"Jump"));
    assert(!vu_name(&r,2,text));assert(!vu_name(&r,UINT32_MAX,text));
    p64(base+VU_LOCAL_CLASS,0x8400);assert(!vu_input_controller(&r,in,&ctrl));
    puts("Vault UE3 probe: 10 guarded reader tests passed");
    return 0;
}
