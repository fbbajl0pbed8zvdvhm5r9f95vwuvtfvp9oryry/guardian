package net.minecraft.util;

import java.util.Collection;
import java.util.Random;

public class WeightedPicker {
    public static int getTotalWeight(Collection<? extends WeightedPicker.Entry> collection) {
        int i = 0;

        for (WeightedPicker.Entry entry : collection) {
            i += entry.weight;
        }

        return i;
    }

    public static <T extends WeightedPicker.Entry> T pick(Random random, Collection<T> collection, int i) {
        if (i <= 0) {
            throw new IllegalArgumentException();
        }

        int j = random.nextInt(i);
        return pick(collection, j);
    }

    public static <T extends WeightedPicker.Entry> T pick(Collection<T> collection, int i) {
        for (T entry : collection) {
            i -= entry.weight;
            if (i < 0) {
                return entry;
            }
        }

        return null;
    }

    public static <T extends WeightedPicker.Entry> T pick(Random random, Collection<T> collection) {
        return pick(random, collection, getTotalWeight(collection));
    }

    public static class Entry {
        protected int weight;

        public Entry(int i) {
            this.weight = i;
        }
    }
}

