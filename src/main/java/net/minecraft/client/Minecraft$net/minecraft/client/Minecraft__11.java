package net.minecraft.client.Minecraft$net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
class Minecraft__11 implements Callable<String> {
    Minecraft__11(Minecraft var1) {
        this.f_5393104 = var1;
    }

    public String call() {
        return this.f_5393104.screen.getClass().getCanonicalName();
    }
}

