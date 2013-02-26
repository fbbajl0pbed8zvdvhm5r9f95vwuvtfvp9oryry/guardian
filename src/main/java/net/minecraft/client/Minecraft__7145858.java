package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Minecraft__7145858 implements Callable {
    public Minecraft__7145858(Minecraft var1) {
        this.f_0902528 = var1;
    }

    public String call() {
        return this.f_0902528.profiler.profiling ? this.f_0902528.profiler.getCurrentLocation() : "N/A (disabled)";
    }
}

