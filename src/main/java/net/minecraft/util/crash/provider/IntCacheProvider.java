package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.util.collection.IntArrayCache;
import net.minecraft.util.crash.CrashReport;

class IntCacheProvider implements Callable {
    IntCacheProvider(CrashReport var1) {
        this.crashReport = var1;
    }

    public String call() {
        return IntArrayCache.asString();
    }
}

