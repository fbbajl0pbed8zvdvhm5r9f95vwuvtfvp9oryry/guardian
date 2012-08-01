package net.minecraft.util.crash.provider.server;

import java.util.concurrent.Callable;
import net.minecraft.server.MinecraftServer;

public class PlayerCountProvider implements Callable {
    public PlayerCountProvider(MinecraftServer var1) {
        this.server = var1;
    }

    public String call() {
        return MinecraftServer.method_2997(this.server).getCurrentPlayerCount()
            + " / "
            + MinecraftServer.method_2997(this.server).getMaxPlayerCount()
            + "; "
            + MinecraftServer.method_2997(this.server).players;
    }
}

