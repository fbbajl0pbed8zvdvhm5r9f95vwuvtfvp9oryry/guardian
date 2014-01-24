package net.minecraft.entity;

final class EntityFilter__07897395 implements EntityFilter {
    @Override
    public boolean apply(Entity var1) {
        return var1.isAlive() && var1.rider == null && var1.vehicle == null;
    }
}

