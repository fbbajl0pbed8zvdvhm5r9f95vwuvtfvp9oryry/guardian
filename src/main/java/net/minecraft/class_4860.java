package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReport;

class class_4860 implements Callable {
    class_4860(CrashReport var1) {
        this.field_2440 = var1;
    }

    public String call() {
        return System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version");
    }
}

