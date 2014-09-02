package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.util.collection.IntArrayCache;
import net.minecraft.util.crash.CrashReport;

class class_4897 implements Callable {
    class_4897(CrashReport var1) {
        this.field_5298 = var1;
    }

    public String call() {
        return IntArrayCache.asString();
    }
}

