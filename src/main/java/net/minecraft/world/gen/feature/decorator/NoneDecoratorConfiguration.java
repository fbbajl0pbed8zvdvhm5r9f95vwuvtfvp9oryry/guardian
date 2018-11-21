package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;

public class NoneDecoratorConfiguration implements DecoratorConfiguration {
    @Override
    public <T> Dynamic<T> m_60452002(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.emptyMap());
    }

    public static NoneDecoratorConfiguration m_55733027(Dynamic<?> dynamic) {
        return new NoneDecoratorConfiguration();
    }
}

