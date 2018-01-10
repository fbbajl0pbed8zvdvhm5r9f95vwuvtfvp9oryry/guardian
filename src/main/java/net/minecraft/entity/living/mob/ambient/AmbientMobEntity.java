package net.minecraft.entity.living.mob.ambient;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnableEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public abstract class AmbientMobEntity extends MobEntity implements SpawnableEntity {
    protected AmbientMobEntity(EntityType<?> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public boolean isTameable(PlayerEntity playerEntity) {
        return false;
    }
}

