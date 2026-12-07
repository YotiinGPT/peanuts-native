# Vault Achievements — research only

Goal: local, offline equivalent of the 75 Steam achievements of Borderlands 2 (app 49520), not Steam integration or modification of Steam accounts. Preserve exact gameplay criteria, including DLC and hidden achievement spoilers. English / Brazilian Portuguese / both; original English identifiers stay stable. Original Steam listing: https://steamcommunity.com/achievements/49520 ; DLC group cross-check https://www.exophase.com/game/borderlands-2-steam/achievements/ . Base 50, Scarlett 3, Torgue 3, Hammerlock 3, Tiny Tina 10, Commander Lilith 6.

## Verified static evidence
Switch BL2 GOTY 1.0.2 main, Build ID prefix f7c233469f20ee3f2383f3cd5bcf775a. Original NSO SHA-256 5d8ea49daa2f7e07b6b55a64f00bf965cba0575a2984d4d438d7d23fe59d79a1. Decompressed segments verified against NSO hashes. Dynamic symbols and AArch64 direct call targets observed:
- AWillowPlayerController::UnlockAchievementIfConditionsMet at 0x16369f0, size 296, first 16 bytes ff4301d1f75b02a9f55303a9f37b04a9. Calls UAchievementUtility::StaticShouldUnlockAchievementFromUnlockType at 0x17b7fb0, then UObject::FindFunctionChecked at 0x4e0820 and an indirect call.
- AWillowPlayerController::UnlockPlayerClassAchievementIfConditionsMet at 0x164b280, size 396, first 16 bytes ff4301d1f80b00f9f75b02a9f55303a9. Calls UPlayerClassDefinition::ShouldUnlockPlayerClassAchievement at 0x1645ca0, then FindFunctionChecked and indirect call.
- AWillowPlayerController::CheckForChallengeCompletionAchievement at 0x164ef40, size 724, first 16 bytes ff0301d1f60b00f9f55302a9f37b03a9. Calls GetPlayerChallenges, IndexLevelChallenges, FindFunctionChecked.
- AWillowPlayerController::CheckForExplorationAchievements at 0x1642c60, size 1280, first 16 bytes ff0302d1fc6f02a9fa6703a9f85f04a9. Calls GetLevelDependencyList, FindFunctionChecked.
- WILLOWGAME_ClientUnlockAchievement global symbol at 0x4ee9850 (8 bytes, not a callable function); ONLINESUBSYSTEMSWITCH_OnUnlockAchievementComplete 0x4ee0810 and OnReadAchievementsComplete 0x4ee0760 likewise data. These do not prove events fire on Switch or reveal the numeric ID mapping.
- UUIDataProvider_PlayerAchievements functions remain present. No assumption about active platform implementation.

## Next steps
1. Read-only, opt-in trace of final successful unlock dispatch, verify FName and UFunction parameter ABI and actual numeric IDs using real new-game events. Never hook the mere condition-check entry as an unlock. Do not invoke unlock functions or change player state. No per-frame reflection scanning.
2. Build catalog of 75 entries, map each actual event to stable Steam identifier only after evidence; author Portuguese equivalents, use own or licensed icons. Preserve hidden achievement behavior.
3. Local account-level progress journal under app-private storage, atomic persistence, duplicate suppression, event evidence and timestamp; progress survives updates; backup/export independently from character saves. No synthetic unlock for missing evidence, no Steam login. Old saves may permit verified retrospective progress only for conditions provable from actual data. Steam-friend-specific conditions need a documented local equivalent (not automatically counted just for reviving any player).
4. Add Achievements tile in launcher and optional small toast when validated event occurs; notifications off switch, no polling, bounded event queue, no extra GPU render pass. Compare FPS, frametime, thermal behavior with feature off/on in same scene on POCO F7.
5. Keep unverified entries locked and distinguish unsupported condition from unmet condition in UI until implemented. Test base + DLC event sources, offline, co-op, multiple saves, restore and update.

No runtime code or APK changes in this branch. No proof of actual unlocks or 75/75 parity yet. Current production priorities remain optimization and stability.
