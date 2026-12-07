package dev.peanuts.achievements;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
/** Single-writer local journal. Only a verified game-event adapter may call recordVerified.
 * No adapter is wired yet. Local records are not Steam achievements. */
final class VaultProgress {
    static final String REWARD_EN="Legendary Vault Hunter", REWARD_PT="Caça-Arcas Lendário";
    private final Path path;
    private final Map<String,Long> earned=new LinkedHashMap<>();
    VaultProgress(Path path) throws IOException {
        this.path=path;
        if(Files.exists(path)) {
            if(Files.size(path)>32768)throw new IOException("oversized journal");
            for(String l:Files.readAllLines(path,StandardCharsets.UTF_8)) {
                String[] p=l.split("\\t",-1);
                if(p.length!=2||VaultCatalog.get(p[0])==null||earned.containsKey(p[0]))throw new IOException("invalid achievement journal");
                try { long when=Long.parseLong(p[1]); if(when<=0)throw new NumberFormatException(); earned.put(p[0],when); }
                catch(NumberFormatException e){throw new IOException("invalid timestamp",e);}
            }
        }
    }
    synchronized int count(){return earned.size();}
    synchronized boolean reward(){return earned.size()==VaultCatalog.ALL.size();}
    synchronized boolean unlocked(String id){return earned.containsKey(id);}
    synchronized Map<String,Long> snapshot(){return Collections.unmodifiableMap(new LinkedHashMap<>(earned));}
    enum Result { ALREADY, UNLOCKED, ALL_COMPLETE }
    synchronized Result recordVerified(String id,long time)throws IOException {
        if(VaultCatalog.get(id)==null||time<=0)throw new IllegalArgumentException("unknown id or timestamp");
        if(earned.containsKey(id))return Result.ALREADY;
        Map<String,Long> next=new LinkedHashMap<>(earned);next.put(id,time);
        Path dir=path.toAbsolutePath().getParent();Files.createDirectories(dir);
        Path tmp=Files.createTempFile(dir,"vault-ach-",".tmp");
        try {
            try(FileOutputStream out=new FileOutputStream(tmp.toFile())){
                for(Map.Entry<String,Long> e:next.entrySet())out.write((e.getKey()+"\t"+e.getValue()+"\n").getBytes(StandardCharsets.UTF_8));
                out.getFD().sync();
            }
            Files.move(tmp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        }finally{Files.deleteIfExists(tmp);}
        earned.clear();earned.putAll(next);
        return reward()?Result.ALL_COMPLETE:Result.UNLOCKED;
    }
}
