package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Minecraft__17795611 implements Callable {
    Minecraft__17795611(Minecraft var1) {
        this.f_33449315 = var1;
    }

    public String call() {
        return this.f_33449315.options.anisotropicFiltering == 1 ? "Off (1)" : "On (" + this.f_33449315.options.anisotropicFiltering + ")";
    }
}

