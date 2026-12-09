# BL2 performance candidate

Based on the user's POCO F7 logs: 60 FPS with GPU floor disabled; thermal gain not yet quantified. Default only for title 010096F00FF22000: DM_VK_GPU_FLOOR=0, DM_THERMAL_CAP=1 (existing Android severe-status fallback to 30 FPS; returns after cooling). User environment overrides remain available. ADPF, rendering resolution, shader quality, mods and save data are unchanged. No new streaming/upload logic: trace evidence is not sufficient to change ownership or synchronization safely.

Code-mod builds validate the base shader library with the ordinary pack checks; missing/stale libraries require preparing the normal build. Record the current UE3 discovery revision when reusing that library, including resumed same-chain variants. New jobs for a changed APK revalidate code and shaders. Normal discovery repair still runs on normal jobs; missing variant outputs still trigger existing output checks. No cache is deleted by this change.

Validation checklist: normal BL2 preparation, new variant with IPS32 only, pause/resume an old variant, missing or stale normal library, APK chain change, user overrides, 60 FPS frame pacing and Android severe thermal recovery. Android device tests remain pending. Existing 0.1.18.7 release workflow assigns a new build number; no workflow or version-name change.
