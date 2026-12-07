package dev.nxnative.android;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Map;
import java.util.UUID;

/** Operates on finished backup copies, never on the game's live save. */
final class VaultBackupLibrary {
    private VaultBackupLibrary() {}
    private static File manifest(File dir) {
        return new File(dir.getParentFile(),dir.getName()+SaveStore.MANIFEST);
    }
    static SaveStore.Manifest verified(File dir) throws IOException {
        File mf=manifest(dir);
        if(!dir.isDirectory()||Files.isSymbolicLink(dir.toPath())||!mf.isFile()||Files.isSymbolicLink(mf.toPath()))
            throw new IOException("Not a finished backup");
        SaveStore.Manifest want=SaveStore.readManifest(mf);
        if(want.layout!=1&&want.layout!=2)throw new IOException("Unknown backup layout");
        String diff=want.diff(SaveStore.scan(dir));
        if(diff!=null)throw new IOException("Backup integrity: "+diff);
        return want;
    }
    static void requireListed(File from,java.util.List<File> roots,File live) throws IOException {
        if(from==null||from.getParentFile()==null||from.getName().startsWith(".")||Files.isSymbolicLink(from.toPath()))
            throw new IOException("Invalid backup path");
        boolean listed=false;
        for(File root:roots)if(SaveStore.same(root,from.getParentFile()))
            for(SaveStore.Backup b:SaveStore.list(root))if(SaveStore.same(b.dir,from)){listed=true;break;}
        if(!listed)throw new IOException("Backup no longer available");
        if(live!=null&&SaveStore.refuseSource(from,live)!=null)throw new IOException("Backup overlaps active save");
    }
    static File copy(File from,File to,String name) throws IOException {
        SaveStore.Manifest want=verified(from);
        return publish(from,to,name,want);
    }
    private static File publish(File from,File to,String name,SaveStore.Manifest want) throws IOException {
        if(SaveStore.inside(to,from)||SaveStore.inside(from,to)&&SaveStore.same(from.getParentFile(),to))
            throw new IOException("Choose a different backup folder");
        if(!to.isDirectory()&&!to.mkdirs())throw new IOException("Cannot create destination");
        String n=SaveStore.freeName(to,name);
        File tmp=new File(to,SaveStore.PARTIAL+n),dest=new File(to,n),mf=manifest(dest);
        boolean complete=false;
        try {
            if(!tmp.mkdir())throw new IOException("Cannot create temporary backup");
            SaveStore.copyTree(from,tmp);
            String diff=want.diff(SaveStore.scan(tmp));
            if(diff!=null)throw new IOException("Copy integrity: "+diff);
            SaveStore.writeManifest(want,mf);
            if(!tmp.renameTo(dest))throw new IOException("Cannot publish backup");
            complete=true;
            verified(dest);
            return dest;
        } finally {
            if(tmp.exists())SaveStore.deleteTree(tmp);
            if(!complete&&mf.exists())mf.delete();
        }
    }
    /** Import an exported backup, or normalize a raw save into a new verified backup.
     * Neither kind is restored automatically. Raw input is not proof of game compatibility. */
    static File importCopy(File from,File to,String stamp) throws IOException {
        if(manifest(from).isFile())return copy(from,to,stamp+"-import");
        SaveStore.Source source=SaveStore.source(from);
        if(source.manifest.files==0)throw new IOException("Empty save");
        File parent=from.getParentFile();
        File tmp=Files.createTempDirectory(parent.toPath(),".vault-import-").toFile();
        try {
            for(Map.Entry<String,File> e:source.parts.entrySet())
                SaveStore.copyTree(e.getValue(),new File(tmp,e.getKey()));
            SaveStore.Manifest want=source.manifest;
            want.layout=2;want.source="";
            return publish(tmp,to,stamp+"-import",want);
        }finally{SaveStore.deleteTree(tmp);}
    }
    static void remove(File from) throws IOException {
        // Do not follow symlinks or remove arbitrary folders. A corrupt payload can still
        // be deleted if it is a listed backup with a regular manifest.
        File mf=manifest(from);
        if(!from.isDirectory()||Files.isSymbolicLink(from.toPath())||!mf.isFile()||Files.isSymbolicLink(mf.toPath()))
            throw new IOException("Not a finished backup");
        File trash=new File(from.getParentFile(),".vault-deleted-"+UUID.randomUUID());
        if(!from.renameTo(trash))throw new IOException("Cannot remove backup folder");
        if(!mf.delete()){
            if(!trash.renameTo(from))throw new IOException("Backup retained in "+trash);
            throw new IOException("Cannot remove manifest; backup retained");
        }
        SaveStore.deleteTree(trash);
        if(trash.exists())throw new IOException("Backup hidden but cleanup incomplete: "+trash);
    }
}
