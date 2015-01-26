package net.minecraft.util;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.Logger;
import oshi.SystemInfo;
import oshi.hardware.Processor;

public class Utils {
    private static String CPU_INFO;

    public static String getCpuInfo() {
        return CPU_INFO == null ? "<unknown>" : CPU_INFO;
    }

    @Environment(EnvType.CLIENT)
    public static Utils.OS getOS() {
        String string = System.getProperty("os.name").toLowerCase();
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

    static {
        try {
            Processor[] processors = new SystemInfo().getHardware().getProcessors();
            CPU_INFO = String.format("%dx %s", processors.length, processors[0]).replaceAll("\\s+", " ");
        } catch (Exception var1) {
        }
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

