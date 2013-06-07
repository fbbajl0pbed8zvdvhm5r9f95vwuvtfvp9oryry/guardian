package net.minecraft.entity.ai.goal;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.living.LivingEntity;

class ActiveTargetGoal__2734921 implements EntityFilter {
    ActiveTargetGoal__2734921(ActiveTargetGoal var1, EntityFilter var2) {
        this.f_4949769 = var1;
        this.f_5955365 = var2;
    }

    @Override
    public boolean apply(Entity var1) {
        if (!(var1 instanceof LivingEntity)) {
            return false;
        } else {
            return this.f_5955365 != null && !this.f_5955365.apply(var1) ? false : this.f_4949769.canTarget((LivingEntity)var1, false);
        }
    }
}

