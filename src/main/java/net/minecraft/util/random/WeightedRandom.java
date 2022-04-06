package net.minecraft.util.random;

import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.util.RandomSource;

public class WeightedRandom {
    private WeightedRandom() {
    }

    public static int getTotalWeight(List<? extends WeightedEntry> list) {
        long l = 0L;

        WeightedEntry weightedEntry;
        for(Iterator var3 = list.iterator(); var3.hasNext(); l += (long)weightedEntry.getWeight().asInt()) {
            weightedEntry = (WeightedEntry)var3.next();
        }

        if (l > 2147483647L) {
            throw new IllegalArgumentException("Sum of weights must be <= 2147483647");
        } else {
            return (int)l;
        }
    }

    public static <T extends WeightedEntry> Optional<T> getRandomItem(RandomSource randomSource, List<T> list, int i) {
        if (i < 0) {
            throw (IllegalArgumentException)Util.pauseInIde(new IllegalArgumentException("Negative total weight in getRandomItem"));
        } else if (i == 0) {
            return Optional.empty();
        } else {
            int j = randomSource.nextInt(i);
            return getWeightedItem(list, j);
        }
    }

    public static <T extends WeightedEntry> Optional<T> getWeightedItem(List<T> list, int i) {
        Iterator var2 = list.iterator();

        WeightedEntry weightedEntry;
        do {
            if (!var2.hasNext()) {
                return Optional.empty();
            }

            weightedEntry = (WeightedEntry)var2.next();
            i -= weightedEntry.getWeight().asInt();
        } while(i >= 0);

        return Optional.of(weightedEntry);
    }

    public static <T extends WeightedEntry> Optional<T> getRandomItem(RandomSource randomSource, List<T> list) {
        return getRandomItem(randomSource, list, getTotalWeight(list));
    }
}

