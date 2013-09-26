package net.minecraft.util;

import java.util.UUID;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class Utils {
    private static final Pattern UUID_PATTERN = Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-[1-5][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}");

    @Environment(EnvType.CLIENT)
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

    public static boolean isValidUuid(String var0) {
        return UUID_PATTERN.matcher(var0).matches();
    }

    public static UUID getUuidFromString(String var0) {
        if (var0 == null) {
            return null;
        }

        if (isValidUuid(var0)) {
            return UUID.fromString(var0);
        }

        if (var0.length() == 32) {
            String var1 = var0.substring(0, 8)
                + "-"
                + var0.substring(8, 12)
                + "-"
                + var0.substring(12, 16)
                + "-"
                + var0.substring(16, 20)
                + "-"
                + var0.substring(20, 32);
            if (isValidUuid(var1)) {
                return UUID.fromString(var1);
            }
        }

        return null;
    }
}

