# ECHO fast travel — experimental probe (not enabled)

Target: BL2 GOTY Switch v131072 / 1.0.2, main Build ID f7c233469f20ee3f2383f3cd5bcf775a. All three decompressed NSO segment hashes matched. The following are actual dynamic function symbols from the user's locally supplied main, offsets relative to module base, not runtime absolute pointers.

| Native function | Offset | Size |
|---|---:|---:|
| UWillowPlayerInput::InputKey | 0x16377c0 | 0x24c |
| UWillowPlayerInput::HandleButtonPress | 0x1656a40 | 0xbc |
| UWillowPlayerInput::HandleButtonHeld | 0x1656b00 | 0xbc |
| UWillowPlayerInput::HandleButtonRelease | 0x163d110 | 0x12c |
| UWillowPlayerInput::FireInputActionBehaviors | 0x163b2e0 | 0x244 |
| AWillowPlayerController::Tick | 0x1620bd0 | 0xdd8 |
| UObject::StaticFindObject | 0x4d9940 | 0x22c |
| UGFxMovieDefinition::SpawnPlayerMovie | 0x10f5110 | 0x214 |
| UFastTravelStationGFxMovie::BuildLocationData | 0x136e190 | 0x3208 |
| UFastTravelStationGFxMovie::BuildDLCMapLocations | 0x1371ef0 | 0xd0 |
| AWillowGameInfo::TravelToFastTravelStation | 0x1789610 | 0x64 |

SpawnPlayerMovie accepts an AGearboxPlayerController*, a reference to TScriptInterface<IIGFxActorMovie> and UObject*, in addition to its definition object. Do NOT invoke it with only a string or fabricate the interface/context. The PC PlayGfxMovieDefinition name was not located as a native symbol; determine the actual script or behavior path, its argument ownership, menu lifecycle, and station-independent context first. The supplied FastTravelAnywhere text mod changes send-only station flags, not the remote UI entry point; do not apply those changes for this feature.

Input path: dm/host/android/input_map.c maps AK_BUTTON_SELECT to DM_BTN_MINUS and on-screen minus to the same bit. Prefer the shared guest-side input action path, resolving the ECHO action and its held behavior at runtime, rather than intercepting all Android button presses or sending a short HID pulse that may be missed. Keep normal input until a verified bridge is available. Use monotonic time and a game-thread action; suppress the original held map only for this action once the replacement is proven. Short ECHO on release; hold 1500 ms opens original fast-travel UI once. Cancel on pause, invalid context and disconnect. Preserve other bindings and original travel restrictions. Verify build ID and original instruction guards against the rewriter before installing any hook. Do not change the NUP, save format or APK signing.

Standalone prototype only. No hooks installed, no guest function calls, no APK changes. No game binaries committed. Compile test:
    cc -std=c11 -Wall -Wextra -Werror test_echo_gesture.c -o /tmp/vault-echo-test
    /tmp/vault-echo-test

Local host test passed. Android integration and on-device behavior remain unverified.
