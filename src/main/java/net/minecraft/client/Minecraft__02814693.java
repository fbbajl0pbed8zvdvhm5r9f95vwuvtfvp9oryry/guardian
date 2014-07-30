package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Minecraft__02814693 implements Runnable {
    Minecraft__02814693(Minecraft var1) {
        this.f_85708518 = var1;
    }

    @Override
    public void run() {
        this.f_85708518.reloadResources();
    }
}

