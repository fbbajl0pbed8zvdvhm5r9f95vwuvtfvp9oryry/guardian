package net.minecraft.entity;

public interface EntityFilter {
    EntityFilter ALIVE = new EntityFilter__6477643();
    EntityFilter NOT_RIDING = new EntityFilter__4665214();
    EntityFilter INVENTORY = new EntityFilter__5788449();

    boolean apply(Entity entity);
}

