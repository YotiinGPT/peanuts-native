package dev.peanuts.achievements;
import java.nio.file.*;
import java.util.*;
public class VaultProgressTest {
    public static void main(String[] args)throws Exception{
        if(VaultCatalog.ALL.size()!=75)throw new AssertionError("count");
        Set<String> ids=new HashSet<>();Map<String,Integer> counts=new HashMap<>();
        for(VaultCatalog.Entry e:VaultCatalog.ALL){if(!ids.add(e.id)||e.en.isEmpty()||e.pt.isEmpty()||e.goalEn.isEmpty()||e.goalPt.isEmpty())throw new AssertionError("catalog");counts.merge(e.group,1,Integer::sum);}
        if(!counts.equals(Map.of("base",50,"scarlett",3,"torgue",3,"hammerlock",3,"tina",10,"lilith",6)))throw new AssertionError(counts);
        Path dir=Files.createTempDirectory("vault-ach-test"),file=dir.resolve("progress.tsv");
        VaultProgress p=new VaultProgress(file);
        if(p.count()!=0||p.reward())throw new AssertionError("empty");
        for(int i=0;i<75;i++){
            String id=VaultCatalog.ALL.get(i).id;
            VaultProgress.Result r=p.recordVerified(id,i+1);
            if(r!=(i==74?VaultProgress.Result.ALL_COMPLETE:VaultProgress.Result.UNLOCKED))throw new AssertionError("result");
            if(p.recordVerified(id,999)!=VaultProgress.Result.ALREADY||p.count()!=i+1||p.reward()!=(i==74))throw new AssertionError("duplicate/reward");
        }
        p=new VaultProgress(file);if(!p.reward()||p.count()!=75||p.snapshot().get(VaultCatalog.ALL.get(0).id)!=1L)throw new AssertionError("reload");
        try{p.recordVerified("invalid",1);throw new AssertionError("unknown accepted");}catch(IllegalArgumentException expected){}
        Files.writeString(file,"invalid\t1\n");try{new VaultProgress(file);throw new AssertionError("corruption accepted");}catch(java.io.IOException expected){}
        Files.delete(file);Files.delete(dir);System.out.println("Vault achievements catalog and journal OK");
    }
}
