package net.minecraft.world.gen.feature.decorator;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;

public class RangeDecoratorConfiguration implements DecoratorConfiguration {
    public final int min;
    public final int max;

    public RangeDecoratorConfiguration(int i, int j) {
        this.min = i;
        this.max = j;
    }

    @Override
    public <T> Dynamic<T> m_60452002(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(dynamicOps.createString("min"), dynamicOps.createInt(this.min), dynamicOps.createString("max"), dynamicOps.createInt(this.max))
            )
        );
    }

    public static RangeDecoratorConfiguration m_66704339(Dynamic<?> dynamic) {
        int i = dynamic.get("min").asInt(0);
        int j = dynamic.get("max").asInt(0);
        return new RangeDecoratorConfiguration(i, j);
    }
}

