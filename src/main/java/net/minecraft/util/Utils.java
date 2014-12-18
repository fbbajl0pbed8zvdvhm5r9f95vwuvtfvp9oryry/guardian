package net.minecraft.util;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.Logger;

public class Utils {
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

    public static Object run(FutureTask var0, Logger var1) {
        try {
            var0.run();
            return var0.get();
        } catch (ExecutionException var3) {
            var1.fatal("Error executing task", var3);
        } catch (InterruptedException var4) {
            var1.fatal("Error executing task", var4);
        }

        return null;
    }
}

