package net.minecraft.entity.global;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.world.World;

public abstract class GlobalEntity extends Entity {
    public GlobalEntity(EntityType<?> entityType, World world) {
        super(entityType, world);
    }
}

