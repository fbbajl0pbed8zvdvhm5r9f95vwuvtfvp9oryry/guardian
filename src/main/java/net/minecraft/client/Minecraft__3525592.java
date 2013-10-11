package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Minecraft__3525592 implements Callable {
    Minecraft__3525592(Minecraft var1) {
        this.f_8194127 = var1;
    }

    public String call() {
        return this.f_8194127.options.anisotropicFiltering == 1 ? "Off (1)" : "On (" + this.f_8194127.options.anisotropicFiltering + ")";
    }
}

