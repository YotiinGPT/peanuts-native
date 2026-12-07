package dev.peanuts.achievements;
import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.media.MediaPlayer;
import java.io.File;
/** Presentation prototype; call only on UI thread following a persisted verified event.
 * Non-focusable, non-clickable centered overlay. No per-frame game callback. */
final class VaultAchievementPopup {
    private View current;
    private MediaPlayer sound;
    private int generation;
    private static int dp(Activity a,int n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
    void dismiss(){
        generation++;
        if(current!=null){current.animate().cancel();if(current.getParent() instanceof FrameLayout)((FrameLayout)current.getParent()).removeView(current);current=null;}
        if(sound!=null){sound.release();sound=null;}
    }
    void show(Activity a,FrameLayout root,VaultCatalog.Entry entry,String lang,boolean reward,boolean audio,boolean reducedMotion){
        dismiss(); if(a.isFinishing()||a.isDestroyed()||(!reward&&entry==null))return;
        boolean pt="pt".equals(lang), both="both".equals(lang);
        LinearLayout box=new LinearLayout(a);box.setOrientation(LinearLayout.VERTICAL);box.setGravity(Gravity.CENTER);
        box.setPadding(dp(a,20),dp(a,12),dp(a,20),dp(a,12));
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xee302318,0xee141820});
        bg.setCornerRadius(dp(a,12));bg.setStroke(dp(a,2),0xffff9d27);box.setBackground(bg);
        box.setClickable(false);box.setFocusable(false);box.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        TextView head=new TextView(a);head.setText(reward?(pt?"100% CONCLUÍDO":"100% COMPLETE"):(pt?"CONQUISTA DESBLOQUEADA":"ACHIEVEMENT UNLOCKED"));
        head.setTextColor(0xffffaa35);head.setTextSize(12);head.setGravity(Gravity.CENTER);box.addView(head);
        TextView title=new TextView(a);title.setText(reward?(pt?VaultProgress.REWARD_PT:VaultProgress.REWARD_EN):(pt?entry.pt:entry.en));
        title.setTextColor(Color.WHITE);title.setTypeface(Typeface.DEFAULT,Typeface.BOLD);title.setGravity(Gravity.CENTER);title.setTextSize(20);box.addView(title);
        if(both){TextView sub=new TextView(a);sub.setText(reward?VaultProgress.REWARD_PT:entry.pt);sub.setTextColor(0xffffd495);sub.setGravity(Gravity.CENTER);sub.setTextSize(14);box.addView(sub);}
        int width=Math.min(dp(a,340),Math.max(dp(a,120),root.getWidth()-dp(a,24)));
        root.addView(box,new FrameLayout.LayoutParams(width,FrameLayout.LayoutParams.WRAP_CONTENT,Gravity.CENTER));current=box;
        int ticket=generation;
        if(!reducedMotion){box.setAlpha(0);box.setScaleX(.88f);box.setScaleY(.88f);box.animate().alpha(1).scaleX(1).scaleY(1).setDuration(220).start();}
        if(audio)play(a);
        box.postDelayed(()->{if(ticket!=generation)return;if(reducedMotion){dismiss();return;}box.animate().alpha(0).setDuration(180).withEndAction(()->{if(ticket==generation)dismiss();}).start();},reward?3600:2200);
    }
    private void play(Activity a){
        File f=new File(a.getFilesDir(),"vault-achievements/legendary.ogg");
        if(!f.isFile()||f.length()>2*1024*1024)return;
        try{
            sound=new MediaPlayer();sound.setAudioAttributes(new android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_GAME).setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
            sound.setDataSource(f.getAbsolutePath());sound.setVolume(.65f,.65f);
            sound.setOnPreparedListener(p->{if(sound==p)p.start();});sound.setOnCompletionListener(p->{if(sound==p){sound=null;p.release();}});
            sound.setOnErrorListener((p,w,e)->{if(sound==p){sound=null;p.release();}return true;});sound.prepareAsync();
        }catch(Exception e){if(sound!=null){sound.release();sound=null;}}
    }
}
