package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;

class class_4943 implements Predicate {
    class_4943(ServerWorld var1) {
        this.field_11762 = var1;
    }

    public boolean apply(LivingEntity var1) {
        return var1 != null && var1.isAlive() && this.field_11762.hasDirectSunlight(var1.getBlockPos());
    }
}

