package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
class class_4718 implements Callable {
    class_4718(MinecraftClient var1) {
        this.field_10320 = var1;
    }

    public String call() {
        return "Client (map_client.txt)";
    }
}

