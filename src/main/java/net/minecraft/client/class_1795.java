package net.minecraft.client;

import com.mojang.blaze3d.platform.GLX;
import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_1795 implements Callable {
    class_1795(MinecraftClient var1) {
        this.field_7635 = var1;
    }

    public String call() {
        return GLX.getContextDescription();
    }
}

