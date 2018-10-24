package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import net.minecraft.world.gen.Configuration;

public class MineshaftConfiguration implements Configuration {
    public final double probability;
    public final MineshaftStructure.Variant variant;

    public MineshaftConfiguration(double d, MineshaftStructure.Variant variant) {
        this.probability = d;
        this.variant = variant;
    }

    public static <T> MineshaftConfiguration m_4212176(Dynamic<T> dynamic) {
        float f = dynamic.getFloat("probability", 0.0F);
        MineshaftStructure.Variant variant = MineshaftStructure.Variant.m_9564096(dynamic.getString("type", ""));
        return new MineshaftConfiguration(f, variant);
    }
}

