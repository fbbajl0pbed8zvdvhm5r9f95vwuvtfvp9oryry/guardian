package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReport;

class class_4878 implements Callable {
    class_4878(CrashReport var1) {
        this.field_2646 = var1;
    }

    public String call() {
        return System.getProperty("java.vm.name") + " (" + System.getProperty("java.vm.info") + "), " + System.getProperty("java.vm.vendor");
    }
}

