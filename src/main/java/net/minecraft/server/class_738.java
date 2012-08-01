package net.minecraft.server;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;

@Environment(EnvType.SERVER)
public final class class_738 extends Thread {
    public class_738(MinecraftDedicatedServer var1) {
        this.field_2702 = var1;
    }

    @Override
    public void run() {
        this.field_2702.stopServer();
    }
}

