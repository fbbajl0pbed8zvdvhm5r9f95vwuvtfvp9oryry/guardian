package net.minecraft.world.gen.feature.decorator;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;

public class ChanceDecoratorConfiguration implements DecoratorConfiguration {
    public final int chance;

    public ChanceDecoratorConfiguration(int i) {
        this.chance = i;
    }

    @Override
    public <T> Dynamic<T> m_60452002(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("chance"), dynamicOps.createInt(this.chance))));
    }

    public static ChanceDecoratorConfiguration m_38536520(Dynamic<?> dynamic) {
        int i = dynamic.get("chance").asInt(0);
        return new ChanceDecoratorConfiguration(i);
    }
}

