package net.minecraft.entity;

import com.google.common.base.Predicate;

public final class EntityFilter {
    public static final Predicate ALIVE = new EntityFilter__89549832();
    public static final Predicate NOT_RIDING = new EntityFilter__07897395();
    public static final Predicate INVENTORY = new EntityFilter__95160114();
    public static final Predicate NOT_SPECTATOR = new EntityFilter__11017073();
}

