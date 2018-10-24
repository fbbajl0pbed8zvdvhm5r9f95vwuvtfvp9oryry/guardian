package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;

public class LakeChanceDecoratorConfiguration implements DecoratorConfiguration {
    public final int chance;

    public LakeChanceDecoratorConfiguration(int i) {
        this.chance = i;
    }

    public static LakeChanceDecoratorConfiguration m_91621581(Dynamic<?> dynamic) {
        int i = dynamic.getInt("chance", 0);
        return new LakeChanceDecoratorConfiguration(i);
    }
}

