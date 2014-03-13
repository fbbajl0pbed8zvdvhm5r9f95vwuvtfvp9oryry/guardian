package net.minecraft.server.command;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

final class TargetSelector__9272309 implements Predicate {
    TargetSelector__9272309(int var1) {
        this.f_3555588 = var1;
    }

    public boolean apply(Entity var1) {
        if (!(var1 instanceof ServerPlayerEntity)) {
            return false;
        }

        ServerPlayerEntity var2 = (ServerPlayerEntity)var1;
        return var2.interactionManager.getGameMode().getId() == this.f_3555588;
    }
}

