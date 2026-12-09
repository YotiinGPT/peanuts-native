#ifndef VAULT_AHEAD_H
#define VAULT_AHEAD_H
#include <stdint.h>
/* Advisory page-cache hint for raw read-only NUP extents, never beyond the file. */
static inline uint64_t vault_ahead_len(uint64_t base, uint64_t size, uint64_t off, uint64_t got) {
    if (got < 128u*1024u || off > size || got > size-off || base > INT64_MAX || size > (uint64_t)INT64_MAX-base) return 0;
    uint64_t left=size-off-got;
    if (left < 64u*1024u) return 0;
    return left < 256u*1024u ? left : 256u*1024u;
}
/* Sequential read predictor. Handle includes image generation; no pointer retention. */
typedef struct { uint64_t handle, base, size, end, run; } vault_seq;
static inline uint64_t vault_seq_ahead(vault_seq *p, uint64_t handle, uint64_t base, uint64_t size, uint64_t off, uint64_t got) {
    if (!got || off > size || got > size-off || base > INT64_MAX || size > (uint64_t)INT64_MAX-base) {
        *p = (vault_seq){0}; return 0;
    }
    int adjacent = p->handle == handle && p->base == base && p->size == size && p->end == off && p->run;
    uint64_t run = adjacent ? p->run + got : got;
    if (run > 128u*1024u) run = 128u*1024u;
    *p = (vault_seq){handle,base,size,off+got,run};
    if (run < 64u*1024u || (!adjacent && got < 128u*1024u)) return 0;
    uint64_t left = size-off-got;
    if (left < 64u*1024u) return 0;
    return left < 128u*1024u ? left : 128u*1024u;
}
#endif
