#pragma once
#include <stdint.h>
#include <stddef.h>
#include <string.h>
#include <math.h>
/* Verified offsets in BL2 Switch 1.0.2. Pure reader; no guest calls or writes. */
enum { VU_NAMES=0x03ff4e30, VU_OBJECTS=0x04014850, VU_LOCAL_CLASS=0x040bce20,
       VU_CONTROLLER_CLASS=0x04ee5328, VU_PAWN_CLASS=0x04ee7170,
       VU_INPUT_CLASS=0x04ee5350 };
typedef int (*vu_read_fn)(void *,uint64_t,void *,size_t);
typedef struct { void *ctx; vu_read_fn read; uint64_t base; } vu_reader;
typedef struct { uint64_t data; int32_t n,cap; } vu_array;
typedef struct {
    uint64_t controller; int32_t object_index; uint8_t physics;
    uint8_t crouched, alive, move_ignored;
    float velocity[3];
} vu_pawn;
static inline int vu_rd(const vu_reader *r,uint64_t p,uint64_t o,void *d,size_t n) {
    return r && r->read && p>=4096 && o<=UINT64_MAX-p && n<=UINT64_MAX-p-o &&
        r->read(r->ctx,p+o,d,n);
}
static inline int vu_ptr(const vu_reader *r,uint64_t p,uint64_t o,uint64_t *v) {
    return vu_rd(r,p,o,v,8) && *v>=4096 && !(*v&7);
}
static inline int vu_array_at(const vu_reader *r,uint64_t p,uint64_t o,vu_array *a,int max) {
    return vu_rd(r,p,o,a,sizeof *a) && a->data>=4096 && !(a->data&7) &&
        a->n>=0 && a->n<=a->cap && a->cap<=max;
}
static inline int vu_object(const vu_reader *r,uint64_t p,int32_t *idx) {
    vu_array a; uint64_t actual;
    return vu_rd(r,p,0x38,idx,4) && vu_array_at(r,r->base,VU_OBJECTS,&a,8000000) &&
        *idx>=0 && *idx<a.n && vu_ptr(r,a.data,(uint64_t)*idx*8,&actual) && actual==p;
}
static inline int vu_is_class(const vu_reader *r,uint64_t obj,uint64_t class_off) {
    uint64_t klass,want;
    if (!vu_ptr(r,r->base,class_off,&want) || !vu_ptr(r,obj,0x50,&klass)) return 0;
    for (unsigned i=0;i<32;i++) {
        if (klass==want) return 1;
        uint64_t next;
        if (!vu_ptr(r,klass,0x68,&next) || next==klass) return 0;
        klass=next;
    }
    return 0;
}
static inline int vu_local_controller(const vu_reader *r,uint64_t c) {
    int32_t idx; uint64_t player;
    return vu_object(r,c,&idx) && vu_is_class(r,c,VU_CONTROLLER_CLASS) &&
        vu_ptr(r,c,0x828,&player) && vu_object(r,player,&idx) && vu_is_class(r,player,VU_LOCAL_CLASS);
}
static inline int vu_input_controller(const vu_reader *r,uint64_t input,uint64_t *c) {
    int32_t idx;
    return vu_object(r,input,&idx) && vu_is_class(r,input,VU_INPUT_CLASS) &&
        vu_ptr(r,input,0x40,c) && vu_local_controller(r,*c);
}
/* APawn::IsAliveAndWell; APawn::Crouch/UnCrouch; AActor::GetWorldBodyVelocity;
 * APlayerController::IsMoveInputIgnored. No assumption about JumpZ/sprint fields. */
static inline int vu_snapshot(const vu_reader *r,uint64_t p,vu_pawn *out) {
    vu_pawn a={0}; uint64_t back, flags; uint8_t actor,ignore;
    if (!vu_object(r,p,&a.object_index) || !vu_is_class(r,p,VU_PAWN_CLASS) ||
        !vu_ptr(r,p,0x240,&a.controller) || !vu_local_controller(r,a.controller) ||
        !vu_ptr(r,a.controller,0x218,&back) || back!=p ||
        !vu_rd(r,p,0xd4,&a.physics,1) || !vu_rd(r,p,0x100,&actor,1) ||
        !vu_rd(r,p,0x268,&flags,8) || !vu_rd(r,p,0x168,a.velocity,sizeof a.velocity) ||
        !vu_rd(r,a.controller,0x85a,&ignore,1)) return 0;
    a.crouched=!!(flags&0x10);
    a.alive=!(actor&0x10) && !(flags&((UINT64_C(1)<<61)|(UINT64_C(1)<<63)));
    /* This is only the controller ignore byte; the engine has an additional override.
       Trace it, do not treat it as sufficient permission to change movement. */
    a.move_ignored=!!ignore;
    for (int i=0;i<3;i++) if (!isfinite(a.velocity[i]) || fabsf(a.velocity[i])>100000) return 0;
    *out=a; return 1;
}
/* FName::ToString reads Names[index], bit 0 of entry byte 0 selects wchar_t
 * (32-bit on this build); payload starts +0x10. Log printable ASCII only.
 * No name table insertion, FString allocation or call into guest code. */
static inline int vu_name(const vu_reader *r,uint64_t name,char out[64]) {
    vu_array a; uint64_t entry; uint8_t flag;
    uint32_t index=(uint32_t)name;
    out[0]=0;
    if (!vu_array_at(r,r->base,VU_NAMES,&a,8000000) || index>=(uint32_t)a.n ||
        !vu_ptr(r,a.data,(uint64_t)index*8,&entry) || !vu_rd(r,entry,0,&flag,1)) return 0;
    unsigned stride=(flag&1)?4:1;
    for (unsigned i=0;i<63;i++) {
        uint32_t c=0;
        if (!vu_rd(r,entry,0x10+(uint64_t)i*stride,&c,stride)) {out[0]=0;return 0;}
        if (!c) {out[i]=0;return i!=0;}
        out[i]=c>=32&&c<=126?(char)c:'?';
    }
    out[63]=0; return 1;
}
