package net.minecraft.util;

import java.util.Collection;
import java.util.Random;

public class WeightedPicker {
    public static int getTotalWeight(Collection var0) {
        int var1 = 0;

        for (WeightedPicker__Entry var3 : var0) {
            var1 += var3.weight;
        }

        return var1;
    }

    public static WeightedPicker__Entry pick(Random var0, Collection var1, int var2) {
        if (var2 <= 0) {
            throw new IllegalArgumentException();
        }

        int var3 = var0.nextInt(var2);
        return pick(var1, var3);
    }

    public static WeightedPicker__Entry pick(Collection var0, int var1) {
        for (WeightedPicker__Entry var3 : var0) {
            var1 -= var3.weight;
            if (var1 < 0) {
                return var3;
            }
        }

        return null;
    }

    public static WeightedPicker__Entry pick(Random var0, Collection var1) {
        return pick(var0, var1, getTotalWeight(var1));
    }
}

