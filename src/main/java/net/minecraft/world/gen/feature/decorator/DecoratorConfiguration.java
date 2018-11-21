package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;

public interface DecoratorConfiguration {
    NoneDecoratorConfiguration NONE = new NoneDecoratorConfiguration();

    <T> Dynamic<T> m_2732983(DynamicOps<T> dynamicOps);
}

