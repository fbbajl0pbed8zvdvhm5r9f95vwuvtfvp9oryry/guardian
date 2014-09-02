package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
class class_4719 implements Callable {
    class_4719(MinecraftClient var1) {
        this.field_5044 = var1;
    }

    public String call() {
        return this.field_5044.options.resourcePacks.toString();
    }
}

