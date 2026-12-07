package dev.peanuts.achievements;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.widget.*;
import android.view.View;
import java.io.File;
import java.text.DateFormat;
import java.util.Date;
import dev.peanuts.ui.VaultStyle;

/** Read-only achievements browser. No game hook, unlock controls, or save writes.
 * Call from a Vault-only launcher/menu row; load the journal only on opening. */
public final class VaultAchievementBrowser {
    private VaultAchievementBrowser(){}
    private static int dp(Activity a,int n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
    private static String tr(boolean pt,String p,String e){return pt?p:e;}
    private static TextView text(Activity a,String value,int size,int color,boolean bold){
        TextView t=new TextView(a);t.setText(value);t.setTextSize(size);t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;
    }
    private static String group(String id,boolean pt){
        switch(id){
            case "base": return tr(pt,"Jogo base","Base game");
            case "scarlett": return "Captain Scarlett";
            case "torgue": return "Mr. Torgue";
            case "hammerlock": return "Sir Hammerlock";
            case "tina": return "Tiny Tina";
            case "lilith": return "Commander Lilith";
            default:return id;
        }
    }
    public static void readCount(Activity a,java.util.function.IntConsumer result){
        new Thread(()->{
            int count;
            try{count=VaultAchievementList.load(new File(a.getFilesDir(),"vault-achievements/progress.tsv").toPath(),false,false).earned;}
            catch(java.io.IOException|RuntimeException e){count=-1;}
            final int value=count;
            a.runOnUiThread(()->{if(!a.isFinishing()&&!a.isDestroyed())result.accept(value);});
        },"vault-achievement-count").start();
    }
    public static void open(Activity a,boolean pt){
        if(!VaultStyle.active()||a.isFinishing()||a.isDestroyed())return;
        File journal=new File(a.getFilesDir(),"vault-achievements/progress.tsv");
        new Thread(()->{
            VaultAchievementList model;
            try{model=VaultAchievementList.load(journal.toPath(),pt,false);}
            catch(java.io.IOException|RuntimeException e){
                a.runOnUiThread(()->{if(!a.isFinishing()&&!a.isDestroyed())
                    new AlertDialog.Builder(a).setTitle(tr(pt,"Conquistas","Achievements"))
                        .setMessage(tr(pt,"Não foi possível ler o progresso. Nenhum registro foi alterado.","Could not read progress. No records were changed."))
                        .setPositiveButton(android.R.string.ok,null).show();});return;
            }
            a.runOnUiThread(()->{if(!a.isFinishing()&&!a.isDestroyed())show(a,pt,model);});
        },"vault-achievements-read").start();
    }
    private static void show(Activity a,boolean pt,VaultAchievementList model){
        ScrollView scroll=new ScrollView(a); LinearLayout root=new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(a,18),dp(a,12),dp(a,18),dp(a,16));
        root.setBackgroundColor(0xff171b22);scroll.addView(root);
        root.addView(text(a,model.earned+" / "+model.total+"  •  "+(model.earned*100/model.total)+"%",24,0xffffb44b,true));
        ProgressBar bar=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);
        bar.setMax(model.total);bar.setProgress(model.earned);root.addView(bar);
        root.addView(text(a,tr(pt,"Caça-Arcas Lendário","Legendary Vault Hunter")+" — "+(model.reward?tr(pt,"Conquistado","Earned"):tr(pt,"Requer 100%","Requires 100%")),16,model.reward?0xffffc54d:0xffadb4c0,true));
        root.addView(text(a,tr(pt,"Progresso local. A detecção automática ainda está em desenvolvimento.","Local progress. Automatic detection is still in development."),12,0xffadb4c0,false));
        EditText search=new EditText(a);search.setSingleLine(true);
        search.setTextColor(Color.WHITE);search.setHintTextColor(0xffadb4c0);
        search.setHint(tr(pt,"Pesquisar conquistas","Search achievements"));
        root.addView(search,new LinearLayout.LayoutParams(-1,-2));
        Spinner status=new Spinner(a);Spinner dlc=new Spinner(a);
        status.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_spinner_dropdown_item,new String[]{
            tr(pt,"Todas","All"),tr(pt,"Desbloqueadas","Unlocked"),tr(pt,"Bloqueadas","Locked")}));
        String[] groups=new String[VaultAchievementList.GROUPS.size()+1];groups[0]=tr(pt,"Todas as DLCs","All groups");
        for(int i=1;i<groups.length;i++)groups[i]=group(VaultAchievementList.GROUPS.get(i-1),pt);
        dlc.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_spinner_dropdown_item,groups));
        root.addView(status);root.addView(dlc);
        Button history=new Button(a);history.setText(tr(pt,"Últimos desbloqueios","Recent unlocks"));root.addView(history);
        history.setOnClickListener(v->{
            java.util.List<VaultAchievementList.Row> earned=new java.util.ArrayList<>();
            for(VaultAchievementList.Group g:model.groups)for(VaultAchievementList.Row r:g.rows)if(r.unlocked)earned.add(r);
            earned.sort((x,y)->Long.compare(y.time,x.time));
            String[] rows=new String[earned.size()];
            for(int i=0;i<rows.length;i++)rows[i]=earned.get(i).title+"\n"+DateFormat.getDateTimeInstance().format(new Date(earned.get(i).time));
            AlertDialog.Builder d=new AlertDialog.Builder(a).setTitle(tr(pt,"Últimos desbloqueios","Recent unlocks")).setPositiveButton(tr(pt,"Fechar","Close"),null);
            if(rows.length==0)d.setMessage(tr(pt,"Nenhuma conquista desbloqueada.","No unlocked achievements."));
            else d.setItems(rows,null);
            d.show();
        });
        TextView empty=text(a,tr(pt,"Nenhuma conquista encontrada.","No matching achievements."),14,0xffadb4c0,false);
        empty.setVisibility(View.GONE);root.addView(empty);
        java.util.Map<String,TextView> headings=new java.util.LinkedHashMap<>();
        java.util.Map<VaultAchievementList.Row,View> items=new java.util.LinkedHashMap<>();
        for(VaultAchievementList.Group g:model.groups){
            TextView h=text(a,group(g.key,pt)+"  "+g.earned+"/"+g.rows.size(),18,0xffffb44b,true);
            h.setPadding(0,dp(a,18),0,dp(a,6));root.addView(h);headings.put(g.key,h);
            for(VaultAchievementList.Row r:g.rows){
                LinearLayout line=new LinearLayout(a);line.setOrientation(LinearLayout.VERTICAL);line.setPadding(dp(a,10),dp(a,8),dp(a,10),dp(a,8));line.setBackgroundColor(r.unlocked?0xff26392d:0xff242b35);
                LinearLayout horizontal=new LinearLayout(a);horizontal.setGravity(android.view.Gravity.CENTER_VERTICAL);
                ImageView art=VaultAchievementArt.view(a,r.id,r.hidden,r.unlocked);
                horizontal.addView(art,new LinearLayout.LayoutParams(dp(a,48),dp(a,48)));
                LinearLayout labels=new LinearLayout(a);labels.setOrientation(LinearLayout.VERTICAL);labels.setPadding(dp(a,12),0,0,0);
                labels.addView(text(a,(r.unlocked?"✓  ":"○  ")+r.title,15,Color.WHITE,true));
                labels.addView(text(a,r.goal,13,0xffc4ccd5,false));
                if(r.unlocked)labels.addView(text(a,DateFormat.getDateTimeInstance().format(new Date(r.time)),11,0xffb7d5bd,false));
                horizontal.addView(labels,new LinearLayout.LayoutParams(0,-2,1));line.addView(horizontal);
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(a,4);root.addView(line,lp);items.put(r,line);
            }
        }
        Runnable filter=()->{
            String query=search.getText().toString();
            int selected=dlc.getSelectedItemPosition();
            String key=selected>0?VaultAchievementList.GROUPS.get(selected-1):null;
            java.util.Set<String> visible=new java.util.HashSet<>();
            for(java.util.Map.Entry<VaultAchievementList.Row,View> e:items.entrySet()){
                boolean show=VaultAchievementList.matches(e.getKey(),query,status.getSelectedItemPosition(),key);
                e.getValue().setVisibility(show?View.VISIBLE:View.GONE);
                if(show)visible.add(e.getKey().group);
            }
            for(java.util.Map.Entry<String,TextView> e:headings.entrySet())e.getValue().setVisibility(visible.contains(e.getKey())?View.VISIBLE:View.GONE);
            empty.setVisibility(visible.isEmpty()?View.VISIBLE:View.GONE);
        };
        search.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){filter.run();}
            public void afterTextChanged(android.text.Editable e){}
        });
        android.widget.AdapterView.OnItemSelectedListener listener=new android.widget.AdapterView.OnItemSelectedListener(){
            public void onItemSelected(android.widget.AdapterView<?> p,View v,int position,long id){filter.run();}
            public void onNothingSelected(android.widget.AdapterView<?> p){filter.run();}
        };
        status.setOnItemSelectedListener(listener);dlc.setOnItemSelectedListener(listener);
        new AlertDialog.Builder(a).setTitle(tr(pt,"Conquistas","Achievements")).setView(scroll)
            .setPositiveButton(tr(pt,"Fechar","Close"),null).show();
    }
}
