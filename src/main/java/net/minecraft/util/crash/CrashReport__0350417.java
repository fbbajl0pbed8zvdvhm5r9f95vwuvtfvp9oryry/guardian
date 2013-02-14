package net.minecraft.util.crash;

import java.util.concurrent.Callable;

class CrashReport__0350417 implements Callable<String> {
    CrashReport__0350417(CrashReport var1) {
        this.f_3580199 = var1;
    }

    public String call() {
        return System.getProperty("java.vm.name") + " (" + System.getProperty("java.vm.info") + "), " + System.getProperty("java.vm.vendor");
    }
}

