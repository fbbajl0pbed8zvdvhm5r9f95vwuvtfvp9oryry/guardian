package net.minecraft.entity.predicate;

import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.goal.FleeEntityGoal;

class FleeingEntityPredicate implements EntityPredicate {
    FleeingEntityPredicate(FleeEntityGoal var1) {
        this.fleeGoal = var1;
    }

    @Override
    public boolean test(Entity var1) {
        return var1.isAlive() && FleeEntityGoal.method_5406(this.fleeGoal).getVisibilityCache().canSee(var1);
    }
}

