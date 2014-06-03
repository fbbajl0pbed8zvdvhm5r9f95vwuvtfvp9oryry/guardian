package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public class RendererUtility {
    public static void render(RealmsButton var0, int var1, int var2) {
        var0.render(MinecraftClient.getInstance(), var1, var2);
    }
}

