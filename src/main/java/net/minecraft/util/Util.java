package net.minecraft.util;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.Logger;

public class Util {
    @Environment(EnvType.CLIENT)
    public static Util.OperatingSystem getOperatingSystem() {
        String string = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        if (string.contains("win")) {
            return Util.OperatingSystem.WINDOWS;
        } else if (string.contains("mac")) {
            return Util.OperatingSystem.MACOS;
        } else if (string.contains("solaris")) {
            return Util.OperatingSystem.SOLARIS;
        } else if (string.contains("sunos")) {
            return Util.OperatingSystem.SOLARIS;
        } else if (string.contains("linux")) {
            return Util.OperatingSystem.LINUX;
        } else {
            return string.contains("unix") ? Util.OperatingSystem.LINUX : Util.OperatingSystem.OTHER;
        }
    }

    @Nullable
    public static <V> V executeTask(FutureTask<V> task, Logger logger) {
        try {
            task.run();
            return task.get();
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
    public enum OperatingSystem {
        LINUX,
        SOLARIS,
        WINDOWS,
        MACOS,
        OTHER;
    }
}

