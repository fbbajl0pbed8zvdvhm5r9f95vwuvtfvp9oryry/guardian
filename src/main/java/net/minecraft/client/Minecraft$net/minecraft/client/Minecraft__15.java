package net.minecraft.client.Minecraft$net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class Minecraft__15 implements Callable<String> {
    Minecraft__15(Minecraft var1) {
        this.f_0886493 = var1;
    }

    public String call() {
        return GL11.glGetString(7937) + " GL version " + GL11.glGetString(7938) + ", " + GL11.glGetString(7936);
    }
}

