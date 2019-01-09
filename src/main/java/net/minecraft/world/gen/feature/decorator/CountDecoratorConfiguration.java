package net.minecraft.world.gen.feature.decorator;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;

public class CountDecoratorConfiguration implements DecoratorConfiguration {
    public final int count;

    public CountDecoratorConfiguration(int i) {
        this.count = i;
    }

    @Override
    public <T> Dynamic<T> m_2732983(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("count"), dynamicOps.createInt(this.count))));
    }

    public static CountDecoratorConfiguration m_2916695(Dynamic<?> dynamic) {
        int i = dynamic.get("count").asInt(0);
        return new CountDecoratorConfiguration(i);
    }
}

