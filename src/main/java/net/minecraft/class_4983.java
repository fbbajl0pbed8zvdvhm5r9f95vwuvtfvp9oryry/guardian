package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

final class class_4983 implements Predicate {
    public boolean apply(Entity var1) {
        return !(var1 instanceof PlayerEntity) || !((PlayerEntity)var1).isSpectator();
    }
}

