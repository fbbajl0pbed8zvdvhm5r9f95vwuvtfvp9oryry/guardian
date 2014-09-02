package net.minecraft;

import com.mojang.blaze3d.platform.GLX;
import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
class class_4731 implements Callable {
    class_4731(MinecraftClient var1) {
        this.field_10317 = var1;
    }

    public String call() {
        return GLX.getContextDescription();
    }
}

