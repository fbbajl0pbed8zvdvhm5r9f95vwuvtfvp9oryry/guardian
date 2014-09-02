package net.minecraft;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class class_4730 implements Callable {
    class_4730(MinecraftClient var1) {
        this.field_10316 = var1;
    }

    public String call() {
        return GL11.glGetString(7937) + " GL version " + GL11.glGetString(7938) + ", " + GL11.glGetString(7936);
    }
}

