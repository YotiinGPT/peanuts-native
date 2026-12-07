# Achievement event discovery — BL2 Switch 1.0.2

Read-only inspection of the user-supplied original ARM64 NSO. Verified all three NSO segment hashes. SHA-256: 5d8ea49daa2f7e07b6b55a64f00bf965cba0575a2984d4d438d7d23fe59d79a1. Build ID f7c233469f20ee3f2383f3cd5bcf775a. 94,362 dynamic symbol entries. Addresses below are module-relative, not patches. No original executable or game data is included.

| Export | Offset | Size (bytes) |
| --- | --- | --- |
| AWillowPlayerController::UnlockAchievementIfConditionsMet | 0x16369f0 | 296 |
| AWillowPlayerController::UnlockPlayerClassAchievementIfConditionsMet | 0x164b280 | 396 |
| UAchievementUtility::StaticShouldUnlockAchievementFromUnlockType | 0x17b7fb0 | 1088 |
| AWillowPlayerController::CheckForChallengeCompletionAchievement | 0x164ef40 | 724 |
| AWillowPlayerController::CheckForExplorationAchievements | 0x1642c60 | 1280 |
| WILLOWGAME_ClientUnlockAchievement | 0x4ee9850 | 8 (data symbol, not callable) |
| ONLINESUBSYSTEMSWITCH_OnUnlockAchievementComplete | 0x4ee0810 | 8 (data symbol, not callable) |

Direct BL call at 0x1636a20 targets the condition evaluator, and 0x1636a54 targets UObject::FindFunctionChecked. Direct calls in class/challenge/exploration checks also reach FindFunctionChecked. These are candidate paths; entry into a condition check does NOT prove an achievement was awarded. The ClientUnlockAchievement and completion names are data symbols; do not jump to them. No known validated guest-ID-to-local-ID mapping yet. Next trace the actual reflected dispatch, identify parameters and successful completion semantics, and observe one genuine unlock (e.g. First One's Free or level 5) on the exact build. Do not award from mere condition checks, file opens, menu preview or synthetic events.

This milestone adds a read-only grouped browser model and Android browser prototype with hidden spoilers and a separate 100% reward. Journal path is app-private vault-achievements/progress.tsv, app-install scoped; no save migration, polling, or writes by the browser. The browser is now wired to Game options > Achievements in the Vault-only BL2 research build, using the application's language preference. In-game real event adapter and notification integration remain pending. This branch does not yet contain the newest manual popup commit; merge only after testing, preserving its separate preview entry. The existing manual popup in bl2-builtin-ptbr is intentionally untouched. User wants removal only after achievements are finalized.
