package net.minecraft.server.command;

import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.living.player.PlayerEntity;

final class TargetSelector__42505900 implements EntityFilter {
    TargetSelector__42505900(String var1, boolean var2) {
        this.f_65943908 = var1;
        this.f_56924661 = var2;
    }

    @Override
    public boolean apply(Entity var1) {
        String var2 = Entities.getKey(var1);
        if (var2 == null && var1 instanceof PlayerEntity) {
            var2 = "Player";
        }

        return this.f_65943908.equals(var2) != this.f_56924661;
    }
}

