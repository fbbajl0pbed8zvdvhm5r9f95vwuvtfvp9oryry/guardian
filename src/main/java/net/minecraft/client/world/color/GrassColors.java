package net.minecraft.client.world.color;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class GrassColors {
    private static int[] colors = new int[65536];

    public static void set(int[] var0) {
        colors = var0;
    }

    public static int getColor(double var0, double var2) {
        var2 *= var0;
        int var4 = (int)((1.0 - var0) * 255.0);
        int var5 = (int)((1.0 - var2) * 255.0);
        int var6 = var5 << 8 | var4;
        return var6 > colors.length ? -65281 : colors[var6];
    }
}

