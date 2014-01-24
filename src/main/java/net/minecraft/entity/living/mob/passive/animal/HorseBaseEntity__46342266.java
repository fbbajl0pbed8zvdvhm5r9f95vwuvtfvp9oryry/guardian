package net.minecraft.entity.living.mob.passive.animal;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;

final class HorseBaseEntity__46342266 implements EntityFilter {
    @Override
    public boolean apply(Entity var1) {
        return var1 instanceof HorseBaseEntity && ((HorseBaseEntity)var1).isBred();
    }
}

