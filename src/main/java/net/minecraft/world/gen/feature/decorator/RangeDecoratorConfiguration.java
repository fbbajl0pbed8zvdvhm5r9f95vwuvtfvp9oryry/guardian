package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;

public class RangeDecoratorConfiguration implements DecoratorConfiguration {
    public final int min;
    public final int max;

    public RangeDecoratorConfiguration(int i, int j) {
        this.min = i;
        this.max = j;
    }

    public static RangeDecoratorConfiguration m_66704339(Dynamic<?> dynamic) {
        int i = dynamic.getInt("min", 0);
        int j = dynamic.getInt("max", 0);
        return new RangeDecoratorConfiguration(i, j);
    }
}

