package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;

public class ChanceDecoratorConfiguration implements DecoratorConfiguration {
    public final int chance;

    public ChanceDecoratorConfiguration(int i) {
        this.chance = i;
    }

    public static ChanceDecoratorConfiguration m_38536520(Dynamic<?> dynamic) {
        int i = dynamic.getInt("chance", 0);
        return new ChanceDecoratorConfiguration(i);
    }
}

