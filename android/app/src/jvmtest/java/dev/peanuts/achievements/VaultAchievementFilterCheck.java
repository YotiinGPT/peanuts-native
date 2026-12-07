package dev.peanuts.achievements;
import java.util.*;
public final class VaultAchievementFilterCheck {
    public static void main(String[] args){
        VaultAchievementList model=VaultAchievementList.from(Collections.emptyMap(),true,false);
        int all=0;for(VaultAchievementList.Group g:model.groups)for(VaultAchievementList.Row r:g.rows){
            if(!VaultAchievementList.matches(r,"",0,null)||VaultAchievementList.matches(r,"",1,null)||!VaultAchievementList.matches(r,"",2,g.key))throw new AssertionError();
            if(r.hidden&&!VaultAchievementList.matches(r,"conquista secreta",0,null))throw new AssertionError();
            if(VaultAchievementList.matches(r,"",0,"unknown"))throw new AssertionError();
            all++;
        }
        if(all!=75)throw new AssertionError();
        System.out.println("Achievement search and status filters OK");
    }
}