# Native Performance Core — experiment 01

Base: Vault 0.1.19.2 (12659a8663603ce1854e9b2a5ab6747bde9da962). The existing renderer remains the base. No game-specific changes, new shaders, barriers, save formats or game executable patches. This is a BL2 build for testing generic renderer changes, not a multi-game Nexus APK.

- `DM_VK_DRV_MEMO2=1`: optional two-slot graphics driver segment reuse within the same submission. Most-recent stamp path unchanged; older slot must match exact bytes. Scratch spans are immutable and retired by the original fence path. Compute and other banks excluded. Both slots invalidated at submission start. The descriptor summary logs memo2 revisits. Default off; `0` restores one-slot path.
- `DM_VK_ENC_ADAPTIVE=3`: normalized V2 encoder policy for requested window rates 30/40/60, with reset on target changes, invalid input or unknown/severe thermal state. Original policies retained. No cap changes or ADPF changes. Use native FPS (no frame generation) during A/B.

Test on same driver, resolution, scene, FPS target, thermal starting state. Baseline both flags absent (Vault default mode 2); change only memo2 first, compare replay CPU, P99, memo2 revisits, frame misses, memory and battery. Then disable memo2 and test mode 3 at 30/40/60. Validate image correctness and suspend/resume. At least 15 min matched A/B, then 60 min thermal stability. Revert any regression. No measured performance gain claimed. CI runs host policy tests and Android APK build, no stable release publication on this branch.
