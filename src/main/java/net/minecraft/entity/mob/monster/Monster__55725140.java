package net.minecraft.entity.mob.monster;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;

final class Monster__55725140 implements EntityFilter {
    @Override
    public boolean apply(Entity var1) {
        return var1 instanceof Monster;
    }
}

