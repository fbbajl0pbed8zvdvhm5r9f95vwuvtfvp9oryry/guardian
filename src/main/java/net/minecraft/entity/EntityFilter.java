package net.minecraft.entity;

public interface EntityFilter {
    EntityFilter ALIVE = new EntityFilter__89549832();

    boolean apply(Entity entity);
}

