package net.minecraft.server.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

final class TargetSelector__72940618 implements EntityFilter {
    TargetSelector__72940618(int var1) {
        this.f_39670685 = var1;
    }

    @Override
    public boolean apply(Entity var1) {
        if (!(var1 instanceof ServerPlayerEntity)) {
            return false;
        }

        ServerPlayerEntity var2 = (ServerPlayerEntity)var1;
        return var2.interactionManager.getGameMode().getId() == this.f_39670685;
    }
}

