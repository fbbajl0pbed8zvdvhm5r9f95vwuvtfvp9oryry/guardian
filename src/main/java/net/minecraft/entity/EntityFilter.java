package net.minecraft.entity;

public interface EntityFilter {
    EntityFilter ALIVE = new EntityFilter__89549832();
    EntityFilter INVENTORY = new EntityFilter__95160114();

    boolean apply(Entity entity);
}

