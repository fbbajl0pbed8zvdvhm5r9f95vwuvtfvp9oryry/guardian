package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.goal.FleeEntityGoal;

class class_4985 implements Predicate {
    class_4985(FleeEntityGoal var1) {
        this.field_6139 = var1;
    }

    public boolean apply(Entity var1) {
        return var1.isAlive() && this.field_6139.mob.getVisibilityCache().canSee(var1);
    }
}

