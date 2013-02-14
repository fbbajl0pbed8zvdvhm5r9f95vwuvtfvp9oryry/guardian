package net.minecraft.client.Minecraft$net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
class Minecraft__5 implements Callable<String> {
    Minecraft__5(Minecraft var1) {
        this.f_0902528 = var1;
    }

    public String call() {
        return this.f_0902528.profiler.profiling ? this.f_0902528.profiler.getCurrentLocation() : "N/A (disabled)";
    }
}

