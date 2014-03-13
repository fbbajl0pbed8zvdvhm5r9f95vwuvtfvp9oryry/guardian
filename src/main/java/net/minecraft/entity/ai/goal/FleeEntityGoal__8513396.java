package net.minecraft.entity.ai.goal;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

class FleeEntityGoal__8513396 implements Predicate {
    FleeEntityGoal__8513396(FleeEntityGoal var1) {
        this.fleeGoal = var1;
    }

    public boolean apply(Entity var1) {
        return var1.isAlive() && FleeEntityGoal.getMob(this.fleeGoal).getMobVisibilityCache().canSee(var1);
    }
}

