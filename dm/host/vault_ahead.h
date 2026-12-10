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
/* Mode 3: four independent sequential streams per calling thread.
 * Move-to-front LRU, keyed by the full handle generation and extent.
 * The existing single outstanding request/cooldown and 128 KiB limit remain.
 * No retained descriptor or pointer. Invalid reads do not seed a stream. */
typedef struct { vault_seq slots[4]; } vault_multi_seq;
static inline uint64_t vault_multi_ahead(vault_multi_seq *m, uint64_t handle, uint64_t base, uint64_t size, uint64_t off, uint64_t got) {
    unsigned i = 0;
    while (i < 4 && !(m->slots[i].run && m->slots[i].handle == handle &&
           m->slots[i].base == base && m->slots[i].size == size)) ++i;
    if (!got || off > size || got > size-off || base > INT64_MAX || size > (uint64_t)INT64_MAX-base) {
        if (i < 4) m->slots[i] = (vault_seq){0};
        return 0;
    }
    vault_seq s = i < 4 ? m->slots[i] : (vault_seq){0};
    uint64_t len = vault_seq_ahead(&s, handle, base, size, off, got);
    if (i == 4) i = 3;
    while (i) { m->slots[i] = m->slots[i-1]; --i; }
    m->slots[0] = s;
    return len;
}
#endif
