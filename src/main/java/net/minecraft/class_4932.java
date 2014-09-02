package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;

@Environment(EnvType.SERVER)
class class_4932 implements Callable {
    class_4932(MinecraftDedicatedServer var1) {
        this.field_5299 = var1;
    }

    public String call() {
        return "Dedicated Server (map_server.txt)";
    }
}

