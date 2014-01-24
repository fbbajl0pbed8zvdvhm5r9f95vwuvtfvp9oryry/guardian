package net.minecraft.entity.living.mob.monster.boss;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.MobType;
import net.minecraft.entity.living.LivingEntity;

final class WitherEntity__53283483 implements EntityFilter {
    @Override
    public boolean apply(Entity var1) {
        return var1 instanceof LivingEntity && ((LivingEntity)var1).getMobType() != MobType.UNDEAD;
    }
}

