package net.minecraft.entity.predicate;

import net.minecraft.entity.Entity;

public interface EntityPredicate {
    EntityPredicate VALID_ENTITY = new ValidEntityPredicate();
    EntityPredicate VALID_INVENTORIES = new InventoryEntityPredicate();

    boolean test(Entity entity);
}

