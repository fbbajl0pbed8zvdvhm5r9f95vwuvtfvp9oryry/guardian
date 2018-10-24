package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;

public class CountWithExtraChanceDecoratorConfiguration implements DecoratorConfiguration {
    public final int count;
    public final float extraChance;
    public final int extraCount;

    public CountWithExtraChanceDecoratorConfiguration(int i, float f, int j) {
        this.count = i;
        this.extraChance = f;
        this.extraCount = j;
    }

    public static CountWithExtraChanceDecoratorConfiguration m_27633549(Dynamic<?> dynamic) {
        int i = dynamic.getInt("count", 0);
        float f = dynamic.getFloat("extra_chance", 0.0F);
        int j = dynamic.getInt("extra_count", 0);
        return new CountWithExtraChanceDecoratorConfiguration(i, f, j);
    }
}

