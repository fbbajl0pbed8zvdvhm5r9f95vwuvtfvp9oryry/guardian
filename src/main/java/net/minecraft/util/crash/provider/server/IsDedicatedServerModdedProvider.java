package net.minecraft.util.crash.provider.server;

import java.util.concurrent.Callable;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;

class IsDedicatedServerModdedProvider implements Callable {
    IsDedicatedServerModdedProvider(MinecraftDedicatedServer var1) {
        this.server = var1;
    }

    public String call() {
        return "Dedicated Server";
    }
}

