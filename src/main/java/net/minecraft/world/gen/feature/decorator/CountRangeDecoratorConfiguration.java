package net.minecraft.world.gen.feature.decorator;

public class CountRangeDecoratorConfiguration implements DecoratorConfiguration {
    public final int count;
    public final int bottomOffset;
    public final int topOffset;
    public final int max;

    public CountRangeDecoratorConfiguration(int i, int j, int k, int l) {
        this.count = i;
        this.bottomOffset = j;
        this.topOffset = k;
        this.max = l;
    }
}

