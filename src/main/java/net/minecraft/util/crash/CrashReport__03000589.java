package net.minecraft.util.crash;

import java.util.concurrent.Callable;

class CrashReport__03000589 implements Callable<String> {
    CrashReport__03000589(CrashReport var1) {
        this.f_36940969 = var1;
    }

    public String call() {
        return System.getProperty("java.vm.name") + " (" + System.getProperty("java.vm.info") + "), " + System.getProperty("java.vm.vendor");
    }
}

