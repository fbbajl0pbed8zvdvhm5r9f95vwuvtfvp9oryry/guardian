package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.player.PlayerEntity;

class class_4533 implements Predicate {
    class_4533(FollowTargetGoal var1, Predicate var2) {
        this.field_6870 = var1;
        this.field_11964 = var2;
    }

    public boolean apply(LivingEntity var1) {
        if (this.field_11964 != null && !this.field_11964.apply(var1)) {
            return false;
        }

        if (var1 instanceof PlayerEntity) {
            double var2 = this.field_6870.getFollowRange();
            if (var1.isSneaking()) {
                var2 *= 0.8F;
            }

            if (var1.isInvisible()) {
                float var4 = ((PlayerEntity)var1).method_4575();
                if (var4 < 0.1F) {
                    var4 = 0.1F;
                }

                var2 *= 0.7F * var4;
            }

            if (var1.distanceTo(this.field_6870.mob) > var2) {
                return false;
            }
        }

        return this.field_6870.canTrack(var1, false);
    }
}

