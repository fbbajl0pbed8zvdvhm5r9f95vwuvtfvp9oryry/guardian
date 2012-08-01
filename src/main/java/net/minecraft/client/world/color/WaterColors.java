package net.minecraft.client.world.color;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class WaterColors {
    private static int[] colors = new int[65536];

    public static void set(int[] var0) {
        colors = var0;
    }
}

