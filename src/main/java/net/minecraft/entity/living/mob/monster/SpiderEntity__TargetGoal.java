package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.living.player.PlayerEntity;

class SpiderEntity__TargetGoal extends ActiveTargetGoal {
    public SpiderEntity__TargetGoal(SpiderEntity var1) {
        super(var1, PlayerEntity.class, true);
    }

    @Override
    public boolean canStart() {
        float var1 = this.mob.getBrightness(1.0F);
        return var1 >= 0.5F ? false : super.canStart();
    }
}

