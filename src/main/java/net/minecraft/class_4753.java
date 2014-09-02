package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public final class class_4753 extends Thread {
    public class_4753(String var1) {
        super(var1);
    }

    @Override
    public void run() {
        MinecraftClient.stopServer();
    }
}

