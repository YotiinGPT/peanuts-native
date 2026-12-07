// Vault Native: original BL2 Switch 1.0.2 startup movie sequence only.
// Analysis of the user-provided NSO: the routine checks L"nostartupmovies"
// and L"nostartupmovie" and has an ordinary early return before starting movies.
// Do not alter generic movie playback, loading functions, or original pack files.
#pragma once
#include <stdint.h>
#include <string.h>
#define VAULT_INTRO_OFFSET 0x637d50u
#define VAULT_INTRO_BUILD "f7c233469f20ee3f2383f3cd5bcf775a"
static inline int vault_skip_intro_patch(const char *build, uint8_t *image, uint64_t text_end) {
    static const uint8_t expected[16] = {
        0xf3,0x7b,0xbf,0xa9, 0xf3,0x03,0x00,0xaa,
        0x40,0xce,0x01,0xd0, 0x00,0x20,0x0b,0x91
    };
    static const uint8_t early_return[4] = {0xc0,0x03,0x5f,0xd6}; // AArch64 RET
    if (!build || strcmp(build, VAULT_INTRO_BUILD)) return 0;
    if (!image || text_end < (uint64_t)VAULT_INTRO_OFFSET + sizeof expected) return -1;
    if (memcmp(image + VAULT_INTRO_OFFSET, expected, sizeof expected)) return -2;
    memcpy(image + VAULT_INTRO_OFFSET, early_return, sizeof early_return);
    return 1;
}
