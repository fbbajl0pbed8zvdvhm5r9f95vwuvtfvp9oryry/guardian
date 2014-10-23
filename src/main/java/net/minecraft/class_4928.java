package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.server.MinecraftServer;

public class class_4928 implements Callable {
    public class_4928(MinecraftServer var1) {
        this.field_2704 = var1;
    }

    public String call() {
        return MinecraftServer.method_2997(this.field_2704).getCurrentPlayerCount()
            + " / "
            + MinecraftServer.method_2997(this.field_2704).getMaxPlayerCount()
            + "; "
            + MinecraftServer.method_2997(this.field_2704).getPlayers();
    }
}

