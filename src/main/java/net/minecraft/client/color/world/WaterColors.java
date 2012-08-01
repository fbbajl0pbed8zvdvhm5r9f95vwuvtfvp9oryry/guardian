package net.minecraft.client.color.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class WaterColors {
    private static int[] field_4616 = new int[65536];

    public static void setColorMap(int[] var0) {
        field_4616 = var0;
    }
}

