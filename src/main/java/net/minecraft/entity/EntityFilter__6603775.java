package net.minecraft.entity;

import com.google.common.base.Predicate;
import net.minecraft.entity.living.player.PlayerEntity;

final class EntityFilter__6603775 implements Predicate {
    public boolean apply(Entity var1) {
        return !(var1 instanceof PlayerEntity) || !((PlayerEntity)var1).isSpectator();
    }
}

