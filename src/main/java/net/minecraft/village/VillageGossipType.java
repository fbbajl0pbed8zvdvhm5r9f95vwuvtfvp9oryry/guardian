package net.minecraft.village;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nullable;

public enum VillageGossipType {
    MAJOR_NEGATIVE("major_negative", -5, 100, 10, 10),
    MINOR_NEGATIVE("minor_negative", -1, 200, 20, 20),
    MINOR_POSITIVE("minor_positive", 1, 200, 10, 20),
    MAJOR_POSITIVE("major_positive", 5, 100, 0, 100),
    TRADING("trading", 1, 25, 2, 20);

    public final String key;
    public final int multiplier;
    public final int maxValue;
    public final int decay;
    public final int shareDecrement;
    private static final Map<String, VillageGossipType> BY_KEY = Stream.of(values())
        .collect(ImmutableMap.toImmutableMap(villageGossipType -> villageGossipType.key, Function.identity()));

    VillageGossipType(String string, int i, int j, int k, int l) {
        this.key = string;
        this.multiplier = i;
        this.maxValue = j;
        this.decay = k;
        this.shareDecrement = l;
    }

    @Nullable
    public static VillageGossipType byKey(String string) {
        return BY_KEY.get(string);
    }
}

