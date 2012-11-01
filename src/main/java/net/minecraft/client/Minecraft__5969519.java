package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Minecraft__5969519 implements Callable {
    public Minecraft__5969519(Minecraft var1) {
        this.f_9093702 = var1;
    }

    public String call() {
        return "Client (map_client.txt)";
    }
}

