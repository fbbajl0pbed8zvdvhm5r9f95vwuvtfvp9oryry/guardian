package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReport;

class OperatingSystemProvider implements Callable {
    OperatingSystemProvider(CrashReport var1) {
        this.crashReport = var1;
    }

    public String call() {
        return System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version");
    }
}

