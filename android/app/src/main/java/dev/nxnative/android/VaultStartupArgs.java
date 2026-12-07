package dev.nxnative.android;

import java.util.List;

/** The native host splits DM_GAME_ARGS_ADD into words and forwards them through
 * nn::os::SetHostArgc/Argv. This requests an engine option, not a video replacement. */
final class VaultStartupArgs {
    private VaultStartupArgs() {}
    private static final String KEY = "DM_GAME_ARGS_ADD=";
    private static final String FLAG = "-NoStartupMovies";

    static void addSkip(List<String> env) {
        String args = "";
        for (String line : env)
            if (line.startsWith(KEY)) args = line.substring(KEY.length()).trim();
        for (String token : args.split("[ \\t]+"))
            if (FLAG.equalsIgnoreCase(token)) return;
        // Use the final effective line, retaining user/scene arguments. Host uses last value.
        env.add(KEY + (args.isEmpty() ? FLAG : args + " " + FLAG));
    }
}
