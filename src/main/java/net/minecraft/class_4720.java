package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
class class_4720 implements Callable {
    class_4720(MinecraftClient var1) {
        this.field_5045 = var1;
    }

    public String call() {
        return MinecraftClient.method_5579(this.field_5045).getLanguage().toString();
    }
}

