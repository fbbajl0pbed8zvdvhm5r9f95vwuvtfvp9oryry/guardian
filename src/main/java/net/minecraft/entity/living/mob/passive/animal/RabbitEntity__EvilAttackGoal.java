package net.minecraft.entity.living.mob.passive.animal;

import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.living.LivingEntity;

class RabbitEntity__EvilAttackGoal extends MeleeAttackGoal {
    public RabbitEntity__EvilAttackGoal(RabbitEntity var1) {
        super(var1, LivingEntity.class, 1.4, true);
    }

    @Override
    protected double getReach(LivingEntity var1) {
        return 4.0F + var1.width;
    }
}

