package net.minecraft.entity.living.mob.monster;

import com.google.common.base.Predicate;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

class GuardianEntity__3263810 implements Predicate {
    GuardianEntity__3263810(GuardianEntity var1) {
        this.f_8610776 = var1;
    }

    public boolean apply(ServerPlayerEntity var1) {
        return this.f_8610776.squaredDistanceTo(var1) < 2500.0 && var1.interactionManager.isSurvival();
    }
}

