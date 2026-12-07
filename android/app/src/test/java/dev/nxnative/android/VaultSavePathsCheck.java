package dev.nxnative.android;
import java.io.File;
import java.nio.file.Files;
import java.util.List;

public final class VaultSavePathsCheck {
    private static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    public static void main(String[] args) throws Exception {
        File base=Files.createTempDirectory("vault-backup-paths").toFile();
        File downloads=new File(base,"Download"),app=new File(base,"app"),oldShared=new File(base,"roms/save-backups/010096F00FF22000"),oldLocal=new File(app,"save-backups/010096F00FF22000");
        File shared=VaultSavePaths.shared(downloads,oldShared,true,VaultSavePaths.BL2);
        File local=VaultSavePaths.local(app,oldLocal,true,VaultSavePaths.BL2.toLowerCase(java.util.Locale.ROOT));
        check(shared.equals(new File(downloads,"Vault Native/Save Backups/Borderlands 2")));
        check(local.equals(new File(app,"Vault Native/Save Backups/Borderlands 2")));
        check(VaultSavePaths.shared(downloads,oldShared,false,VaultSavePaths.BL2).equals(oldShared));
        check(VaultSavePaths.shared(downloads,oldShared,true,"other").equals(oldShared));
        check(VaultSavePaths.readable(shared,local,oldShared,oldLocal,true).equals(List.of(shared,local,oldShared,oldLocal)));
        check(VaultSavePaths.readable(shared,local,oldShared,oldLocal,false).equals(List.of(local,oldLocal)));
        check(VaultSavePaths.readable(oldShared,oldLocal,oldShared,oldLocal,true).size()==2);
        check(!shared.exists()&&!local.exists());
        Files.delete(base.toPath());
        System.out.println("Vault dedicated save-backup paths OK");
    }
}
