package dev.nxnative.android;
import android.content.Context;
import android.content.SharedPreferences;
import java.io.File;

/** Local organization metadata only; no backup file or manifest is renamed. */
final class VaultBackupMeta {
    private VaultBackupMeta(){}
    private static SharedPreferences prefs(Context c){return c.getSharedPreferences("vault_backup_labels",Context.MODE_PRIVATE);}
    private static String key(File f){return SaveStore.canon(f);}
    static String alias(Context c,File f){return prefs(c).getString("name:"+key(f),"");}
    static boolean favorite(Context c,File f){return prefs(c).getBoolean("star:"+key(f),false);}
    static void alias(Context c,File f,String s){prefs(c).edit().putString("name:"+key(f),s.trim().replaceAll("[\\p{Cntrl}]"," ")).apply();}
    static void favorite(Context c,File f,boolean v){prefs(c).edit().putBoolean("star:"+key(f),v).apply();}
    static void clear(Context c,File f){prefs(c).edit().remove("name:"+key(f)).remove("star:"+key(f)).apply();}
    static void transfer(Context c,File from,File to,boolean move){
        String n=alias(c,from);boolean star=favorite(c,from);
        alias(c,to,n);favorite(c,to,star);
        if(move)clear(c,from);
    }
}