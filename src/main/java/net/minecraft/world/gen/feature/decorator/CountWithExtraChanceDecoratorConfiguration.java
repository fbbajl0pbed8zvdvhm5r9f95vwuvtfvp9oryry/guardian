package net.minecraft.world.gen.feature.decorator;

public class CountWithExtraChanceDecoratorConfiguration implements DecoratorConfiguration {
    public final int count;
    public final float extraChance;
    public final int extraCount;

    public CountWithExtraChanceDecoratorConfiguration(int i, float f, int j) {
        this.count = i;
        this.extraChance = f;
        this.extraCount = 1;
    }
}

