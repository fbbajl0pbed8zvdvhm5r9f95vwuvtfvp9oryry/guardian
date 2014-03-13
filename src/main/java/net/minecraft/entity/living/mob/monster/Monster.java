package net.minecraft.entity.living.mob.monster;

import com.google.common.base.Predicate;
import net.minecraft.entity.SpawnableEntity;

public interface Monster extends SpawnableEntity {
    Predicate FILTER = new Monster__55725140();
}

