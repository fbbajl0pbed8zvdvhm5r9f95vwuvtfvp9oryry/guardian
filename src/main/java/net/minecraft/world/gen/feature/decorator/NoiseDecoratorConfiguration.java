package net.minecraft.world.gen.feature.decorator;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;

public class NoiseDecoratorConfiguration implements DecoratorConfiguration {
    public final double noise;
    public final int below;
    public final int above;

    public NoiseDecoratorConfiguration(double d, int i, int j) {
        this.noise = d;
        this.below = i;
        this.above = j;
    }

    @Override
    public <T> Dynamic<T> m_60452002(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("noise_level"),
                    dynamicOps.createDouble(this.noise),
                    dynamicOps.createString("below_noise"),
                    dynamicOps.createInt(this.below),
                    dynamicOps.createString("above_noise"),
                    dynamicOps.createInt(this.above)
                )
            )
        );
    }

    public static NoiseDecoratorConfiguration m_71119109(Dynamic<?> dynamic) {
        double d = dynamic.get("noise_level").asDouble(0.0);
        int i = dynamic.get("below_noise").asInt(0);
        int j = dynamic.get("above_noise").asInt(0);
        return new NoiseDecoratorConfiguration(d, i, j);
    }
}

