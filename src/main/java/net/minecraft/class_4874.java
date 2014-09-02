package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReport;

class class_4874 implements Callable {
    class_4874(CrashReport var1) {
        this.field_2573 = var1;
    }

    public String call() {
        return System.getProperty("java.version") + ", " + System.getProperty("java.vendor");
    }
}

