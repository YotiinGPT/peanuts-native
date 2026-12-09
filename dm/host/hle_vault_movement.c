// Read-only game-thread observations for the isolated Vault movement branch.
#include "hle.h"
#include "vault_ue3_probe.h"
#include <stdatomic.h>
#include <inttypes.h>
static int vm_trace(void) {
    static _Atomic int cached;
    int c=atomic_load_explicit(&cached,memory_order_relaxed);
    if (c) return c==2;
    const char *e=getenv("DM_VAULT_MOVEMENT_TRACE");
    c=e&&strcmp(e,"1")==0?2:1;
    atomic_store_explicit(&cached,c,memory_order_relaxed); return c==2;
}
static int vm_rd(void *ctx,uint64_t p,void *out,size_t n) {
    (void)ctx; return !plat_mem_read(p,out,n);
}
static int vm_reader(vu_reader *r) {
    for (int i=0;i<g_nmod;i++) {
        module_t *m=&g_mod[i];
        if (!strcmp(m->name,"main") && !strcmp(m->build_id,"f7c233469f20ee3f2383f3cd5bcf775a")) {
            *r=(vu_reader){NULL,vm_rd,(uint64_t)(uintptr_t)m->base}; return m->base!=NULL;
        }
    }
    return 0;
}
static void vault_movement_gate(uint64_t *regs,int param) {
    if (!vm_trace()) return;
    vu_reader r; if (!vm_reader(&r)) return;
    /* Each thread has bounded diagnostics. Never retain/dereference an old pawn. */
    static _Thread_local uint64_t last;
    static _Thread_local uint8_t prev_physics,prev_crouched;
    static _Thread_local int32_t prev_index=-1;
    static _Atomic unsigned input_lines,behavior_lines,pawn_lines;
    if (param==0) {
        if (atomic_load_explicit(&pawn_lines,memory_order_relaxed)>=300) return;
        uint64_t now=now_ns();
        /* Rate limit before reading memory on the hot path. */
        if (last && now-last<100000000ull) return;
        last=now;
        vu_pawn p;
        if (!vu_snapshot(&r,regs[0],&p)) return;
        if (p.object_index!=prev_index || p.physics!=prev_physics || p.crouched!=prev_crouched)
            LOG("[vault-move] transition object=%d physics=%u crouched=%u alive=%u",p.object_index,(unsigned)p.physics,(unsigned)p.crouched,(unsigned)p.alive);
        prev_index=p.object_index;prev_physics=p.physics;prev_crouched=p.crouched;
        if (atomic_fetch_add_explicit(&pawn_lines,1,memory_order_relaxed)<300)
            LOG("[vault-move] pawn t=%" PRIu64 " object=%d physics=%u crouched=%u alive=%u ignore_byte=%u vel=%.2f,%.2f,%.2f",
                now/1000000,p.object_index,(unsigned)p.physics,(unsigned)p.crouched,(unsigned)p.alive,(unsigned)p.move_ignored,
                p.velocity[0],p.velocity[1],p.velocity[2]);
    } else if (param==1) {
        unsigned event=(unsigned)regs[3];
        if (event>1 || atomic_load_explicit(&input_lines,memory_order_relaxed)>=256) return;
        uint64_t c; char key[64]="?";
        if (!vu_input_controller(&r,regs[0],&c)) return;
        if (!vu_name(&r,regs[2],key)) strcpy(key,"?");
        if (atomic_fetch_add_explicit(&input_lines,1,memory_order_relaxed)<256)
            LOG("[vault-move] key t=%" PRIu64 " event=%u controller_id=%u fname=%08x:%08x name=%s",
                now_ns()/1000000,event,(unsigned)regs[1],(unsigned)(regs[2]>>32),(unsigned)regs[2],key);
    } else if (param==2) {
        if (atomic_load_explicit(&behavior_lines,memory_order_relaxed)>=128) return;
        uint64_t c; vu_array a;
        if (!vu_input_controller(&r,regs[0],&c) || !vu_array_at(&r,regs[1],0,&a,4096)) return;
        if (atomic_fetch_add_explicit(&behavior_lines,1,memory_order_relaxed)>=128) return;
        LOG("[vault-move] behavior t=%" PRIu64 " flags=%u,%u,%u count=%d",now_ns()/1000000,(unsigned)regs[2],(unsigned)regs[3],(unsigned)regs[4],a.n);
        for (int i=0;i<a.n&&i<4;i++) {
            uint64_t obj,cls,name; int32_t idx; char text[64]="?";
            if (vu_ptr(&r,a.data,(uint64_t)i*8,&obj)&&vu_object(&r,obj,&idx)&&
                vu_ptr(&r,obj,0x50,&cls)&&vu_rd(&r,cls,0x48,&name,8)&&vu_name(&r,name,text))
                LOG("[vault-move] behavior class=%s object_index=%d",text,idx);
        }
    }
}
__attribute__((constructor)) static void vault_movement_attach(void) {
    gate_obs_set(OBS_VAULT_MOVEMENT,vault_movement_gate);
}
