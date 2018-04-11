package net.minecraft.world.gen.feature.decorator;

public class NoiseCountDecoratorConfiguration implements DecoratorConfiguration {
    public final int ratio;
    public final double noise;

    public NoiseCountDecoratorConfiguration(int i, double d) {
        this.ratio = i;
        this.noise = d;
    }
}

