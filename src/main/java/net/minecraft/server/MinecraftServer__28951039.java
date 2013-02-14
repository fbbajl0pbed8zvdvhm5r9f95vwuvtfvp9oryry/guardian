package net.minecraft.server;

import java.util.concurrent.Callable;

public class MinecraftServer__28951039 implements Callable<String> {
    public MinecraftServer__28951039(MinecraftServer var1) {
        this.f_36866152 = var1;
    }

    public String call() {
        return this.f_36866152.profiler.profiling ? this.f_36866152.profiler.getCurrentLocation() : "N/A (disabled)";
    }
}

