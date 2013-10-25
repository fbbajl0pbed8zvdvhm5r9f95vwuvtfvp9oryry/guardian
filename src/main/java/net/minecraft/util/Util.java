package net.minecraft.util;

import java.util.UUID;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.OperatingSystem;

public class Util {
    private static final Pattern field_22933 = Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-[1-5][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}");

    @Environment(EnvType.CLIENT)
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

    public static boolean method_22397(String var0) {
        return field_22933.matcher(var0).matches();
    }

    public static UUID method_22398(String var0) {
        if (var0 == null) {
            return null;
        }

        if (method_22397(var0)) {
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
            if (method_22397(var1)) {
                return UUID.fromString(var1);
            }
        }

        return null;
    }
}

