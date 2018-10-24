package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;

public class CountChanceDecoratorConfiguration implements DecoratorConfiguration {
    public final int count;
    public final float chance;

    public CountChanceDecoratorConfiguration(int i, float f) {
        this.count = i;
        this.chance = f;
    }

    public static CountChanceDecoratorConfiguration m_38139748(Dynamic<?> dynamic) {
        int i = dynamic.getInt("count", 0);
        float f = dynamic.getFloat("chance", 0.0F);
        return new CountChanceDecoratorConfiguration(i, f);
    }
}

