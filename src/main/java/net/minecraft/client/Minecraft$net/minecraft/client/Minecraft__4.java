package net.minecraft.client.Minecraft$net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
class Minecraft__4 implements Callable<String> {
    Minecraft__4(Minecraft var1) {
        this.f_6229147 = var1;
    }

    public String call() {
        return this.f_6229147.options.skin;
    }
}

