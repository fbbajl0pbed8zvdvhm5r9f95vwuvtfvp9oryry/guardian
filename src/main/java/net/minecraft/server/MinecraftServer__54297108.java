package net.minecraft.server;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.DedicatedServer;

@Environment(EnvType.SERVER)
public final class MinecraftServer__54297108 extends Thread {
    public MinecraftServer__54297108(String var1, DedicatedServer var2) {
        super(var1);
        this.f_44496937 = var2;
    }

    @Override
    public void run() {
        this.f_44496937.shutdown();
    }
}

