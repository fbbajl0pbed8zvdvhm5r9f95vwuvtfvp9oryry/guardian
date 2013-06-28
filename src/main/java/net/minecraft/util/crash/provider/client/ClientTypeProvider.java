package net.minecraft.util.crash.provider.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
class ClientTypeProvider implements Callable {
    ClientTypeProvider(MinecraftClient var1) {
        this.client = var1;
    }

    public String call() {
        return "Client (map_client.txt)";
    }
}

