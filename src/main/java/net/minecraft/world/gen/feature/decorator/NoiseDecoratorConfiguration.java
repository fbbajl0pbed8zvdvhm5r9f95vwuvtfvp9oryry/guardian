package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;

public class NoiseDecoratorConfiguration implements DecoratorConfiguration {
    public final double noise;
    public final int below;
    public final int above;

    public NoiseDecoratorConfiguration(double d, int i, int j) {
        this.noise = d;
        this.below = i;
        this.above = j;
    }

    public static NoiseDecoratorConfiguration m_71119109(Dynamic<?> dynamic) {
        double d = dynamic.getDouble("noise_level", 0.0);
        int i = dynamic.getInt("below_noise", 0);
        int j = dynamic.getInt("above_noise", 0);
        return new NoiseDecoratorConfiguration(d, i, j);
    }
}

