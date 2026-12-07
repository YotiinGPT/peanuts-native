package dev.nxnative.android;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Pure path policy, independent of the game installation and the live save. */
final class VaultSavePaths {
    static final String BL2 = "010096F00FF22000";
    private static final String RELATIVE = "Vault Native/Save Backups/Borderlands 2";
    private VaultSavePaths() {}
    static boolean applies(boolean vault, String titleId) {
        return vault && BL2.equalsIgnoreCase(titleId);
    }
    static File dedicated(File base) { return new File(base, RELATIVE); }
    static File shared(File downloads, File legacy, boolean vault, String titleId) {
        return applies(vault,titleId) ? dedicated(downloads) : legacy;
    }
    static File local(File appRoot, File legacy, boolean vault, String titleId) {
        return applies(vault,titleId) ? dedicated(appRoot) : legacy;
    }
    static List<File> readable(File shared, File local, File oldShared, File oldLocal, boolean sharedAccess) {
        List<File> out = new ArrayList<>();
        if (sharedAccess) add(out, shared);
        add(out, local);
        if (sharedAccess) add(out, oldShared);
        add(out, oldLocal);
        return out;
    }
    private static void add(List<File> out, File f) {
        if (f == null) return;
        for (File old : out) {
            try { if (old.getCanonicalFile().equals(f.getCanonicalFile())) return; }
            catch (java.io.IOException e) { if (old.getAbsoluteFile().equals(f.getAbsoluteFile())) return; }
        }
        out.add(f);
    }
}
