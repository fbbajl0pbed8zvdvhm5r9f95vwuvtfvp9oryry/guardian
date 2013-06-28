package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class MinecraftShutdownHook extends Thread {
    @Override
    public void run() {
        MinecraftClient.stopServer();
    }
}

