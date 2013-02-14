package net.minecraft.client.Minecraft$net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import org.lwjgl.Sys;

@Environment(EnvType.CLIENT)
class Minecraft__14 implements Callable<String> {
    Minecraft__14(Minecraft var1) {
        this.f_5345822 = var1;
    }

    public String call() {
        return Sys.getVersion();
    }
}

