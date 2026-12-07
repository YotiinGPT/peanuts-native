package dev.peanuts.mods;
import java.io.*;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.util.*;
public final class VaultBuiltinPackCheck {
    private static void check(boolean ok) { if(!ok) throw new AssertionError(); }
    public static void main(String[] args) throws Exception {
        File source=new File(args[0]), temp=Files.createTempDirectory("vault-builtin").toFile();
        try {
            File root=VaultBuiltinPack.prepare(new FileInputStream(source),temp);
            check(VaultBuiltinPack.ready(root));
            check(new File(root,VaultBuiltinPack.DLC).list().length==182);
            String menu=Files.readString(new File(root,VaultBuiltinPack.DLC+"WillowMenu.int").toPath(),StandardCharsets.UTF_16);
            String game=Files.readString(new File(root,VaultBuiltinPack.DLC+"WillowGame.int").toPath(),StandardCharsets.UTF_16);
            check(menu.contains("NewBoostedNameFormat=<font color=\"")&&menu.contains("%class%"));
            check(game.contains("AnemoneStart=<font color=\"")&&!game.contains("<font color=#"));
            check(new File(root,"credits/Leia-me.txt").isFile());
            List<String> env=new ArrayList<>(Arrays.asList("DM_ROMFS_OVERLAY=/old","DM_AOC_OVERLAY_2=/dlc"));
            VaultBuiltinPack.prepend(env,"DM_ROMFS_OVERLAY",new File(root,"base"));
            VaultBuiltinPack.prepend(env,"DM_AOC_OVERLAY_2",new File(root,"dlc2"));
            check(env.get(2).endsWith("/base:/old")&&env.get(3).endsWith("/dlc2:/dlc"));
            check(root.equals(VaultBuiltinPack.prepare(new FileInputStream(source),temp)));
            try { VaultBuiltinPack.prepare(new ByteArrayInputStream(new byte[]{1}),new File(temp,"bad")); throw new AssertionError(); }
            catch(IOException expected) {}
            System.out.println("Actual embedded Rev4 and overlay ordering validated");
        } finally { VaultBuiltinPack.delete(temp); }
    }
}
