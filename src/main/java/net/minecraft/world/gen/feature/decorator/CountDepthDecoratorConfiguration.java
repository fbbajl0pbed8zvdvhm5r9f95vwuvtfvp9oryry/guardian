package net.minecraft.world.gen.feature.decorator;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;

public class CountDepthDecoratorConfiguration implements DecoratorConfiguration {
    public final int count;
    public final int baseLine;
    public final int spread;

    public CountDepthDecoratorConfiguration(int i, int j, int k) {
        this.count = i;
        this.baseLine = j;
        this.spread = k;
    }

    @Override
    public <T> Dynamic<T> m_60452002(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("count"),
                    dynamicOps.createInt(this.count),
                    dynamicOps.createString("baseline"),
                    dynamicOps.createInt(this.baseLine),
                    dynamicOps.createString("spread"),
                    dynamicOps.createInt(this.spread)
                )
            )
        );
    }

    public static CountDepthDecoratorConfiguration m_75208497(Dynamic<?> dynamic) {
        int i = dynamic.get("count").asInt(0);
        int j = dynamic.get("baseline").asInt(0);
        int k = dynamic.get("spread").asInt(0);
        return new CountDepthDecoratorConfiguration(i, j, k);
    }
}

