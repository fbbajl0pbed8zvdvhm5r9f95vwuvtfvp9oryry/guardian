package net.minecraft.entity.predicate;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.FollowTargetGoal;

class class_1711 implements EntityPredicate {
    class_1711(FollowTargetGoal var1, EntityPredicate var2) {
        this.followGoal = var1;
        this.predicate = var2;
    }

    @Override
    public boolean test(Entity var1) {
        if (!(var1 instanceof LivingEntity)) {
            return false;
        } else {
            return this.predicate != null && !this.predicate.test(var1) ? false : this.followGoal.canTrack((LivingEntity)var1, false);
        }
    }
}

