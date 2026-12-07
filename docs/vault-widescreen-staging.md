# Vault Native — staged 75 achievements and native ultrawide research

No APK build or release requested. This branch is outside the experimental APK workflow push branches.

## Artwork
The user supplied a complete Exophase MHTML snapshot. All 75 titles match VaultCatalog (base game and DLC); 75 distinct 64x64 PNGs extracted, SHA-256 per image recorded in peanuts/scripts/vault-achievement-art-manifest.json. No image payloads or account/session HTML committed. Offline archive is Vault_Native_75_Achievement_Icons.zip, containing icons/<image_id>.png and manifest.tsv. Stage locally with VAULT_ARTWORK_ZIP=/path/to/archive.zip python3 peanuts/scripts/vault-achievement-art.py; without archive use exact source URLs and reject changed bytes. This replaces partial best-effort downloads. Future build should require all 75 packaged icons. Artwork remains property of its respective rights holders. Network re-download is untested; archive extraction was verified.

## Real widescreen (not stretch, crop or artificial side fill)
Prior POCO F7 log: Vulkan swapchain 1280x2772 pre-rotated, game NVN window 1920x1080, WindowCrop 0,0 1920x1080. Display is 2772:1280 (2.165625); the candidate 13:6 (2.166667) differs by only 0.048%. Existing aspect_plan.h supports exact build and expected bytes, but presentation aspect alone doesn't change UE3's render extent.

Using the original v1.0.2 NSO verified by SHA-256, static disassembly found 15 candidate width changes:
- SystemNotificationsLoop: handheld/docked width constants.
- SwitchApp::OnOperationModeChanged, SwitchApp::Init, appPlatformInit: matching dimensions and global resolution stores.
- RHICreateViewport and FNVN11Viewport constructor: fixed 1920x1080 backing sizes; constructor has six repeated allocation widths.
- FNVN11Viewport::Resize at 0x12af470 uses incoming dimensions and updates viewport fields.
- ULocalPlayer::CalcSceneView at 0xaeb100 computes projection from viewport dimensions; aspect axis selection at 0xaeb538..0xaeb578. Preserve existing camera calculations until verified.
- AWillowPlayerController::StaticAspectRatioForFOVConversion at 0x1647ab0 loads exact 16/9 from rodata 0x2f91834. It may be the reference aspect for FOV conversion rather than the current render aspect. Do NOT globally replace this shared float.

Candidate JSON changes 1280x720 -> 1560x720 and 1920x1080 -> 2340x1080. The replacement MOVZ Wd keeps the same register; all original words checked against the supplied NSO. This raises pixel count by 21.875% at unchanged height. Consider lower internal render scale (about 0.906 linear relative to baseline) if needed to recover GPU cost. Do not force stretch. Leave the existing FPS patch untouched.

**Not activated:** candidate is not in game.tsv, no loader changes, no APK or active IPS patch emitted. Need confirm platform NVN allocations, crop, fixed sizes in all call paths and HUD/Scaleform, aiming/scopes and split-screen. First experimental run must verify logs show the new guest render/window dimensions and screenshot actually shows additional geometry at sides with unchanged central object proportions. Revert all rows together on mismatch. A wider window without additional geometry is a failure. PC BL2 supports ultrawide, but Switch-specific code and fog/HUD require validation. 
