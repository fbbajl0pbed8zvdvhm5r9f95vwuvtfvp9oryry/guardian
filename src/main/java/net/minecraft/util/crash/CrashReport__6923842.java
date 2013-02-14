package net.minecraft.util.crash;

import java.util.concurrent.Callable;
import net.minecraft.world.biome.IntCache;

class CrashReport__6923842 implements Callable<String> {
    CrashReport__6923842(CrashReport var1) {
        this.f_2327396 = var1;
    }

    public String call() {
        return IntCache.getDebugInfo();
    }
}

