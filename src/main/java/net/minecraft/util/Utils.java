package net.minecraft.util;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.Logger;

public class Utils {
    @Environment(EnvType.CLIENT)
    public static Utils.OS getOS() {
        String string = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        if (string.contains("win")) {
            return Utils.OS.WINDOWS;
        } else if (string.contains("mac")) {
            return Utils.OS.MACOS;
        } else if (string.contains("solaris")) {
            return Utils.OS.SOLARIS;
        } else if (string.contains("sunos")) {
            return Utils.OS.SOLARIS;
        } else if (string.contains("linux")) {
            return Utils.OS.LINUX;
        } else {
            return string.contains("unix") ? Utils.OS.LINUX : Utils.OS.UNKNOWN;
        }
    }

    @Nullable
    public static <V> V run(FutureTask<V> futureTask, Logger logger) {
        try {
            futureTask.run();
            return futureTask.get();
        } catch (ExecutionException executionException) {
            logger.fatal("Error executing task", executionException);
        } catch (InterruptedException interruptedException) {
            logger.fatal("Error executing task", interruptedException);
        }

        return null;
    }

    public static <T> T getLast(List<T> list) {
        return list.get(list.size() - 1);
    }

    @Environment(EnvType.CLIENT)
    public enum OS {
        LINUX,
        SOLARIS,
        WINDOWS,
        MACOS,
        UNKNOWN;
    }
}

