package net.minecraft.util.crash.provider.server;

import java.util.concurrent.Callable;
import net.minecraft.server.MinecraftServer;

public class IsDedicatedServerModdedProvider implements Callable {
    public IsDedicatedServerModdedProvider(MinecraftServer var1) {
        this.field_2741 = var1;
    }

    public String call() {
        String var1 = this.field_2741.getServerModName();
        return !var1.equals("vanilla") ? "Definitely; '" + var1 + "'" : "Unknown (can't tell)";
    }
}

