package net.minecraft.server.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.living.player.PlayerEntity;

final class TargetSelector__8122720 implements EntityFilter {
    @Override
    public boolean apply(Entity var1) {
        return var1 instanceof PlayerEntity;
    }
}

