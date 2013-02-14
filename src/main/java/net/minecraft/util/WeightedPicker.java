package net.minecraft.util;

import java.util.Collection;
import java.util.Random;

public class WeightedPicker {
    public static int getTotalWeight(Collection<? extends WeightedPicker__Entry> var0) {
        int var1 = 0;

        for (WeightedPicker__Entry var3 : var0) {
            var1 += var3.weight;
        }

        return var1;
    }

    public static <T extends WeightedPicker__Entry> T pick(Random var0, Collection<T> var1, int var2) {
        if (var2 <= 0) {
            throw new IllegalArgumentException();
        }

        int var3 = var0.nextInt(var2);

        for (WeightedPicker__Entry var5 : var1) {
            var3 -= var5.weight;
            if (var3 < 0) {
                return (T)var5;
            }
        }

        return null;
    }

    public static <T extends WeightedPicker__Entry> T pick(Random var0, Collection<T> var1) {
        return pick(var0, var1, getTotalWeight(var1));
    }

    public static int getTotalWeight(WeightedPicker__Entry[] var0) {
        int var1 = 0;

        for (WeightedPicker__Entry var5 : var0) {
            var1 += var5.weight;
        }

        return var1;
    }

    public static WeightedPicker__Entry pick(Random var0, WeightedPicker__Entry[] var1, int var2) {
        if (var2 <= 0) {
            throw new IllegalArgumentException();
        }

        int var3 = var0.nextInt(var2);

        for (WeightedPicker__Entry var7 : var1) {
            var3 -= var7.weight;
            if (var3 < 0) {
                return var7;
            }
        }

        return null;
    }

    public static WeightedPicker__Entry pick(Random var0, WeightedPicker__Entry[] var1) {
        return pick(var0, var1, getTotalWeight(var1));
    }
}

