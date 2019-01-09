package net.minecraft.world.gen.structure;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.world.gen.Configuration;

public class MineshaftConfiguration implements Configuration {
    public final double probability;
    public final MineshaftStructure.Variant variant;

    public MineshaftConfiguration(double d, MineshaftStructure.Variant variant) {
        this.probability = d;
        this.variant = variant;
    }

    @Override
    public <T> Dynamic<T> m_0420110(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("probability"),
                    dynamicOps.createDouble(this.probability),
                    dynamicOps.createString("type"),
                    dynamicOps.createString(this.variant.m_2313201())
                )
            )
        );
    }

    public static <T> MineshaftConfiguration m_4212176(Dynamic<T> dynamic) {
        float f = dynamic.get("probability").asFloat(0.0F);
        MineshaftStructure.Variant variant = MineshaftStructure.Variant.m_9564096(dynamic.get("type").asString(""));
        return new MineshaftConfiguration(f, variant);
    }
}

