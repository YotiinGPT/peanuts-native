package dev.nxnative.android;

import android.app.Activity;
import android.content.Context;
import java.io.File;
import java.io.IOException;
import java.util.List;
import dev.peanuts.mods.VaultBuiltinPack;
import dev.peanuts.mods.VaultTranslation;

final class VaultBuiltinLanguage {
    private VaultBuiltinLanguage() {}
    static boolean applies(String title) {
        return dev.peanuts.ui.VaultStyle.active() && VaultTranslation.TITLE.equalsIgnoreCase(title);
    }
    static boolean pt(Context c) {
        return Prefs.open(c,"vault_builtin_language").getBoolean("pt",true);
    }
    static String label(Context c) {
        return pt(c) ? "Português (Brasil) — Rev4" : "English — Original";
    }
    static void choose(Activity a,Runnable done) {
        new PadFocus.Builder(a).setTitle("Game language")
            .setSingleChoiceItems(new String[]{"Português (Brasil) — Rev4","English — Original"},pt(a)?0:1,(d,w)->{
                if(Prefs.open(a,"vault_builtin_language").edit().putBoolean("pt",w==0).commit()) {
                    d.dismiss(); done.run();
                }
            }).setNegativeButton("Cancel",null).show();
    }
    static String apply(Context c,List<String> env) throws IOException {
        env.add("DM_LANG=en-US"); // Both choices read the game's native INT localization.
        if(!pt(c)) return "English original; internal translation disabled";
        File parent=new File(c.getFilesDir(),"vault_localization");
        File root=VaultBuiltinPack.prepare(c.getAssets().open(VaultBuiltinPack.ASSET),parent);
        VaultBuiltinPack.prepend(env,"DM_ROMFS_OVERLAY",new File(root,"base"));
        VaultBuiltinPack.prepend(env,"DM_AOC_OVERLAY_2",new File(root,"dlc2"));
        return "built-in PT-BR Rev4 active (base + Lilith)";
    }
}
