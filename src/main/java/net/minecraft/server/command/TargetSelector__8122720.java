package net.minecraft.server.command;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;

final class TargetSelector__8122720 implements Predicate {
    public boolean apply(Entity var1) {
        return var1 instanceof PlayerEntity;
    }
}

