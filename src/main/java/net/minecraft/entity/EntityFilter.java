package net.minecraft.entity;

import com.google.common.base.Predicate;

public final class EntityFilter {
    public static final Predicate ALIVE = new EntityFilter__6477643();
    public static final Predicate NOT_RIDING = new EntityFilter__4665214();
    public static final Predicate INVENTORY = new EntityFilter__5788449();
    public static final Predicate NOT_SPECTATOR = new EntityFilter__6603775();
}

