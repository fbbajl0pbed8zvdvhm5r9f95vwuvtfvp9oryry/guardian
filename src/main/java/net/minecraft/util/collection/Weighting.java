package net.minecraft.util.collection;

import java.util.Collection;
import java.util.Random;

public class Weighting {
    public static int getRate(Collection var0) {
        int var1 = 0;

        for (Weight var3 : var0) {
            var1 += var3.weight;
        }

        return var1;
    }

    public static Weight method_10888(Random var0, Collection var1, int var2) {
        if (var2 <= 0) {
            throw new IllegalArgumentException();
        }

        int var3 = var0.nextInt(var2);
        return method_10886(var1, var3);
    }

    public static Weight method_10886(Collection var0, int var1) {
        for (Weight var3 : var0) {
            var1 -= var3.weight;
            if (var1 < 0) {
                return var3;
            }
        }

        return null;
    }

    public static Weight method_10887(Random var0, Collection var1) {
        return method_10888(var0, var1, getRate(var1));
    }
}

