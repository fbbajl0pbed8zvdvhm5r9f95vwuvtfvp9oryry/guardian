package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.ai.goal.ActiveTargetGoal;

class SpiderEntity__TargetGoal extends ActiveTargetGoal {
    public SpiderEntity__TargetGoal(SpiderEntity var1, Class var2) {
        super(var1, var2, true);
    }

    @Override
    public boolean canStart() {
        float var1 = this.mob.getBrightness(1.0F);
        return var1 >= 0.5F ? false : super.canStart();
    }
}

