package net.minecraft.world.gen.feature.decorator;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;

public class LakeChanceDecoratorConfiguration implements DecoratorConfiguration {
    public final int chance;

    public LakeChanceDecoratorConfiguration(int i) {
        this.chance = i;
    }

    @Override
    public <T> Dynamic<T> m_60452002(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("chance"), dynamicOps.createInt(this.chance))));
    }

    public static LakeChanceDecoratorConfiguration m_91621581(Dynamic<?> dynamic) {
        int i = dynamic.get("chance").asInt(0);
        return new LakeChanceDecoratorConfiguration(i);
    }
}

