package net.minecraft.entity.living.mob.monster;

import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnableEntity;

public interface Monster extends SpawnableEntity {
    Predicate<Entity> FILTER = entity -> entity instanceof Monster;
    Predicate<Entity> VISIBLE_MONSTER_FILTER = entity -> entity instanceof Monster && !entity.isInvisible();
}

