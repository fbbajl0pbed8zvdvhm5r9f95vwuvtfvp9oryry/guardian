package net.minecraft.client.Minecraft$net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
class Minecraft__9 implements Callable<String> {
    Minecraft__9(Minecraft var1) {
        this.f_9081964 = var1;
    }

    public String call() {
        return this.f_9081964.screen.getClass().getCanonicalName();
    }
}

