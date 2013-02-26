package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class Minecraft__57888779 extends Thread {
    @Override
    public void run() {
        Minecraft.stopServer();
    }
}

