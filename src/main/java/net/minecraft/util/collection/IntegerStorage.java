package net.minecraft.util.collection;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class IntegerStorage {
    private static final Integer[] INTS = new Integer[65535];

    public static Integer get(int var0) {
        return var0 > 0 && var0 < INTS.length ? INTS[var0] : var0;
    }

    static {
        int var0 = 0;

        for (int var1 = INTS.length; var0 < var1; var0++) {
            INTS[var0] = var0;
        }
    }
}

