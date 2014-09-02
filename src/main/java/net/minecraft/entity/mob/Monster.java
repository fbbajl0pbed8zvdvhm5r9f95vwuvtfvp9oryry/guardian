package net.minecraft.entity.mob;

import com.google.common.base.Predicate;
import net.minecraft.class_4543;
import net.minecraft.class_4544;
import net.minecraft.entity.EntityCategoryProvider;

public interface Monster extends EntityCategoryProvider {
    Predicate MONSTER_PREDICATE = new class_4543();
    Predicate VISIBLE_MONSTER_PREDICATE = new class_4544();
}

