package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Minecraft__6380374 implements Callable {
    Minecraft__6380374(Minecraft var1) {
        this.f_0199112 = var1;
    }

    public String call() {
        return this.f_0199112.options.useVbo ? "Yes" : "No";
    }
}

