package net.minecraft.entity.living.mob.monster;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnableEntity;

public interface Monster extends SpawnableEntity {
    Predicate<Entity> FILTER = new Predicate<Entity>() {
        public boolean test(@Nullable Entity entity) {
            return entity instanceof Monster;
        }
    };
    Predicate<Entity> VISIBLE_MONSTER_FILTER = new Predicate<Entity>() {
        public boolean test(@Nullable Entity entity) {
            return entity instanceof Monster && !entity.isInvisible();
        }
    };
}

