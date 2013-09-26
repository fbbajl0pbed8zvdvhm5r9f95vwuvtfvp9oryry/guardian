package net.minecraft.server;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.DedicatedServer;

@Environment(EnvType.SERVER)
public final class MinecraftServer__2875522 extends Thread {
    public MinecraftServer__2875522(String var1, DedicatedServer var2) {
        super(var1);
        this.f_5439840 = var2;
    }

    @Override
    public void run() {
        this.f_5439840.shutdown();
    }
}

