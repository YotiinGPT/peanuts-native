# Vault visual improvement — v0.1.18

Priority: stable 30 fps, temperature and visual quality on POCO F7. No gameplay mods or new texture packs.

Graphics > Visual enhancement > Enhanced texture filtering: default off, restart required. Only direct combined sampler/view pairs with filterable BC1/2/3/7 sRGB formats, trilinear minification, linear magnification, ordinary weighted non-comparison sampling, repeat U/V, LOD range >1 and original anisotropy <=1 are eligible. Device must support samplerAnisotropy and max>=2. Third sampler-cache variant; registration invalidates all variants; incompatible formats retain nearest fallback. No negative LOD bias, extra render target, extra shader or altered game files. May increase sampling bandwidth; zero performance cost not guaranteed. No reconstruction of original asset detail or Bink videos. Separate bindless samplers unchanged.

Existing FSR1 Soft/Softer RCAS (0.5/1 stop) can reduce oversharpening. SGSR1 one-pass and FSR1 EASU-only already exist. Preserve user upscaler choice. Presentation upscale affects final frames including videos only when scaled; not a video remaster.

A/B test: same driver, render scale, FPS cap, location and camera path, warmed shaders; 2–3 min per setting and 15 min for thermal trends. Capture matching screenshots, Share Logs, GPU time, frametime, 1% lows and temperature. Check [vault-visual] notes; if no eligible sampler notes, enhancement not demonstrated. Reject artifacts, repeatable FPS degradation or temperature regression. Native startup hotfix remains independent. AA and cutscene improvement remain research.
