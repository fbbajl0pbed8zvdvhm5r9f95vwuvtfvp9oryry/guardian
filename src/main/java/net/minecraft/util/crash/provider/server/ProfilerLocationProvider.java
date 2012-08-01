package net.minecraft.util.crash.provider.server;

import java.util.concurrent.Callable;
import net.minecraft.server.MinecraftServer;

public class ProfilerLocationProvider implements Callable {
    public ProfilerLocationProvider(MinecraftServer var1) {
        this.server = var1;
    }

    public String call() {
        String var1 = this.server.getServerModName();
        return !var1.equals("vanilla") ? "Definitely; '" + var1 + "'" : "Unknown (can't tell)";
    }
}

