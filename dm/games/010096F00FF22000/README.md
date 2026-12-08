# Borderlands 2: Game of the Year Edition (010096F00FF22000)

## Status

Provisional Android profile, not release-ready. A separate experimental Vault Native fork previously reported first-person gameplay at 30 FPS on a POCO F7; this is historical evidence from a different build, not validation of this branch. No measured frame-time or memory-peak results are available for this branch.

## Tested on

Current upstream-based branch: not tested on a device yet. Historical fork device: POCO F7, Snapdragon 8s Gen 4 / Adreno 825. Exact RAM, Android version, driver and log must be provided for the new run.

## Builds

Switch 1 update 1.0.2 (v131072), ARM64, Unreal Engine 3, Wwise, NVN, SDK 9.3.0. Build identifiers and initial memory layout adapted from [nxnative](https://github.com/seedds/nxnative/blob/main/dm/games/010096F00FF22000/game.tsv). The historical fork reports 57,486 unique shader map entries; regenerate tables with the current split tools and the contributor's own game inputs, rather than reuse a binary archive. The two add-ons need independent verification. Default game-owned frame pacing until caps and game speed have been measured.

## Open

- Resolve and review the shared VertexA/VertexB layout and add-on split changes independently of this profile.
- Generate the four shader tables and shader_files.tsv with the current tools, compare full and targeted output and record times. Discuss oversized tables with maintainers first.
- Validate Android memory layout, gameplay, audio, graphics, saves, add-ons, and pacing on Turnip and the system driver.
- Write smoke.tsv from an actual reproducible device run; attach logs, session reports and pipeline keys (not console keys).
- Run profile checks and keep this profile a draft until dependencies and evidence are complete.

No game binaries, keys, APKs, packs, or binary shader libraries belong in this contribution.

## Upstream license notice

MIT License

Copyright (c) 2026 seedds

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.

