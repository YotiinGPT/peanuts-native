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
#endif
