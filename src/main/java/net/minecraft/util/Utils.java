package net.minecraft.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Utils {
    public static Utils__OS getOS() {
        String var0 = System.getProperty("os.name").toLowerCase();
        if (var0.contains("win")) {
            return Utils__OS.WINDOWS;
        } else if (var0.contains("mac")) {
            return Utils__OS.MACOS;
        } else if (var0.contains("solaris")) {
            return Utils__OS.SOLARIS;
        } else if (var0.contains("sunos")) {
            return Utils__OS.SOLARIS;
        } else if (var0.contains("linux")) {
            return Utils__OS.LINUX;
        } else {
            return var0.contains("unix") ? Utils__OS.LINUX : Utils__OS.UNKNOWN;
        }
    }
}

