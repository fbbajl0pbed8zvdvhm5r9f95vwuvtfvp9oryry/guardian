package net.minecraft.world.gen.feature.decorator;

public class CountDepthDecoratorConfiguration implements DecoratorConfiguration {
    public final int count;
    public final int baseLine;
    public final int spread;

    public CountDepthDecoratorConfiguration(int i, int j, int k) {
        this.count = i;
        this.baseLine = j;
        this.spread = k;
    }
}

