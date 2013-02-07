package net.minecraft.entity.vehicle;

import net.minecraft.block.spawner.MobSpawner;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

class SpawnerMinecartEntity__80231397 extends MobSpawner {
    SpawnerMinecartEntity__80231397(SpawnerMinecartEntity var1) {
        this.anonSpawnerCart = var1;
    }

    @Override
    public void broacastEvent(int var1) {
        this.anonSpawnerCart.world.doEntityEvent(this.anonSpawnerCart, (byte)var1);
    }

    @Override
    public World getWorld() {
        return this.anonSpawnerCart.world;
    }

    @Override
    public int getX() {
        return MathHelper.floor(this.anonSpawnerCart.x);
    }

    @Override
    public int getY() {
        return MathHelper.floor(this.anonSpawnerCart.y);
    }

    @Override
    public int getZ() {
        return MathHelper.floor(this.anonSpawnerCart.z);
    }
}

