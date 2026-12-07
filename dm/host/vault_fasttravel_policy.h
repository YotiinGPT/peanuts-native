/* Vault Native: isolated fast-travel policy. No engine calls or active hooks.
 * A future UE3 adapter must resolve the actual live object/class/property and
 * validate its bounds on the game thread before using the returned word.
 * The returned change is a proposal, not a memory write.
 */
#ifndef VAULT_FASTTRAVEL_POLICY_H
#define VAULT_FASTTRAVEL_POLICY_H
#include <stdint.h>
#include <stddef.h>
#include <string.h>
#define VAULT_FT_BUILD "f7c233469f20ee3f2383f3cd5bcf775a"
static const char *const vault_ft_targets[] = {
    "GD_FastTravelStations.Wilhelm",
    "GD_FastTravelStations.Zone2.Cliffs_Boss",
    "GD_FastTravelStations.Zone3.Volcano_Boss_A",
    "GD_FastTravelStations.Zone1.DamTop",
    "GD_Orchid_FastTravel.TopOfSpire",
    "GD_Sage_FastTravel.HyperionShip",
    "GD_Anemone_FastTravel.Helios_OneWay",
    "GD_Anemone_FastTravel.ResearchCenter_OneWay",
    "GD_Anemone_FastTravel.SandWorm_OneWay"
};
static inline unsigned char vault_ft_fold(unsigned char c) {
    return c >= 'A' && c <= 'Z' ? (unsigned char)(c + ('a'-'A')) : c;
}
static inline int vault_ft_eq(const char *a, const char *b) {
    if (!a || !b) return 0;
    while (*a && *b && vault_ft_fold((unsigned char)*a)==vault_ft_fold((unsigned char)*b)) { ++a; ++b; }
    return !*a && !*b;
}
static inline int vault_ft_target(const char *path) {
    for (size_t i=0;i<sizeof(vault_ft_targets)/sizeof(vault_ft_targets[0]);i++)
        if (vault_ft_eq(path,vault_ft_targets[i])) return 1;
    return 0;
}
/* 1 = eligible bit cleared; 0 = unchanged/not selected; -1 = invalid metadata.
 * Never bypass discovery, registration, missions, DLC checks or travel validation.
 * offset and mask must come from a validated UBoolProperty, not a guessed layout.
 */
static inline int vault_ft_propose(int enabled,const char *build,const char *path,
    const char *object_class,const char *property_name,const char *property_class,
    size_t object_size,size_t offset,uint32_t mask,uint32_t old_word,uint32_t *new_word) {
    if (!new_word) return -1;
    *new_word=old_word;
    if (!enabled || !build || strcmp(build,VAULT_FT_BUILD) || !vault_ft_target(path)) return 0;
    if (!vault_ft_eq(object_class,"FastTravelStationDefinition") ||
        !vault_ft_eq(property_name,"bSendOnly") ||
        !vault_ft_eq(property_class,"BoolProperty") ||
        !mask || (mask & (mask-1u)) || (offset & 3u) ||
        offset > object_size || object_size-offset < sizeof(uint32_t)) return -1;
    *new_word=old_word & ~mask;
    return *new_word != old_word;
}
#endif
