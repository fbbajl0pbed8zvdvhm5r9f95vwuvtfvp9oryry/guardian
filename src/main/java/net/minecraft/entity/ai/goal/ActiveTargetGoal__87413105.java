package net.minecraft.entity.ai.goal;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.living.LivingEntity;

class ActiveTargetGoal__87413105 implements EntityFilter {
    ActiveTargetGoal__87413105(ActiveTargetGoal var1, EntityFilter var2) {
        this.f_27919480 = var1;
        this.f_66293727 = var2;
    }

    @Override
    public boolean apply(Entity var1) {
        if (!(var1 instanceof LivingEntity)) {
            return false;
        } else {
            return this.f_66293727 != null && !this.f_66293727.apply(var1) ? false : this.f_27919480.canTarget((LivingEntity)var1, false);
        }
    }
}

