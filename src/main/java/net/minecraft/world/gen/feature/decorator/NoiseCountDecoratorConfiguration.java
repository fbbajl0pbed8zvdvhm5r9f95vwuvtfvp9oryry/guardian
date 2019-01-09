package net.minecraft.world.gen.feature.decorator;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.world.gen.Configuration;

public class NoiseCountDecoratorConfiguration implements Configuration {
    public final int ratio;
    public final double noise;

    public NoiseCountDecoratorConfiguration(int i, double d) {
        this.ratio = i;
        this.noise = d;
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("count"),
                    dynamicOps.createInt(this.ratio),
                    dynamicOps.createString("tall_seagrass_probability"),
                    dynamicOps.createDouble(this.noise)
                )
            )
        );
    }

    public static <T> NoiseCountDecoratorConfiguration m_28052830(Dynamic<T> dynamic) {
        int i = dynamic.get("count").asInt(0);
        double d = dynamic.get("tall_seagrass_probability").asDouble(0.0);
        return new NoiseCountDecoratorConfiguration(i, d);
    }
}

