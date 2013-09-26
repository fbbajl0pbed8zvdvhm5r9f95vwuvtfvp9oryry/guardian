package net.minecraft.client.main;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public final class Main__7711981 extends Thread {
    public Main__7711981(String var1) {
        super(var1);
    }

    @Override
    public void run() {
        Minecraft.stopServer();
    }
}

