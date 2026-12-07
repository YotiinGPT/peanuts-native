# Vault Native 0.1.17 — initial mods

User supplied three archives for initial porting. Do not redistribute the PC video assets or original mod files.

## Graphics: Skip intro videos (experimental)

Sources: Nexus mods 432 (Skip Splash Videos / Intro_begone) and 372 (No-Intro-Splash). The first replaces six PC movie files; the second replaces startup/attract/loading videos and the PC splash bitmap. Its ReadMe also documents the engine argument `-NoStartupMovies`. Vault Native implements this alternative with the existing DM_GAME_ARGS_ADD mechanism, no third-party movie data. The host passes arguments to nn::os::SetHostArgc/Argv before nninitStartup. Whether the BL2 Switch build actually honors this flag remains unverified. Disabled by default; restarting applies the change. No NUP or save modification. Do not suppress story movies or loading screens via generic file hooks. A previous device FS log confirmed reads of WillowGame/Movies/2K_logo.bik, Gearbox_logo.bik, and Loading.bik at startup. Compare enabled/disabled runs with DM_FS=1, verify startup timing, campaign videos and loading. Revert if the flag is ignored or causes a regression.

## Game options: Fast Travel Anywhere (port pending)

Source: Nexus mod 273, user archive contains nine UE3 object property commands changing bSendOnly to false, not a Switch patch. These allow eligible one-way travel stations to be destinations; this is not teleporting from anywhere or unlocking all stations. No executable patch offsets are known. Do not expose an enabled switch yet. Port requires resolving the nine specific UE3 objects in BL2 Switch 1.0.2, identifying the serialized boolean property or a reliable native object API, and validating exact game build and original property values. Device log already shows the main GD_FastTravelStations_SF.xxx package, plus Orchid_Startup_SF.xxx, Sage_Startup_SF.xxx and Anemone_Startup_SF.xxx. These are starting points, not proof of object placement. Do not rewrite package bytes based on a blind string search, or execute BLCMM commands without a verified console/SDK bridge. Test normal travel progression and story gates, and keep per-DLC coverage explicit.

## Regression requirements

Keep built-in Rev4 and both DLC overlays, existing controls/FPS settings, package and signing identity; no other mods in this release. CI checks exact bundled localization resource and startup argument construction. On-device tests are still required for actual startup behavior.
