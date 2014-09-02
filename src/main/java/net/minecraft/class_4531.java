package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.FindNearestEntityGoal;
import net.minecraft.entity.ai.goal.TrackTargetGoal;

class class_4531 implements Predicate {
    class_4531(FindNearestEntityGoal var1) {
        this.field_11956 = var1;
    }

    public boolean apply(LivingEntity var1) {
        double var2 = this.field_11956.method_11019();
        if (var1.isSneaking()) {
            var2 *= 0.8F;
        }

        if (var1.isInvisible()) {
            return false;
        } else {
            return var1.distanceTo(FindNearestEntityGoal.method_11018(this.field_11956)) > var2
                ? false
                : TrackTargetGoal.method_11025(FindNearestEntityGoal.method_11018(this.field_11956), var1, false, true);
        }
    }
}

