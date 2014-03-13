package net.minecraft.entity.living.mob.monster.boss;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.living.LivingEntity;

final class WitherEntity__9978720 implements Predicate {
    public boolean apply(Entity var1) {
        return var1 instanceof LivingEntity && ((LivingEntity)var1).getMobType() != MobType.UNDEAD;
    }
}

