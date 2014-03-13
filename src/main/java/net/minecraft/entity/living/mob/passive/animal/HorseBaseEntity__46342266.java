package net.minecraft.entity.living.mob.passive.animal;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

final class HorseBaseEntity__46342266 implements Predicate {
    public boolean apply(Entity var1) {
        return var1 instanceof HorseBaseEntity && ((HorseBaseEntity)var1).isBred();
    }
}

