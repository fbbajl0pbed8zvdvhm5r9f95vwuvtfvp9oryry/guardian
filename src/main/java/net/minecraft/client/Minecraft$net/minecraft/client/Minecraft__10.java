package net.minecraft.client.Minecraft$net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
class Minecraft__10 implements Callable<String> {
    Minecraft__10(Minecraft var1) {
        this.f_2048459 = var1;
    }

    public String call() {
        return this.f_2048459.screen.getClass().getCanonicalName();
    }
}

