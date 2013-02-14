package net.minecraft.util.crash;

import java.util.concurrent.Callable;
import net.minecraft.world.biome.IntCache;

class CrashReport__45748853 implements Callable<String> {
    CrashReport__45748853(CrashReport var1) {
        this.f_02806279 = var1;
    }

    public String call() {
        return IntCache.getDebugInfo();
    }
}

