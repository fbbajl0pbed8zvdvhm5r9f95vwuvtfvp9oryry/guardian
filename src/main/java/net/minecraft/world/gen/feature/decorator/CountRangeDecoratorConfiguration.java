package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;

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

    public static CountRangeDecoratorConfiguration m_93315959(Dynamic<?> dynamic) {
        int i = dynamic.getInt("count", 0);
        int j = dynamic.getInt("bottom_offset", 0);
        int k = dynamic.getInt("top_offset", 0);
        int l = dynamic.getInt("maximum", 0);
        return new CountRangeDecoratorConfiguration(i, j, k, l);
    }
}

