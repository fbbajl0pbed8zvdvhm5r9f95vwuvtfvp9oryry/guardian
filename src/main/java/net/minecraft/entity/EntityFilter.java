package net.minecraft.entity;

public interface EntityFilter {
    EntityFilter ALIVE = new EntityFilter__6477643();

    boolean apply(Entity entity);
}

