package net.minecraft.entity.mob.monster.boss;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.MobType;
import net.minecraft.entity.mob.MobEntity;

final class WitherEntity__53283483 implements EntityFilter {
    @Override
    public boolean apply(Entity var1) {
        return var1 instanceof MobEntity && ((MobEntity)var1).getMobType() != MobType.UNDEAD;
    }
}

