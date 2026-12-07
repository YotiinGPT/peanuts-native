package dev.nxnative.android;
import java.io.*;
import java.nio.file.*;
import java.util.List;
public final class VaultBackupLibraryCheck {
    static void check(boolean v){if(!v)throw new AssertionError();}
    public static void main(String[] args)throws Exception{
        File root=Files.createTempDirectory("vault-library").toFile();
        try{
            File live=new File(root,"live"),a=new File(root,"a"),b=new File(root,"b");
            check(live.mkdir());Files.writeString(new File(live,"Save0001.sav").toPath(),"example");
            File first=SaveStore.backup(live,a,"20261207-120000").dir;
            VaultBackupLibrary.requireListed(first,List.of(a,b),live);
            File second=VaultBackupLibrary.copy(first,b,first.getName());
            check(VaultBackupLibrary.verified(second).files==1);
            check(Files.readString(new File(live,"Save0001.sav").toPath()).equals("example"));
            VaultBackupLibrary.remove(first);check(!first.exists()&&second.exists());
            File imported=VaultBackupLibrary.importCopy(live,a,"20261207-120001");
            check(VaultBackupLibrary.verified(imported).files==1);
            try{VaultBackupLibrary.requireListed(live,List.of(a,b),live);throw new AssertionError();}catch(IOException expected){}
            Files.writeString(new File(second,"main/Save0001.sav").toPath(),"bad");
            try{VaultBackupLibrary.copy(second,a,"bad");throw new AssertionError();}catch(IOException expected){}
            check(second.exists()&&SaveStore.list(a).size()==1);
            System.out.println("Vault backup library copy/import/delete and corruption guard OK");
        }finally{SaveStore.deleteTree(root);}
    }
}
