package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;

final class Monster__7127389 implements EntityFilter {
    @Override
    public boolean apply(Entity var1) {
        return var1 instanceof Monster;
    }
}

