package net.minecraft.world.gen;

import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public interface Configuration {
    FlowerConfiguration NONE = new FlowerConfiguration();

    <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps);
}

