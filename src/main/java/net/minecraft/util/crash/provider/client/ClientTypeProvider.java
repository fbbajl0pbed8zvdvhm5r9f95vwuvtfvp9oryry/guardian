package net.minecraft.util.crash.provider.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public class ClientTypeProvider implements Callable {
    public ClientTypeProvider(Minecraft var1) {
        this.field_921 = var1;
    }

    public String call() {
        return "Client (map_client.txt)";
    }
}

