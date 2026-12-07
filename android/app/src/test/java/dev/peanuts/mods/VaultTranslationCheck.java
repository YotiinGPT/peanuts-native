package dev.peanuts.mods;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

public final class VaultTranslationCheck {
    private static final String TITLE = VaultTranslation.TITLE;
    private static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    private static void put(File root, String name) throws Exception {
        File f = new File(root, name);
        f.getParentFile().mkdirs();
        Files.write(f.toPath(), new byte[]{1});
    }
    private static ModStore.Mod mod(File root, String name, boolean enabled, boolean translation, boolean dlc, boolean code) throws Exception {
        File dir = new File(root, name);
        dir.mkdirs();
        put(dir, translation ? "romfs/WillowGame/CookedSwitch/Coalesced_INT.bin" : "romfs/other.bin");
        if (dlc) for (String f : new String[]{"WillowGame.int", "WillowMenu.int", "Ake_Anemone_VO.int"})
            put(dir, "aoc/2/romfs/WillowGame/DLC/Switch/Anemone/Compat/Localization/INT/" + f);
        if (code) put(dir, "exefs/main");
        ModStore.Mod m = new ModStore.Mod(dir);
        m.name = name; m.version = "1"; m.enabled = enabled; m.kind = code ? ModStore.KIND_CODE : ModStore.KIND_FILES;
        m.order = ModStore.list(root, TITLE).size();
        ModStore.save(m);
        return m;
    }
    public static void main(String[] args) throws Exception {
        File root = Files.createTempDirectory("vault-localization").toFile();
        mod(root, "other", true, false, false, false);
        mod(root, "old", true, true, false, false);
        mod(root, "rev4", false, true, true, false);
        mod(root, "code", true, true, false, true);
        List<ModStore.Mod> langs = VaultTranslation.candidates(ModStore.list(root, TITLE));
        check(langs.size() == 2 && !VaultTranslation.lilith(langs.get(0)) && VaultTranslation.lilith(langs.get(1)));
        VaultTranslation.select(root, TITLE, "rev4");
        List<ModStore.Mod> mods = ModStore.list(root, TITLE);
        check(mods.get(0).dir.getName().equals("rev4") && mods.get(0).enabled);
        check(ModStore.enabledAddOnRomfsDirs(mods).get(2).get(0).equals(mods.get(0).addOnRomfs(2)));
        check(mods.stream().filter(m -> m.dir.getName().equals("old")).noneMatch(m -> m.enabled));
        VaultTranslation.select(root, TITLE, null);
        mods = ModStore.list(root, TITLE);
        check(VaultTranslation.candidates(mods).stream().noneMatch(m -> m.enabled));
        check(mods.stream().filter(m -> m.dir.getName().equals("other") || m.dir.getName().equals("code")).allMatch(m -> m.enabled));
        try { VaultTranslation.select(root, TITLE, "missing"); throw new AssertionError(); } catch (java.io.IOException expected) {}
        System.out.println("Vault localization selection regression checks passed");
    }
}
