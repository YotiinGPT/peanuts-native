package dev.peanuts.achievements;

import java.util.*;

/** Immutable, read-only view of the persisted account-local journal. */
public final class VaultAchievementList {
    public static final List<String> GROUPS=Collections.unmodifiableList(Arrays.asList("base","scarlett","torgue","hammerlock","tina","lilith"));
    public static final class Row {
        public final String id,group,title,goal;
        public final boolean unlocked,hidden;
        public final long time;
        Row(VaultCatalog.Entry e,Long when,boolean pt,boolean reveal) {
            id=e.id;group=e.group;unlocked=when!=null;time=unlocked?when:0;
            hidden=e.spoiler&&!unlocked&&!reveal;
            title=hidden?(pt?"Conquista secreta":"Hidden achievement"):(pt?e.pt:e.en);
            goal=hidden?(pt?"Desbloqueie para revelar":"Unlock to reveal"):(pt?e.goalPt:e.goalEn);
        }
    }
    public static final class Group {
        public final String key;
        public final List<Row> rows;
        public final int earned;
        Group(String key,List<Row> rows,int earned) {
            this.key=key;this.rows=Collections.unmodifiableList(new ArrayList<>(rows));this.earned=earned;
        }
    }
    public final int earned,total;
    public final boolean reward;
    public final List<Group> groups;
    private VaultAchievementList(int earned,List<Group> groups) {
        this.earned=earned;total=VaultCatalog.ALL.size();reward=earned==total;
        this.groups=Collections.unmodifiableList(new ArrayList<>(groups));
    }
    static VaultAchievementList from(Map<String,Long> snapshot,boolean pt,boolean reveal) {
        List<Group> groups=new ArrayList<>();int total=0;
        for(String key:GROUPS){
            List<Row> rows=new ArrayList<>();int n=0;
            for(VaultCatalog.Entry e:VaultCatalog.ALL)if(key.equals(e.group)){
                Long time=snapshot.get(e.id);
                if(time!=null&&time<=0)throw new IllegalArgumentException("invalid timestamp");
                Row row=new Row(e,time,pt,reveal);rows.add(row);if(row.unlocked)n++;
            }
            groups.add(new Group(key,rows,n));total+=n;
        }
        if(total!=snapshot.size())throw new IllegalArgumentException("unknown achievement");
        return new VaultAchievementList(total,groups);
    }
    /** Search displayed text only: hidden achievements cannot be inferred from queries. */
    static boolean matches(Row row,String query,int status,String group) {
        if(status==1&&!row.unlocked||status==2&&row.unlocked)return false;
        if(group!=null&&!group.equals(row.group))return false;
        String q=normalize(query==null?"":query.trim());
        return q.isEmpty()||normalize(row.title+" "+row.goal).contains(q);
    }
    private static String normalize(String s) {
        return java.text.Normalizer.normalize(s,java.text.Normalizer.Form.NFD)
            .replaceAll("\\p{M}+","").toLowerCase(Locale.ROOT);
    }
    public static VaultAchievementList load(java.nio.file.Path path,boolean pt,boolean reveal) throws java.io.IOException {
        return from(new VaultProgress(path).snapshot(),pt,reveal);
    }
}
