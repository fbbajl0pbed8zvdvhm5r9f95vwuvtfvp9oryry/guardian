package net.minecraft.util.crash.provider.server;

import java.util.concurrent.Callable;
import net.minecraft.server.MinecraftServer;

public class ServerVec3dPoolSizeProvider implements Callable {
    public ServerVec3dPoolSizeProvider(MinecraftServer var1) {
        this.server = var1;
    }

    public String call() {
        return this.server.profiler.enabled ? this.server.profiler.getCurrentLocation() : "N/A (disabled)";
    }
}

