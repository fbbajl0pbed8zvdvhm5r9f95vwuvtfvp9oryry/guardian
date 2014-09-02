package net.minecraft;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.mob.SpiderEntity;

class class_2661 extends MeleeAttackGoal {
    public class_2661(SpiderEntity var1, Class var2) {
        super(var1, var2, 1.0, true);
    }

    @Override
    public boolean shouldContinue() {
        float var1 = this.mob.getBrightnessAtEyes(1.0F);
        if (var1 >= 0.5F && this.mob.getRandom().nextInt(100) == 0) {
            this.mob.setTarget(null);
            return false;
        } else {
            return super.shouldContinue();
        }
    }

    @Override
    protected double getSquaredMaxAttackDistance(LivingEntity var1) {
        return 4.0F + var1.width;
    }
}

