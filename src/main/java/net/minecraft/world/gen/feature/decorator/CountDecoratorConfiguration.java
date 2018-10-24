package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;

public class CountDecoratorConfiguration implements DecoratorConfiguration {
    public final int count;

    public CountDecoratorConfiguration(int i) {
        this.count = i;
    }

    public static CountDecoratorConfiguration m_89037210(Dynamic<?> dynamic) {
        int i = dynamic.getInt("count", 0);
        return new CountDecoratorConfiguration(i);
    }
}

