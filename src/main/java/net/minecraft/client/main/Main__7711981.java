package net.minecraft.client.main;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public final class Main__7711981 extends Thread {
    @Override
    public void run() {
        Minecraft.stopServer();
    }
}

