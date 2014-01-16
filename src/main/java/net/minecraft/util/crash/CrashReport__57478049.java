package net.minecraft.util.crash;

import java.util.concurrent.Callable;
import net.minecraft.world.biome.IntCache;

class CrashReport__57478049 implements Callable {
    CrashReport__57478049(CrashReport var1) {
        this.f_45824405 = var1;
    }

    public String call() {
        return IntCache.getDebugInfo();
    }
}

