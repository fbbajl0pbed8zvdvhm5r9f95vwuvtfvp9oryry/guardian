package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;

public class ChanceRangeDecoratorConfiguration implements DecoratorConfiguration {
    public final float chance;
    public final int topOffset;
    public final int bottomOffset;
    public final int top;

    public ChanceRangeDecoratorConfiguration(float f, int i, int j, int k) {
        this.chance = f;
        this.topOffset = i;
        this.bottomOffset = j;
        this.top = k;
    }

    public static ChanceRangeDecoratorConfiguration m_76807395(Dynamic<?> dynamic) {
        float f = dynamic.getFloat("chance", 0.0F);
        int i = dynamic.getInt("bottom_offset", 0);
        int j = dynamic.getInt("top_offset", 0);
        int k = dynamic.getInt("top", 0);
        return new ChanceRangeDecoratorConfiguration(f, i, j, k);
    }
}

