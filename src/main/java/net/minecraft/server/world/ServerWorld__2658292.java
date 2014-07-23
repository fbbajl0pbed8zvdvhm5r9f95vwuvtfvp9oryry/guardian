package net.minecraft.server.world;

import com.google.common.base.Predicate;
import net.minecraft.entity.living.LivingEntity;

class ServerWorld__2658292 implements Predicate {
    ServerWorld__2658292(ServerWorld var1) {
        this.f_9949461 = var1;
    }

    public boolean apply(LivingEntity var1) {
        return var1 != null && var1.isAlive() && this.f_9949461.hasSkyAccess(var1.getCommandSourceBlockPos());
    }
}

