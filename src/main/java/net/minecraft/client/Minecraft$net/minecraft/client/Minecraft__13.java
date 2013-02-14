package net.minecraft.client.Minecraft$net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
final class Minecraft__13 extends Thread {
    @Override
    public void run() {
        Minecraft.stopServer();
    }
}

