package net.minecraft.server.world;

import com.google.common.base.Predicate;
import net.minecraft.entity.living.LivingEntity;

class ServerWorld__47142767 implements Predicate {
    ServerWorld__47142767(ServerWorld var1) {
        this.f_22257097 = var1;
    }

    public boolean apply(LivingEntity var1) {
        return var1 != null && var1.isAlive() && this.f_22257097.hasSkyAccess(var1.getCommandSourceBlockPos());
    }
}

