package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReport;

class JavaVMVersionProvider implements Callable {
    JavaVMVersionProvider(CrashReport var1) {
        this.crashReport = var1;
    }

    public String call() {
        return System.getProperty("java.vm.name") + " (" + System.getProperty("java.vm.info") + "), " + System.getProperty("java.vm.vendor");
    }
}

