package net.minecraft.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.OperatingSystem;

@Environment(EnvType.CLIENT)
public class Util {
    public static OperatingSystem method_6318() {
        String var0 = System.getProperty("os.name").toLowerCase();
        if (var0.contains("win")) {
            return OperatingSystem.WINDOWS;
        } else if (var0.contains("mac")) {
            return OperatingSystem.MACOS;
        } else if (var0.contains("solaris")) {
            return OperatingSystem.SOLARIS;
        } else if (var0.contains("sunos")) {
            return OperatingSystem.SOLARIS;
        } else if (var0.contains("linux")) {
            return OperatingSystem.LINUX;
        } else {
            return var0.contains("unix") ? OperatingSystem.LINUX : OperatingSystem.UNKNOWN;
        }
    }
}

