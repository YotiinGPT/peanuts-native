package dev.peanuts.achievements;
import java.nio.file.*;
import java.util.*;

public final class VaultAchievementListTest {
    private static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args)throws Exception{
        Path dir=Files.createTempDirectory("vault-list"),file=dir.resolve("progress.tsv");
        VaultAchievementList empty=VaultAchievementList.load(file,true,false);
        check(empty.earned==0&&empty.total==75&&!empty.reward&&empty.groups.size()==6&&!Files.exists(file));
        check(empty.groups.get(0).rows.get(0).hidden);
        check(empty.groups.get(0).rows.get(0).title.equals("Conquista secreta"));
        check(!VaultAchievementList.load(file,false,true).groups.get(0).rows.get(0).hidden);
        VaultProgress journal=new VaultProgress(file);
        journal.recordVerified("first_gun",123);
        byte[] before=Files.readAllBytes(file);
        VaultAchievementList one=VaultAchievementList.load(file,true,false);
        check(one.earned==1&&one.groups.get(0).earned==1&&!one.reward);
        check(one.groups.get(0).rows.get(0).unlocked&&!one.groups.get(0).rows.get(0).hidden&&one.groups.get(0).rows.get(0).time==123);
        check(Arrays.equals(before,Files.readAllBytes(file)));
        for(VaultCatalog.Entry e:VaultCatalog.ALL)journal.recordVerified(e.id,456);
        check(VaultAchievementList.load(file,false,false).reward);
        Files.writeString(file,"bad\t1\n");
        try{VaultAchievementList.load(file,true,false);throw new AssertionError("corrupt journal accepted");}catch(java.io.IOException expected){}
        Files.delete(file);Files.delete(dir);
        System.out.println("Vault achievements read-only browser model OK");
    }
}
