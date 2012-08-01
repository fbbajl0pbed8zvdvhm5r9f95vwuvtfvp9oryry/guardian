package net.minecraft.client.color.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class FoliageColors {
    private static int[] colorMap = new int[65536];

    public static void setColorMap(int[] var0) {
        colorMap = var0;
    }

    public static int getColor(double var0, double var2) {
        var2 *= var0;
        int var4 = (int)((1.0 - var0) * 255.0);
        int var5 = (int)((1.0 - var2) * 255.0);
        return colorMap[var5 << 8 | var4];
    }

    public static int getSpruceColor() {
        return 6396257;
    }

    public static int getBirchColor() {
        return 8431445;
    }

    public static int getDefaultColor() {
        return 4764952;
    }
}

