package net.minecraft.village;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nullable;

public enum VillageGossipType {
    field_18424("major_negative", -5, 100, 1, 10),
    field_18425("minor_negative", -1, 200, 2, 20),
    field_18426("minor_positive", 1, 200, 2, 20),
    field_18427("major_positive", 5, 100, 1, 10),
    field_18428("trading", 1, 25, 2, 20),
    field_18429("golem", 1, 100, 1, 1);

    public final String key;
    public final int multiplier;
    public final int maxReputation;
    public final int field_18433;
    public final int value;
    private static final Map<String, VillageGossipType> BY_KEY = Stream.of(values())
        .collect(ImmutableMap.toImmutableMap(villageGossipType -> villageGossipType.key, Function.identity()));

    VillageGossipType(String string, int i, int j, int k, int l) {
        this.key = string;
        this.multiplier = i;
        this.maxReputation = j;
        this.field_18433 = k;
        this.value = l;
    }

    @Nullable
    public static VillageGossipType byKey(String string) {
        return BY_KEY.get(string);
    }
}

