package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
class class_4728 implements Callable {
    class_4728(MinecraftClient var1) {
        this.field_7631 = var1;
    }

    public String call() {
        return MinecraftClient.method_5577(this.field_7631);
    }
}

