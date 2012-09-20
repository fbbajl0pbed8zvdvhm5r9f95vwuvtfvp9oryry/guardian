package net.minecraft.entity.mob.ambient;

import net.minecraft.entity.SpawnableEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.world.World;

public abstract class AmbientMobEntity extends MobEntity implements SpawnableEntity {
    public AmbientMobEntity(World var1) {
        super(var1);
    }
}

