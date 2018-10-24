package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;

public class DungeonsDecoratorConfiguration implements DecoratorConfiguration {
    public final int chance;

    public DungeonsDecoratorConfiguration(int i) {
        this.chance = i;
    }

    public static DungeonsDecoratorConfiguration m_99542895(Dynamic<?> dynamic) {
        int i = dynamic.getInt("chance", 0);
        return new DungeonsDecoratorConfiguration(i);
    }
}

