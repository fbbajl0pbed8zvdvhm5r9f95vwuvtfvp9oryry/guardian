package net.minecraft.entity.mob.water;

import net.minecraft.entity.SpawnableEntity;
import net.minecraft.entity.mob.PathFinderMobEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.world.World;

public abstract class WaterMobEntity extends PathFinderMobEntity implements SpawnableEntity {
    public WaterMobEntity(World var1) {
        super(var1);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean canSpawn() {
        return this.world.isUnobstructed(this.shape);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 120;
    }

    @Override
    protected boolean canDespawn() {
        return true;
    }

    @Override
    protected int getXpDrop(PlayerEntity var1) {
        return 1 + this.world.random.nextInt(3);
    }
}

