package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;

class SpiderEntity__SpiderAttackGoal extends MeleeAttackGoal {
    public SpiderEntity__SpiderAttackGoal(SpiderEntity var1) {
        super(var1, PlayerEntity.class, 1.0, true);
    }

    @Override
    public boolean shouldContinue() {
        float var1 = this.entity.getBrightness(1.0F);
        if (var1 >= 0.5F && this.entity.getRandom().nextInt(100) == 0) {
            this.entity.setAttackTarget(null);
            return false;
        } else {
            return super.shouldContinue();
        }
    }

    @Override
    protected double getReach(LivingEntity var1) {
        return 4.0F + var1.width;
    }
}

