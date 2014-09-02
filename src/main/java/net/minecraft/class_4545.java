package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.entity.player.ServerPlayerEntity;

class class_4545 implements Predicate {
    class_4545(GuardianEntity var1) {
        this.field_12081 = var1;
    }

    public boolean apply(ServerPlayerEntity var1) {
        return this.field_12081.squaredDistanceTo(var1) < 2500.0 && var1.interactionManager.isSurvival();
    }
}

