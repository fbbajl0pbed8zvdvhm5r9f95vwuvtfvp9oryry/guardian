package net.minecraft.util.crash;

import java.util.concurrent.Callable;
import net.minecraft.world.biome.IntCache;

class CrashReport__6978368 implements Callable {
    CrashReport__6978368(CrashReport var1) {
        this.f_0241005 = var1;
    }

    public String call() {
        return IntCache.getDebugInfo();
    }
}

