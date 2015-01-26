package net.minecraft.util;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.Logger;
import oshi.SystemInfo;
import oshi.hardware.Processor;

public class Util {
    private static String field_22359;

    public static String method_21793() {
        return field_22359 == null ? "<unknown>" : field_22359;
    }

    @Environment(EnvType.CLIENT)
    public static Util.OperatingSystem getOperatingSystem() {
        String string = System.getProperty("os.name").toLowerCase();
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

    static {
        try {
            Processor[] processors = new SystemInfo().getHardware().getProcessors();
            field_22359 = String.format("%dx %s", processors.length, processors[0]).replaceAll("\\s+", " ");
        } catch (Exception var1) {
        }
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

