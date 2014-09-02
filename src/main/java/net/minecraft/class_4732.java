package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
class class_4732 implements Callable {
    class_4732(MinecraftClient var1) {
        this.field_10318 = var1;
    }

    public String call() {
        return this.field_10318.options.vbo ? "Yes" : "No";
    }
}

