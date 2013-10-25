package net.minecraft.util.crash.provider.server;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;

@Environment(EnvType.SERVER)
class DedicatedServerTypeProvider implements Callable {
    DedicatedServerTypeProvider(MinecraftDedicatedServer var1) {
        this.server = var1;
    }

    public String call() {
        return "Dedicated Server (map_server.txt)";
    }
}

