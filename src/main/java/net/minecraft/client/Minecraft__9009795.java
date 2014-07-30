package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Minecraft__9009795 implements Runnable {
    Minecraft__9009795(Minecraft var1) {
        this.f_4966088 = var1;
    }

    @Override
    public void run() {
        this.f_4966088.reloadResources();
    }
}

