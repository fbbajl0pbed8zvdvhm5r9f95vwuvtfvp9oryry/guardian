package net.minecraft.server.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

final class TargetSelector__2862430 implements EntityFilter {
    TargetSelector__2862430(int var1, int var2) {
        this.f_8170382 = var1;
        this.f_1144617 = var2;
    }

    @Override
    public boolean apply(Entity var1) {
        if (!(var1 instanceof ServerPlayerEntity)) {
            return false;
        }

        ServerPlayerEntity var2 = (ServerPlayerEntity)var1;
        return (this.f_8170382 <= -1 || var2.xpLevel >= this.f_8170382) && (this.f_1144617 <= -1 || var2.xpLevel <= this.f_1144617);
    }
}

