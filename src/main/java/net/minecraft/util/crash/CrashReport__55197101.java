package net.minecraft.util.crash;

import java.util.concurrent.Callable;

class CrashReport__55197101 implements Callable {
    CrashReport__55197101(CrashReport var1) {
        this.f_95906475 = var1;
    }

    public String call() {
        return System.getProperty("java.version") + ", " + System.getProperty("java.vendor");
    }
}

