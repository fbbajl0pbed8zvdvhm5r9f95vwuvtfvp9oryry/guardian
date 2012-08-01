package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReport;

class JavaVersionProvider implements Callable {
    JavaVersionProvider(CrashReport var1) {
        this.crashReport = var1;
    }

    public String call() {
        return System.getProperty("java.version") + ", " + System.getProperty("java.vendor");
    }
}

