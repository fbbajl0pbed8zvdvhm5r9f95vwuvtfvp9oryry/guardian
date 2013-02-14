package net.minecraft.server;

import java.util.concurrent.Callable;

public class MinecraftServer__0780899 implements Callable<String> {
    public MinecraftServer__0780899(MinecraftServer var1) {
        this.f_7377800 = var1;
    }

    public String call() {
        return this.f_7377800.profiler.profiling ? this.f_7377800.profiler.getCurrentLocation() : "N/A (disabled)";
    }
}

