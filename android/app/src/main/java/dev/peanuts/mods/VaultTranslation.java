package dev.peanuts.mods;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Vault's BL2 localization selector uses the existing, per-game RomFS and AOC overlays.
 * The player's translation ZIP stays outside the APK and the NUP. Never touch code mods,
 * cheats, saves, shader caches or the game's own files. */
public final class VaultTranslation {
    private VaultTranslation() {}
    public static final String TITLE = "010096F00FF22000";
    private static final String BASE = "WillowGame/CookedSwitch/Coalesced_INT.bin";
    private static final String DLC = "WillowGame/DLC/Switch/Anemone/Compat/Localization/INT/";
    private static boolean file(File root, String path) {
        File f = new File(root, path);
        return f.isFile() && f.length() > 0;
    }
    public static boolean base(ModStore.Mod m) { return file(m.romfs(), BASE); }
    public static boolean lilith(ModStore.Mod m) {
        File root = m.addOnRomfs(2);
        return file(root, DLC + "WillowGame.int")
            && file(root, DLC + "WillowMenu.int")
            && file(root, DLC + "Ake_Anemone_VO.int");
    }
    public static boolean candidate(ModStore.Mod m) {
        return !m.hasCode() && !m.hasExefs() && !m.hasExefsPatches()
            && !m.hasCheats() && !m.hasSdcard() && (base(m) || lilith(m));
    }
    public static List<ModStore.Mod> candidates(List<ModStore.Mod> mods) {
        List<ModStore.Mod> out = new ArrayList<>();
        for (ModStore.Mod m : mods) if (candidate(m)) out.add(m);
        return out;
    }
    /** A null selection disables only recognized file-only localization mods.
     * Read the current manifests again to reject stale dialog selections. */
    public static void select(File root, String titleId, String folder) throws IOException {
        if (!TITLE.equalsIgnoreCase(titleId)) throw new IOException("Not Borderlands 2");
        List<ModStore.Mod> mods = ModStore.list(root, titleId);
        List<ModStore.Mod> langs = candidates(mods);
        ModStore.Mod chosen = null;
        for (ModStore.Mod m : langs) if (m.dir.getName().equals(folder)) chosen = m;
        if (folder != null && chosen == null) throw new IOException("Translation is no longer installed");
        // First disable competing localizations, then enable the selected one.
        for (ModStore.Mod m : langs) {
            boolean on = m == chosen;
            if (m.enabled && !on) ModStore.setEnabled(root, titleId, m.dir.getName(), false);
        }
        if (chosen != null) {
            if (!chosen.enabled) ModStore.setEnabled(root, titleId, folder, true);
            List<String> order = new ArrayList<>();
            order.add(folder);
            for (ModStore.Mod m : mods) if (!m.dir.getName().equals(folder)) order.add(m.dir.getName());
            ModStore.setOrder(root, titleId, order);
        }
    }
}
