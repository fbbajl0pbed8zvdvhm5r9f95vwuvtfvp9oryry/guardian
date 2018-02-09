package net.minecraft.world.gen.feature.decorator;

public class NoiseDecoratorConfiguration implements DecoratorConfiguration {
    public final double noise;
    public final int below;
    public final int above;

    public NoiseDecoratorConfiguration(double d, int i, int j) {
        this.noise = d;
        this.below = i;
        this.above = j;
    }
}

