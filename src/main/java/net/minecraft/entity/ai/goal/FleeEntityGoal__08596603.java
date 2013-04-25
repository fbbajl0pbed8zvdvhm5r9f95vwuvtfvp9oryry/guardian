package net.minecraft.entity.ai.goal;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;

class FleeEntityGoal__08596603 implements EntityFilter {
    FleeEntityGoal__08596603(FleeEntityGoal var1) {
        this.fleeGoal = var1;
    }

    @Override
    public boolean apply(Entity var1) {
        return var1.isAlive() && FleeEntityGoal.getMob(this.fleeGoal).getMobVisibilityCache().canSee(var1);
    }
}

