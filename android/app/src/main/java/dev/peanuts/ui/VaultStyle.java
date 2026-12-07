package dev.peanuts.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.widget.ImageView;
import dev.nxnative.android.BuildConfig;

/** Vault Native presentation only; leave the inherited runtime and storage identity intact. */
public final class VaultStyle {
    private VaultStyle() {}
    public static boolean active() { return "dev.nxnative.android.peanutsbl2".equals(BuildConfig.APPLICATION_ID); }

    public static String buildName(String upstream) {
        return active() && upstream.startsWith("peanuts-native-")
                ? "Vault Native " + upstream.substring("peanuts-native-".length()) : upstream;
    }

    public static boolean badge(Context c, ImageView image) {
        if (!active()) return false;
        int id = c.getResources().getIdentifier("vault_logo", "drawable", c.getPackageName());
        if (id == 0) return false;
        image.setImageDrawable(c.getDrawable(id));
        image.setBackground(null);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        return true;
    }

    public static void panel(GradientDrawable g, int fill, float radiusPx) {
        if (!active() || fill != 0xff1e4f7a) return;
        g.setColors(new int[] {0xff367eab, 0xff245b86, 0xff163950});
        g.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
        g.setCornerRadius(Math.min(radiusPx, radiusPx * 0.45f));
    }

    /** Launcher buttons only: defined cel-shaded edges and a modest Android elevation. */
    public static void button(GradientDrawable g, int fill, boolean primary, float density) {
        if (!active()) return;
        g.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
        g.setColors(primary ? new int[]{0xffffe981,0xfff2d13d,0xffd8a820}
                            : new int[]{0xff3677a1,0xff214e73,0xff17374f});
        g.setStroke(Math.max(1,Math.round(2*density)),primary?0xff74531c:0xff0c202e);
        g.setCornerRadius(8*density);
    }
    public static void depth(android.view.View v) {
        if (!active()) return;
        v.setElevation(3*v.getResources().getDisplayMetrics().density);
    }

    /** Static blue-black panel, subtle large diagonal geometry; no tiling or animation. */
    private static final Paint BACK = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static android.graphics.LinearGradient background;
    private static float lastX,lastY,lastH;
    public static void backdrop(Canvas c, float ox, float oy, float vw, float vh) {
        if (background == null || ox!=lastX || oy!=lastY || vh!=lastH) {
            background = new android.graphics.LinearGradient(ox,oy,ox,oy+Math.max(1,vh),
                new int[]{0xff203c50,0xff172a39,0xff111820},null,android.graphics.Shader.TileMode.CLAMP);
            lastX=ox;lastY=oy;lastH=vh;
        }
        BACK.setShader(background);BACK.setStyle(Paint.Style.FILL);
        c.drawRect(ox,oy,ox+vw,oy+vh,BACK);BACK.setShader(null);
        BACK.setColor(0x112f6c8e);
        Path shape=new Path();shape.moveTo(ox+vw*.72f,oy);shape.lineTo(ox+vw,oy);
        shape.lineTo(ox+vw,oy+vh*.78f);shape.lineTo(ox+vw*.30f,oy+vh);shape.close();
        c.drawPath(shape,BACK);
        BACK.setColor(0x223d7ba0);BACK.setStrokeWidth(1.2f);
        c.drawLine(ox+vw*.72f,oy,ox+vw*.30f,oy+vh,BACK);
    }
}
