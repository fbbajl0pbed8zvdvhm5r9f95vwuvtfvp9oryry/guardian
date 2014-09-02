package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
class class_4721 implements Callable {
    class_4721(MinecraftClient var1) {
        this.field_918 = var1;
    }

    public String call() {
        return this.field_918.profiler.enabled ? this.field_918.profiler.getCurrentLocation() : "N/A (disabled)";
    }
}

