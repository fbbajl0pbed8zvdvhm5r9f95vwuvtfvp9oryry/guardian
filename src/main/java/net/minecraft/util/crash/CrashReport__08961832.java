package net.minecraft.util.crash;

import java.util.concurrent.Callable;

class CrashReport__08961832 implements Callable<String> {
    CrashReport__08961832(CrashReport var1) {
        this.f_50344201 = var1;
    }

    public String call() {
        return System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version");
    }
}

