package net.minecraft.client.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class IntegerBuffer {
    private static final Integer[] INTEGERS = new Integer[65535];

    public static Integer get(int var0) {
        return var0 > 0 && var0 < INTEGERS.length ? INTEGERS[var0] : var0;
    }

    static {
        int var0 = 0;

        for (int var1 = INTEGERS.length; var0 < var1; var0++) {
            INTEGERS[var0] = var0;
        }
    }
}

