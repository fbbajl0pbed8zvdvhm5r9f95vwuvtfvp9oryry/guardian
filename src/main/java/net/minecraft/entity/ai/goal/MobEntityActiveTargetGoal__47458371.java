package net.minecraft.entity.ai.goal;

import com.google.common.base.Predicate;
import net.minecraft.entity.living.LivingEntity;

class MobEntityActiveTargetGoal__47458371 implements Predicate {
    MobEntityActiveTargetGoal__47458371(MobEntityActiveTargetGoal var1) {
        this.f_44439129 = var1;
    }

    public boolean apply(LivingEntity var1) {
        double var2 = this.f_44439129.getFollowRange();
        if (var1.isSneaking()) {
            var2 *= 0.8F;
        }

        if (var1.isInvisible()) {
            return false;
        } else {
            return var1.distanceTo(MobEntityActiveTargetGoal.m_64340319(this.f_44439129)) > var2
                ? false
                : TrackTargetGoal.isTarget(MobEntityActiveTargetGoal.m_64340319(this.f_44439129), var1, false, true);
        }
    }
}

