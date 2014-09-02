package net.minecraft;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.passive.RabbitEntity;

class class_2624 extends MeleeAttackGoal {
    public class_2624(RabbitEntity var1) {
        super(var1, LivingEntity.class, 1.4, true);
    }

    @Override
    protected double getSquaredMaxAttackDistance(LivingEntity var1) {
        return 4.0F + var1.width;
    }
}

