package net.minecraft.server.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

final class TargetSelector__20541687 implements EntityFilter {
    TargetSelector__20541687(int var1, int var2) {
        this.f_97343651 = var1;
        this.f_44863910 = var2;
    }

    @Override
    public boolean apply(Entity var1) {
        if (!(var1 instanceof ServerPlayerEntity)) {
            return false;
        }

        ServerPlayerEntity var2 = (ServerPlayerEntity)var1;
        return (this.f_97343651 <= -1 || var2.xpLevel >= this.f_97343651) && (this.f_44863910 <= -1 || var2.xpLevel <= this.f_44863910);
    }
}

