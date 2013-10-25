package net.minecraft.server;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;

@Environment(EnvType.SERVER)
public final class class_738 extends Thread {
    public class_738(String var1, MinecraftDedicatedServer var2) {
        super(var1);
        this.field_2702 = var2;
    }

    @Override
    public void run() {
        this.field_2702.stopServer();
    }
}

