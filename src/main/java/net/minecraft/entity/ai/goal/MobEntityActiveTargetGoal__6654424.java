package net.minecraft.entity.ai.goal;

import com.google.common.base.Predicate;
import net.minecraft.entity.living.LivingEntity;

class MobEntityActiveTargetGoal__6654424 implements Predicate {
    MobEntityActiveTargetGoal__6654424(MobEntityActiveTargetGoal var1) {
        this.f_1159962 = var1;
    }

    public boolean apply(LivingEntity var1) {
        double var2 = this.f_1159962.getFollowRange();
        if (var1.isSneaking()) {
            var2 *= 0.8F;
        }

        if (var1.isInvisible()) {
            return false;
        } else {
            return var1.distanceTo(MobEntityActiveTargetGoal.m_4907891(this.f_1159962)) > var2
                ? false
                : TrackTargetGoal.isTarget(MobEntityActiveTargetGoal.m_4907891(this.f_1159962), var1, false, true);
        }
    }
}

