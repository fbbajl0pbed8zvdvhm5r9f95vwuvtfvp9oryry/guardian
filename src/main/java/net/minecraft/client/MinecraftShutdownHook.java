package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class MinecraftShutdownHook extends Thread {
    public MinecraftShutdownHook(String var1) {
        super(var1);
    }

    @Override
    public void run() {
        MinecraftClient.stopServer();
    }
}

