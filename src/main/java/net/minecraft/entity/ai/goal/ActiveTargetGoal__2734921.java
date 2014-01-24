package net.minecraft.entity.ai.goal;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;

class ActiveTargetGoal__2734921 implements EntityFilter {
    ActiveTargetGoal__2734921(ActiveTargetGoal var1, EntityFilter var2) {
        this.f_4949769 = var1;
        this.f_5955365 = var2;
    }

    @Override
    public boolean apply(Entity var1) {
        if (!(var1 instanceof LivingEntity)) {
            return false;
        }

        if (this.f_5955365 != null && !this.f_5955365.apply(var1)) {
            return false;
        }

        if (var1 instanceof PlayerEntity) {
            double var2 = this.f_4949769.getFollowRange();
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

            if (var1.distanceTo(this.f_4949769.mob) > var2) {
                return false;
            }
        }

        return this.f_4949769.canTarget((LivingEntity)var1, false);
    }
}

