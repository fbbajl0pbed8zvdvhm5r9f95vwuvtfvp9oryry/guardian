package net.minecraft.server.command;

import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.living.player.PlayerEntity;

final class TargetSelector__8752770 implements EntityFilter {
    TargetSelector__8752770(String var1, boolean var2) {
        this.f_8081845 = var1;
        this.f_9405457 = var2;
    }

    @Override
    public boolean apply(Entity var1) {
        String var2 = Entities.getKey(var1);
        if (var2 == null && var1 instanceof PlayerEntity) {
            var2 = "Player";
        }

        return this.f_8081845.equals(var2) != this.f_9405457;
    }
}

