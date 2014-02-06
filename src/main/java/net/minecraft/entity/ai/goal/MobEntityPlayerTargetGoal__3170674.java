package net.minecraft.entity.ai.goal;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;

class MobEntityPlayerTargetGoal__3170674 implements EntityFilter {
    MobEntityPlayerTargetGoal__3170674(MobEntityPlayerTargetGoal var1) {
        this.f_2802027 = var1;
    }

    @Override
    public boolean apply(Entity var1) {
        if (!(var1 instanceof PlayerEntity)) {
            return false;
        }

        double var2 = this.f_2802027.getFollowRange();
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

        return var1.distanceTo(MobEntityPlayerTargetGoal.m_2022467(this.f_2802027)) > var2
            ? false
            : TrackTargetGoal.isTarget(MobEntityPlayerTargetGoal.m_2022467(this.f_2802027), (LivingEntity)var1, false, true);
    }
}

