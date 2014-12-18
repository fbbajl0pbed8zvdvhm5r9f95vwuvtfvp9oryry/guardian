package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.FindPlayerGoal;
import net.minecraft.entity.ai.goal.TrackTargetGoal;
import net.minecraft.entity.player.PlayerEntity;

class class_4532 implements Predicate {
    class_4532(FindPlayerGoal var1) {
        this.field_11962 = var1;
    }

    public boolean apply(Entity var1) {
        if (!(var1 instanceof PlayerEntity)) {
            return false;
        }

        if (((PlayerEntity)var1).abilities.invulnerable) {
            return false;
        }

        double var2 = this.field_11962.method_11022();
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

        return var1.distanceTo(FindPlayerGoal.method_11021(this.field_11962)) > var2
            ? false
            : TrackTargetGoal.method_11025(FindPlayerGoal.method_11021(this.field_11962), (LivingEntity)var1, false, true);
    }
}

