package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;

public class CountDepthDecoratorConfiguration implements DecoratorConfiguration {
    public final int count;
    public final int baseLine;
    public final int spread;

    public CountDepthDecoratorConfiguration(int i, int j, int k) {
        this.count = i;
        this.baseLine = j;
        this.spread = k;
    }

    public static CountDepthDecoratorConfiguration m_75208497(Dynamic<?> dynamic) {
        int i = dynamic.getInt("count", 0);
        int j = dynamic.getInt("baseline", 0);
        int k = dynamic.getInt("spread", 0);
        return new CountDepthDecoratorConfiguration(i, j, k);
    }
}

