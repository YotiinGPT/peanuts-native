package dev.nxnative.android;

import android.content.Context;
import android.content.SharedPreferences;

/** Explicit, opt-in presets. They never alter the driver, NUP, save or native code. */
final class VaultSettings {
    private VaultSettings(){}
    static String tr(Context c,String en,String pt){return dev.peanuts.ui.VaultLocale.portuguese(c)?pt:en;}
    static boolean applies(String id){return dev.peanuts.ui.VaultStyle.active()&&"010096F00FF22000".equalsIgnoreCase(id);}
    private static final int[] FPS={30,40,60}, SCALE={4,3,3}, UPSCALE={2,2,4};
    private static final float[] SHARP={0.5f,0.5f,0.5f};
    private static String name(Context c,int i){return i==0?tr(c,"Economy","Economia"):i==1?tr(c,"Balanced","Equilibrado"):tr(c,"Performance","Desempenho");}
    private static int current(Context c,String id){
        int cap=Prefs.limited(id)?Prefs.paceCap(c,id):Prefs.fpsCap(c,id);
        for(int i=0;i<3;i++)if(cap==FPS[i]&&ResScale.quarters(c,id)==SCALE[i]&&GameUpscaler.mode(c,id)==UPSCALE[i]&&
            (UPSCALE[i]!=GameUpscaler.MODE_FSR||GameUpscaler.sharp(c,id)==SHARP[i])&&!Prefs.vaultTextureFilter(c,id))return i;
        return -1;
    }
    static String profile(Context c,String id){int i=current(c,id);return i<0?tr(c,"Custom","Personalizado"):name(c,i);}
    static void choose(MainActivity c,String id,Runnable again){
        String[] labels={
            tr(c,"Economy • 30 fps • 1x • FSR 1 Soft","Economia • 30 FPS • 1x • FSR 1 suave"),
            tr(c,"Balanced • 40 fps • 0.75x • FSR 1 Soft","Equilibrado • 40 FPS • 0,75x • FSR 1 suave"),
            tr(c,"Performance • 60 fps • 0.75x • SGSR 1","Desempenho • 60 FPS • 0,75x • SGSR 1"),
            tr(c,"Keep current custom settings","Manter configurações atuais")};
        int now=current(c,id);
        new PadFocus.Builder(c).setTitle(tr(c,"Graphics profiles","Perfis gráficos"))
            .setSingleChoiceItems(labels,now<0?3:now,(dialog,which)->{
                dialog.dismiss();if(which==3)return;
                new PadFocus.Builder(c).setTitle(name(c,which))
                    .setMessage(tr(c,"Apply FPS target, render scale and upscaler? Extra texture filtering will be off. Driver and other settings are kept. Restart the game to apply. Targets are not guaranteed.","Aplicar limite de FPS, escala de renderização e upscaler? A filtragem extra ficará desligada. Driver e demais ajustes serão mantidos. Reinicie o jogo. Os FPS são metas, não garantias."))
                    .setNegativeButton(tr(c,"Cancel","Cancelar"),null).setPositiveButton(tr(c,"Apply","Aplicar"),(d,w)->{
                        Prefs.fpsCap(c,id,FPS[which]);ResScale.set(c,id,SCALE[which]);
                        GameUpscaler.mode(c,id,UPSCALE[which]);if(UPSCALE[which]==GameUpscaler.MODE_FSR)GameUpscaler.sharp(c,id,SHARP[which]);
                        Prefs.vaultTextureFilter(c,id,false);again.run();
                    }).show();
            }).setNegativeButton(tr(c,"Cancel","Cancelar"),null).show();
    }
    private static SharedPreferences prefs(Context c){return c.getSharedPreferences("vault_achievement_options",Context.MODE_PRIVATE);}
    static boolean icon(Context c){return prefs(c).getBoolean("icon",true);}
    static boolean description(Context c){return prefs(c).getBoolean("description",true);}
    static boolean notifications(Context c){return prefs(c).getBoolean("notifications",true);}
    static int duration(Context c){int d=prefs(c).getInt("seconds",3);return d==2||d==5?d:3;}
    static void achievementOptions(MainActivity c,Runnable again){
        String[] names={tr(c,"Automatic notifications (future unlocks)","Notificações automáticas (desbloqueios futuros)"),tr(c,"Show icon","Mostrar ícone"),tr(c,"Show description","Mostrar descrição")};
        boolean[] checked={notifications(c),icon(c),description(c)};
        String[] keys={"notifications","icon","description"};
        new PadFocus.Builder(c).setTitle(tr(c,"Achievement notifications","Notificações de conquistas"))
            .setMultiChoiceItems(names,checked,(d,i,on)->prefs(c).edit().putBoolean(keys[i],on).apply())
            .setNeutralButton(tr(c,"Duration","Duração"),(d,w)->{
                int[] seconds={2,3,5};int now=duration(c)==2?0:duration(c)==5?2:1;
                new PadFocus.Builder(c).setTitle(tr(c,"Popup duration","Duração do popup"))
                    .setSingleChoiceItems(new String[]{"2 s","3 s","5 s"},now,(x,i)->{prefs(c).edit().putInt("seconds",seconds[i]).apply();x.dismiss();again.run();})
                    .setNegativeButton(tr(c,"Cancel","Cancelar"),null).show();
            }).setPositiveButton(tr(c,"Close","Fechar"),(d,w)->again.run()).show();
    }
}
