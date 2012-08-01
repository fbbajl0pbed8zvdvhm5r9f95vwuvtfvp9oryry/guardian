package net.minecraft.entity.mob;

import net.minecraft.entity.EntityCategoryProvider;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

public abstract class WaterCreatureEntity extends PathAwareEntity implements EntityCategoryProvider {
    public WaterCreatureEntity(World var1) {
        super(var1);
    }

    @Override
    public boolean method_2607() {
        return true;
    }

    @Override
    public boolean canSpawn() {
        return this.world.hasEntityIn(this.boundingBox);
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 120;
    }

    @Override
    protected boolean canImmediatelyDespawn() {
        return true;
    }

    @Override
    protected int method_2585(PlayerEntity var1) {
        return 1 + this.world.random.nextInt(3);
    }
}

