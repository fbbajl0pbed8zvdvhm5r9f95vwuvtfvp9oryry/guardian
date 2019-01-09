package net.minecraft.world.gen.feature.decorator;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;

public class CountWithExtraChanceDecoratorConfiguration implements DecoratorConfiguration {
    public final int count;
    public final float extraChance;
    public final int extraCount;

    public CountWithExtraChanceDecoratorConfiguration(int i, float f, int j) {
        this.count = i;
        this.extraChance = f;
        this.extraCount = j;
    }

    @Override
    public <T> Dynamic<T> m_60452002(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("count"),
                    dynamicOps.createInt(this.count),
                    dynamicOps.createString("extra_chance"),
                    dynamicOps.createFloat(this.extraChance),
                    dynamicOps.createString("extra_count"),
                    dynamicOps.createInt(this.extraCount)
                )
            )
        );
    }

    public static CountWithExtraChanceDecoratorConfiguration m_27633549(Dynamic<?> dynamic) {
        int i = dynamic.get("count").asInt(0);
        float f = dynamic.get("extra_chance").asFloat(0.0F);
        int j = dynamic.get("extra_count").asInt(0);
        return new CountWithExtraChanceDecoratorConfiguration(i, f, j);
    }
}

