package net.minecraft.world.gen.feature.decorator;

public class ChanceRangeDecoratorConfiguration implements DecoratorConfiguration {
    public final float chance;
    public final int bottomOffset;
    public final int topOffset;
    public final int top;

    public ChanceRangeDecoratorConfiguration(float f, int i, int j, int k) {
        this.chance = f;
        this.topOffset = i;
        this.bottomOffset = j;
        this.top = k;
    }
}

