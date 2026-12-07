package dev.peanuts.mods;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.*;
import java.util.*;
import java.util.zip.GZIPInputStream;

/** Exact, integrated Rev4 localization resource, stored inside the APK. No ZIP import or external storage. */
public final class VaultBuiltinPack {
    private VaultBuiltinPack() {}
    public static final String ASSET = "vault_ptbr_rev4.dat";
    public static final String SHA = "e3d811dea6f656bc930e8d7cc0e8bc55099d8f7c91ed362d1c61b6d80fb042ac";
    public static final String BASE = "base/WillowGame/CookedSwitch/Coalesced_INT.bin";
    public static final String DLC = "dlc2/WillowGame/DLC/Switch/Anemone/Compat/Localization/INT/";
    private static MessageDigest digest() throws IOException {
        try { return MessageDigest.getInstance("SHA-256"); }
        catch (NoSuchAlgorithmException e) { throw new IOException(e); }
    }
    private static String hex(byte[] data) {
        StringBuilder b = new StringBuilder();
        for (byte v : data) b.append(String.format(Locale.ROOT, "%02x", v & 255));
        return b.toString();
    }
    public static String sha(File f) throws IOException {
        MessageDigest d = digest();
        try (InputStream in = new FileInputStream(f)) {
            byte[] b = new byte[65536]; int n;
            while ((n=in.read(b)) != -1) d.update(b,0,n);
        }
        return hex(d.digest());
    }
    /** Extract only an exact verified resource. The staging directory must be new and private. */
    public static void extract(File resource, File stage) throws IOException {
        if (!SHA.equals(sha(resource))) throw new IOException("Embedded Rev4 SHA-256 mismatch");
        Set<String> seen = new HashSet<>();
        int base = 0, dlc = 0, credits = 0;
        long total = 0;
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(new FileInputStream(resource))))) {
            if (in.readInt() != 0x564c5434 || in.readInt() != 191) throw new IOException("Invalid embedded localization header");
            for (int i=0; i<191; i++) {
                int len = in.readUnsignedShort();
                if (len < 1 || len > 512) throw new IOException("Invalid entry name");
                byte[] path = new byte[len]; in.readFully(path);
                String n = new String(path, StandardCharsets.UTF_8);
                if (n.equals(BASE)) base++;
                else if (n.startsWith(DLC) && n.substring(DLC.length()).matches("[A-Za-z0-9_]+\\.int")) dlc++;
                else if (n.startsWith("credits/") && !n.substring(8).contains("/") && !n.contains("..") && !n.contains("\\")) credits++;
                else throw new IOException("Unexpected resource entry " + n);
                if (!seen.add(n)) throw new IOException("Duplicate entry");
                int size = in.readInt();
                if (size <= 0 || size > 16*1024*1024 || (total+=size) > 32L*1024*1024) throw new IOException("Invalid entry size");
                byte[] expected = new byte[32]; in.readFully(expected);
                MessageDigest d = digest();
                File out = new File(stage,n);
                if (!out.getParentFile().isDirectory() && !out.getParentFile().mkdirs()) throw new IOException("Cannot create localization path");
                byte[] buf = new byte[65536];
                try (OutputStream os = new FileOutputStream(out)) {
                    int remain=size;
                    while(remain>0) {
                        int k=Math.min(remain,buf.length); in.readFully(buf,0,k); os.write(buf,0,k); d.update(buf,0,k); remain-=k;
                    }
                }
                if (!MessageDigest.isEqual(expected,d.digest())) throw new IOException("Entry checksum mismatch: "+n);
            }
            if (in.read()!=-1 || base!=1 || dlc!=182 || credits!=8) throw new IOException("Incomplete Rev4");
        }
        if (!seen.contains(DLC+"WillowGame.int") || !seen.contains(DLC+"WillowMenu.int") || !seen.contains(DLC+"Subtitles.int") || !seen.contains("credits/Leia-me.txt")) throw new IOException("Missing critical localization file");
    }
    public static boolean ready(File dir) {
        return new File(dir,".complete").isFile() && new File(dir,BASE).isFile()
            && new File(dir,DLC+"WillowGame.int").isFile() && new File(dir,DLC+"WillowMenu.int").isFile();
    }
    public static void delete(File f) {
        File[] kids=f.listFiles(); if(kids!=null) for(File k:kids) delete(k); f.delete();
    }
    /** Publish a verified overlay directory atomically; never modify original game content. */
    public static synchronized File prepare(InputStream asset,File parent) throws IOException {
        File dest=new File(parent,SHA);
        if(ready(dest)) { asset.close(); return dest; }
        if(!parent.isDirectory()&&!parent.mkdirs()) { asset.close(); throw new IOException("Cannot create internal localization directory"); }
        File stage=null, source=null;
        try (InputStream in=asset) {
            stage=Files.createTempDirectory(parent.toPath(),".stage-").toFile();
            source=File.createTempFile(".rev4-",".dat",parent);
            try(OutputStream out=new FileOutputStream(source)) {
                byte[] b=new byte[65536]; int n; long count=0;
                while((n=in.read(b))!=-1) { count+=n; if(count>4L*1024*1024) throw new IOException("Resource too large"); out.write(b,0,n); }
            }
            extract(source,stage);
            Files.write(new File(stage,".complete").toPath(),SHA.getBytes(StandardCharsets.US_ASCII));
            if(dest.exists()) delete(dest);
            if(!stage.renameTo(dest)) throw new IOException("Cannot publish internal translation");
            return dest;
        } finally { if(source!=null)source.delete(); if(stage!=null&&stage.exists())delete(stage); }
    }
    public static void prepend(List<String> env,String key,File root) {
        String previous=null;
        for(String line:env) if(line.startsWith(key+"=")) previous=line.substring(key.length()+1);
        env.add(key+"="+root.getPath()+(previous==null||previous.isEmpty()?"":":"+previous));
    }
}
