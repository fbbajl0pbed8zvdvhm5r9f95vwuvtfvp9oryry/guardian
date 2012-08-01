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

    public static Weight getRandom(Random var0, Collection var1, int var2) {
        if (var2 <= 0) {
            throw new IllegalArgumentException();
        }

        int var3 = var0.nextInt(var2);

        for (Weight var5 : var1) {
            var3 -= var5.weight;
            if (var3 < 0) {
                return var5;
            }
        }

        return null;
    }

    public static Weight getRandom(Random var0, Collection var1) {
        return getRandom(var0, var1, getRate(var1));
    }

    public static int getWeightSum(Weight[] var0) {
        int var1 = 0;

        for (Weight var5 : var0) {
            var1 += var5.weight;
        }

        return var1;
    }

    public static Weight getRandom(Random var0, Weight[] var1, int var2) {
        if (var2 <= 0) {
            throw new IllegalArgumentException();
        }

        int var3 = var0.nextInt(var2);

        for (Weight var7 : var1) {
            var3 -= var7.weight;
            if (var3 < 0) {
                return var7;
            }
        }

        return null;
    }

    public static Weight getRandom(Random var0, Weight[] var1) {
        return getRandom(var0, var1, getWeightSum(var1));
    }
}

