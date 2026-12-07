package dev.nxnative.android;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Temporary presentation test, independent of guest code and the achievement research branch.
 * No audio, file I/O, polling, input interception or synthetic achievement records. */
final class VaultAchievementPreview {
    private final Activity activity;
    private final FrameLayout root;
    private FrameLayout card;
    private Runnable expire;
    private int epoch;
    VaultAchievementPreview(Activity activity, FrameLayout root) { this.activity = activity; this.root = root; }
    private int dp(float n) { return Math.round(n * activity.getResources().getDisplayMetrics().density); }

    void dismiss() {
        epoch++;
        FrameLayout old = card;
        card = null;
        if (old != null) {
            if (expire != null) old.removeCallbacks(expire);
            old.animate().withEndAction(null).cancel();
            if (old.getParent() == root) root.removeView(old);
        }
        expire = null;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(activity);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        t.setIncludeFontPadding(false);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    void show() {
        dismiss();
        if (!root.isAttachedToWindow() || activity.isFinishing() || activity.isDestroyed() ||
                root.getWidth() < dp(150) || root.getHeight() < dp(80)) return;
        boolean pt = dev.peanuts.ui.VaultLocale.portuguese(activity);
        FrameLayout panel = new FrameLayout(activity);
        panel.setClickable(false);
        panel.setFocusable(false);
        panel.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        panel.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{0xf0211e1c, 0xf019191d});
        bg.setCornerRadius(dp(8));
        bg.setStroke(dp(1), 0xffd78225);
        panel.setBackground(bg);

        // The same simple Vault stencil motif used by VaultStyle; a placeholder until the
        // owner supplies the final popup design. Static artwork, no asset downloads.
        View watermark = new View(activity) {
            private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path mark = new Path();
            @Override protected void onDraw(Canvas c) {
                super.onDraw(c);
                float x=getWidth()*.5f,y=getHeight()*.5f,r=Math.min(x,y)*.78f;
                p.setColor(0x39ff9628);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,r*.12f));
                p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
                c.drawCircle(x,y,r,p);
                mark.reset();mark.moveTo(x-r*.65f,y+r*.60f);mark.lineTo(x,y-r*.85f);mark.lineTo(x+r*.65f,y+r*.60f);
                c.drawPath(mark,p);
            }
        };
        watermark.setClickable(false);
        watermark.setFocusable(false);
        watermark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        panel.addView(watermark,new FrameLayout.LayoutParams(dp(88),dp(88),Gravity.END|Gravity.CENTER_VERTICAL));
        LinearLayout words = new LinearLayout(activity);
        words.setOrientation(LinearLayout.VERTICAL);
        words.setPadding(dp(14),dp(12),dp(18),dp(12));
        words.setClickable(false);
        words.setFocusable(false);
        words.addView(text(pt?"PRÉVIA • CONQUISTA":"PREVIEW • ACHIEVEMENT",11,0xffffa444,true));
        TextView title=text(pt?"A primeira é grátis":"First One's Free",17,Color.WHITE,true);
        LinearLayout.LayoutParams titleLp=new LinearLayout.LayoutParams(-1,-2);titleLp.topMargin=dp(5);
        words.addView(title,titleLp);
        TextView sub=text(pt?"Apenas teste visual — sem desbloqueio":"Visual test only — no unlock",12,0xffc6c1bc,false);
        LinearLayout.LayoutParams subLp=new LinearLayout.LayoutParams(-1,-2);subLp.topMargin=dp(4);
        if(VaultSettings.description(activity))words.addView(sub,subLp);
        LinearLayout content=new LinearLayout(activity);content.setGravity(Gravity.CENTER_VERTICAL);
        content.setPadding(dp(10),0,0,0);
        if(VaultSettings.icon(activity)){
            android.widget.ImageView icon=dev.peanuts.achievements.VaultAchievementArt.view(activity,"first_gun",false,true);
            content.addView(icon,new LinearLayout.LayoutParams(dp(52),dp(52)));
        }
        content.addView(words,new LinearLayout.LayoutParams(0,-2,1));
        panel.addView(content,new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER));
        int width=Math.min(dp(340),root.getWidth()-dp(24));
        FrameLayout.LayoutParams position=new FrameLayout.LayoutParams(width,-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL);
        position.topMargin=dp(14);
        android.view.WindowInsets insets=root.getRootWindowInsets();
        if(insets!=null)position.topMargin+=insets.getSystemWindowInsetTop();
        root.addView(panel,position);
        card=panel;
        final int ticket=epoch;
        boolean animate=Build.VERSION.SDK_INT<26 || ValueAnimator.areAnimatorsEnabled();
        if(animate) {
            panel.setAlpha(0f);panel.setTranslationY(-dp(90));panel.setScaleX(.94f);panel.setScaleY(.94f);
            panel.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
                .setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f)).setDuration(420).start();
        }
        expire=()->{
            if(ticket!=epoch || card!=panel)return;
            if(!animate){dismiss();return;}
            panel.animate().alpha(0f).translationY(-dp(72)).scaleX(.97f).scaleY(.97f)
                .setInterpolator(new android.view.animation.AccelerateInterpolator()).setDuration(260)
                .withEndAction(()->{if(ticket==epoch)dismiss();}).start();
        };
        panel.postDelayed(expire,400+VaultSettings.duration(activity)*1000L);
        AccessibilityManager manager=(AccessibilityManager)activity.getSystemService(Activity.ACCESSIBILITY_SERVICE);
        if(manager!=null&&manager.isEnabled())panel.announceForAccessibility(pt?"Prévia de conquista, apenas teste":"Achievement preview, test only");
    }
}
