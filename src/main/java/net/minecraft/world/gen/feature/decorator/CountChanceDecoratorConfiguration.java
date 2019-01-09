package net.minecraft.world.gen.feature.decorator;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;

public class CountChanceDecoratorConfiguration implements DecoratorConfiguration {
    public final int count;
    public final float chance;

    public CountChanceDecoratorConfiguration(int i, float f) {
        this.count = i;
        this.chance = f;
    }

    @Override
    public <T> Dynamic<T> m_60452002(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("count"), dynamicOps.createInt(this.count), dynamicOps.createString("chance"), dynamicOps.createFloat(this.chance)
                )
            )
        );
    }

    public static CountChanceDecoratorConfiguration m_38139748(Dynamic<?> dynamic) {
        int i = dynamic.get("count").asInt(0);
        float f = dynamic.get("chance").asFloat(0.0F);
        return new CountChanceDecoratorConfiguration(i, f);
    }
}

