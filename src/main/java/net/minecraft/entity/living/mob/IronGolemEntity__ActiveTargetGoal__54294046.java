package net.minecraft.entity.living.mob;

import com.google.common.base.Predicate;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.player.PlayerEntity;

class IronGolemEntity__ActiveTargetGoal__54294046 implements Predicate {
    IronGolemEntity__ActiveTargetGoal__54294046(IronGolemEntity__ActiveTargetGoal var1, Predicate var2, PathFinderMobEntity var3) {
        this.f_48050748 = var1;
        this.f_03891574 = var2;
        this.f_86776083 = var3;
    }

    public boolean apply(LivingEntity var1) {
        if (this.f_03891574 != null && !this.f_03891574.apply(var1)) {
            return false;
        }

        if (var1 instanceof CreeperEntity) {
            return false;
        }

        if (var1 instanceof PlayerEntity) {
            double var2 = IronGolemEntity__ActiveTargetGoal.m_80514185(this.f_48050748);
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

            if (var1.distanceTo(this.f_86776083) > var2) {
                return false;
            }
        }

        return IronGolemEntity__ActiveTargetGoal.m_98762121(this.f_48050748, var1, false);
    }
}

