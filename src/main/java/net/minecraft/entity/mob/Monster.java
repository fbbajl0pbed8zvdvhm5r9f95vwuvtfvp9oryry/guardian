package net.minecraft.entity.mob;

import net.minecraft.entity.EntityCategoryProvider;
import net.minecraft.entity.predicate.EntityPredicate;
import net.minecraft.entity.predicate.MonsterEntityPredicate;

public interface Monster extends EntityCategoryProvider {
    EntityPredicate field_5388 = new MonsterEntityPredicate();
}

