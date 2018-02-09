package net.minecraft.world.gen.feature.decorator;

public class CountChanceDecoratorConfiguration implements DecoratorConfiguration {
    public final int count;
    public final float chance;

    public CountChanceDecoratorConfiguration(int i, float f) {
        this.count = i;
        this.chance = f;
    }
}

