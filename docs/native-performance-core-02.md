# Core experiment 02 — streaming metadata and interleaved reads

Base: 21a300ec42aaef77b32c09f4597fcd8bbc150e3d, build 54. Motivation: device log 20261210-071750 frame 14221 reported 306 new images, 11.3 MB uploads, 82 ms recording; frame 20306 reported 248.3 ms frame, 187 major faults and 9.1 MB file reads. These are observations, not proof of causality or of a fix.

* DM_VK_UPLOAD_INLINE_META=1 (BL2 experimental default): 16 piece records and 64 row-part records inline on caller stack, checked allocation growth; unchanged upload data, row sizes, worker count, GPU synchronization and order. This reduces metadata allocations only on the parallel-upload path. It does not eliminate Vulkan image creation or all streaming stalls. Logs inline usage counts. Rollback 0.
* DM_VAULT_NUP_READAHEAD=3 (opt-in; baseline 2): four per-thread LRU streams, keyed by full handle and extent; existing bounded one outstanding worker, 100ms cooldown, max 128 KiB, no extra worker or read volume limit increase. Raw NUP only. Rollback 2 or 0. Hint success does not prove actual page-cache hit.
* Retain Core 01 toggles, no default encoder, ADPF, frame cap, texture quality, shader, game executable or save changes. No instant burst policy or command processing redesign in this revision.

CI runs 28 stream assertions plus existing tests. Compare same route and driver at 60 FPS, memo2 disabled and adaptive=3 unchanged. Start with default inline metadata; then compare mode 3 vs mode 2 separately. Track new-image and replay times, major faults, log inline counts, battery and image correctness. No measured performance improvements claimed before phone testing.
