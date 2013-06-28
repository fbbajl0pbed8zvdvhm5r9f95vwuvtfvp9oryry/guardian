package net.minecraft.entity.predicate;

import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.HorseBaseEntity;

final class HorseReadyToBreedEntityPredicate implements EntityPredicate {
    @Override
    public boolean test(Entity var1) {
        return var1 instanceof HorseBaseEntity && ((HorseBaseEntity)var1).isReadyToBreed();
    }
}

