package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Minecraft__33963373 implements Callable {
    public Minecraft__33963373(Minecraft var1) {
        this.f_51419710 = var1;
    }

    public String call() {
        return this.f_51419710.profiler.profiling ? this.f_51419710.profiler.getCurrentLocation() : "N/A (disabled)";
    }
}

