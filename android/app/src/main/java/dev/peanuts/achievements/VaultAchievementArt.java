package dev.peanuts.achievements;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.widget.ImageView;
import java.io.InputStream;

/** Only APK-local artwork. Never downloads during gameplay. */
public final class VaultAchievementArt {
    private VaultAchievementArt(){}
    public static ImageView view(Context c,String id,boolean hidden,boolean unlocked){
        ImageView v=new ImageView(c);
        v.setScaleType(ImageView.ScaleType.FIT_CENTER);
        v.setImportantForAccessibility(android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        v.setBackgroundColor(0xff1b222b);
        Bitmap b=null;
        if(!hidden&&VaultCatalog.get(id)!=null)try(InputStream in=c.getAssets().open("vault_achievements/"+id+".png")){
            b=BitmapFactory.decodeStream(in);
        }catch(java.io.IOException ignored){}
        if(b!=null)v.setImageBitmap(b);
        else v.setImageResource(hidden?android.R.drawable.ic_lock_lock:android.R.drawable.btn_star_big_on);
        if(!unlocked){ColorMatrix m=new ColorMatrix();m.setSaturation(0);v.setColorFilter(new ColorMatrixColorFilter(m));v.setAlpha(.68f);}
        return v;
    }
}
