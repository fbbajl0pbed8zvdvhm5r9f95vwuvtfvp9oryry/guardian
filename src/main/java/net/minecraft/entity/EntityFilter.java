package net.minecraft.entity;

public interface EntityFilter {
    EntityFilter ALIVE = new EntityFilter__89549832();
    EntityFilter NOT_RIDING = new EntityFilter__07897395();
    EntityFilter INVENTORY = new EntityFilter__95160114();
    EntityFilter NOT_SPECTATOR = new EntityFilter__11017073();
    EntityFilter ALWAYS = new EntityFilter__29070181();

    boolean apply(Entity entity);
}

