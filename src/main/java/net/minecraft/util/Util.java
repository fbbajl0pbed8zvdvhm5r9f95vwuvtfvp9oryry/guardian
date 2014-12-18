package net.minecraft.util;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.OperatingSystem;
import org.apache.logging.log4j.Logger;

public class Util {
    @Environment(EnvType.CLIENT)
    public static OperatingSystem method_6318() {
        String var0 = System.getProperty("os.name").toLowerCase();
        if (var0.contains("win")) {
            return OperatingSystem.WINDOWS;
        } else if (var0.contains("mac")) {
            return OperatingSystem.OSX;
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

    public static Object executeTask(FutureTask var0, Logger var1) {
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

