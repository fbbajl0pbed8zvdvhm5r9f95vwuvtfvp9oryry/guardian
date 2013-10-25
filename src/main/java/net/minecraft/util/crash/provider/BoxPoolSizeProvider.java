package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.math.Box;

class BoxPoolSizeProvider implements Callable {
    BoxPoolSizeProvider(CrashReport var1) {
        this.crashReport = var1;
    }

    public String call() {
        int var1 = Box.method_22400().method_22405();
        int var2 = 56 * var1;
        int var3 = var2 / 1024 / 1024;
        int var4 = Box.method_22400().method_22406();
        int var5 = 56 * var4;
        int var6 = var5 / 1024 / 1024;
        return var1 + " (" + var2 + " bytes; " + var3 + " MB) allocated, " + var4 + " (" + var5 + " bytes; " + var6 + " MB) used";
    }
}

