package net.minecraft.entity.living.mob.monster;

import com.google.common.base.Predicate;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

class GuardianEntity__71800536 implements Predicate {
    GuardianEntity__71800536(GuardianEntity var1) {
        this.f_72462955 = var1;
    }

    public boolean apply(ServerPlayerEntity var1) {
        return this.f_72462955.squaredDistanceTo(var1) < 2500.0 && var1.interactionManager.isSurvival();
    }
}

