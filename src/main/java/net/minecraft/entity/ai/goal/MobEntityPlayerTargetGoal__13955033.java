package net.minecraft.entity.ai.goal;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;

class MobEntityPlayerTargetGoal__13955033 implements Predicate {
    MobEntityPlayerTargetGoal__13955033(MobEntityPlayerTargetGoal var1) {
        this.f_79841169 = var1;
    }

    public boolean apply(Entity var1) {
        if (!(var1 instanceof PlayerEntity)) {
            return false;
        }

        if (((PlayerEntity)var1).abilities.invulnerable) {
            return false;
        }

        double var2 = this.f_79841169.getFollowRange();
        if (var1.isSneaking()) {
            var2 *= 0.8F;
        }

        if (var1.isInvisible()) {
            float var4 = ((PlayerEntity)var1).getArmorEquippedRatio();
            if (var4 < 0.1F) {
                var4 = 0.1F;
            }

            var2 *= 0.7F * var4;
        }

        return var1.distanceTo(MobEntityPlayerTargetGoal.m_85698298(this.f_79841169)) > var2
            ? false
            : TrackTargetGoal.isTarget(MobEntityPlayerTargetGoal.m_85698298(this.f_79841169), (LivingEntity)var1, false, true);
    }
}

