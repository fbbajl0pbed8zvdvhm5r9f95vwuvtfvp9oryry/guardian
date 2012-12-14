package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Minecraft__89336762 implements Callable {
    public Minecraft__89336762(Minecraft var1) {
        this.f_04317238 = var1;
    }

    public String call() {
        return "Client (map_client.txt)";
    }
}

