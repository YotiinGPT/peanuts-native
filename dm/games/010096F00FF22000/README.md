# Borderlands 2: Game of the Year Edition (`010096F00FF22000`)

Experimental Android bring-up for Peanuts Native. The profile is adapted from [nxnative](https://github.com/seedds/nxnative/blob/main/dm/games/010096F00FF22000/game.tsv), whose Mac host reached first-person gameplay on Switch update 1.0.2 (v131072). This is not an Android compatibility claim.

## Verified inputs

The supplied NSO headers match the upstream main and sdk build identifiers. The game uses ARM64, Unreal Engine 3, SDK 9.3.0 and NVN. Keep the base game, update and add-on content outside the repository. Add-on content IDs observed: 010096F00FF23001 and 010096F00FF23002; gameplay and mounting remain untested.

## Outstanding work

- Generate and validate shader tables locally from the complete game and add-on content. The existing UE3 reader in shader_split.py handles BMSG caches and Oodle packages, but its compatibility with this title in the current Android pipeline has not been demonstrated. The upstream Mac count of 45,296 shaders is a comparison point, not a required count for different DLC inputs.
- Build an independent test APK using -PnxApp=peanuts -PnxAppId=peanutsbl2 -PnxLabel="Peanuts BL2" -PnxGames=010096F00FF22000. Do not include this profile in the stable release list before validation.
- Test startup, graphics, audio, saves and both add-ons on Snapdragon 8s Gen 4 / Adreno 825 using the system driver and Turnip.
- Keep original frame pacing for initial tests; 30 FPS is the target, not a measured Android result. Higher frame rates and thermal tuning require measurements.

No game binaries, keys, extracted shaders, or packs are committed. No Android build or device tests have been performed.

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
