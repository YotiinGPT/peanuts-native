package dev.nxnative.android;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class VaultStartupArgsCheck {
    private static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    public static void main(String[] args) {
        List<String> env = new ArrayList<>(Arrays.asList("DM_LANG=en-US"));
        VaultStartupArgs.addSkip(env);
        check(env.equals(Arrays.asList("DM_LANG=en-US","DM_GAME_ARGS_ADD=-NoStartupMovies")));
        VaultStartupArgs.addSkip(env);
        check(env.size()==2);
        env = new ArrayList<>(Arrays.asList("DM_GAME_ARGS_ADD=-first","DM_GAME_ARGS_ADD=  -second -another  "));
        VaultStartupArgs.addSkip(env);
        check(env.get(2).equals("DM_GAME_ARGS_ADD=-second -another -NoStartupMovies"));
        env = new ArrayList<>(Arrays.asList("DM_GAME_ARGS_ADD=-nostartupmovies"));
        VaultStartupArgs.addSkip(env);
        check(env.size()==1);
        env = new ArrayList<>(Arrays.asList("DM_GAME_ARGS_ADD=-first","DM_GAME_ARGS_ADD="));
        VaultStartupArgs.addSkip(env);
        check(env.get(2).equals("DM_GAME_ARGS_ADD=-NoStartupMovies"));
        System.out.println("Vault startup argument tests passed");
    }
}
