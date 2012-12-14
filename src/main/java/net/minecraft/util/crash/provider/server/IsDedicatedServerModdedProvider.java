package net.minecraft.util.crash.provider.server;

import java.util.concurrent.Callable;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;

class IsDedicatedServerModdedProvider implements Callable {
    IsDedicatedServerModdedProvider(MinecraftDedicatedServer var1) {
        this.server = var1;
    }

    public String call() {
        String var1 = this.server.getServerModName();
        return !var1.equals("vanilla") ? "Definitely; Server brand changed to '" + var1 + "'" : "Unknown (can't tell)";
    }
}

