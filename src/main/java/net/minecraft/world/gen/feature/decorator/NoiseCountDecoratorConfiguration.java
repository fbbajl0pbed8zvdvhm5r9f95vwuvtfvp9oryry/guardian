package net.minecraft.world.gen.feature.decorator;

public class NoiseCountDecoratorConfiguration implements DecoratorConfiguration {
    final int ratio;
    final double noise;

    public NoiseCountDecoratorConfiguration(int i, double d) {
        this.ratio = i;
        this.noise = d;
    }
}

