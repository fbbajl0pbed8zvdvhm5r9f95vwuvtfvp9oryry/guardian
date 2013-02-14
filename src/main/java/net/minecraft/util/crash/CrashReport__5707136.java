package net.minecraft.util.crash;

import java.util.concurrent.Callable;

class CrashReport__5707136 implements Callable<String> {
    CrashReport__5707136(CrashReport var1) {
        this.f_1125943 = var1;
    }

    public String call() {
        return System.getProperty("java.version") + ", " + System.getProperty("java.vendor");
    }
}

