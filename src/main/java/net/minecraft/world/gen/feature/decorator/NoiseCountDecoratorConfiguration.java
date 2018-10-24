package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import net.minecraft.world.gen.Configuration;

public class NoiseCountDecoratorConfiguration implements Configuration {
    public final int ratio;
    public final double noise;

    public NoiseCountDecoratorConfiguration(int i, double d) {
        this.ratio = i;
        this.noise = d;
    }

    public static <T> NoiseCountDecoratorConfiguration m_28052830(Dynamic<T> dynamic) {
        int i = dynamic.getInt("count", 0);
        double d = dynamic.getDouble("tall_seagrass_probability", 0.0);
        return new NoiseCountDecoratorConfiguration(i, d);
    }
}

