package net.minecraft.client.Minecraft$net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
class Minecraft__3 implements Callable<String> {
    Minecraft__3(Minecraft var1) {
        this.f_9093702 = var1;
    }

    public String call() {
        return "Client (map_client.txt)";
    }
}

