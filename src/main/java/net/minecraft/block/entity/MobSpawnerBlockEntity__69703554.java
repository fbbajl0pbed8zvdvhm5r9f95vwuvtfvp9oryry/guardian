package net.minecraft.block.entity;

import net.minecraft.block.Block;
import net.minecraft.block.spawner.MobSpawner;
import net.minecraft.block.spawner.MobSpawner__Entry;
import net.minecraft.world.World;

class MobSpawnerBlockEntity__69703554 extends MobSpawner {
    MobSpawnerBlockEntity__69703554(MobSpawnerBlockEntity var1) {
        this.anonMobSpawner = var1;
    }

    @Override
    public void broacastEvent(int var1) {
        this.anonMobSpawner.world.addBlockEvent(this.anonMobSpawner.x, this.anonMobSpawner.y, this.anonMobSpawner.z, Block.MOB_SPAWNER.id, var1, 0);
    }

    @Override
    public World getWorld() {
        return this.anonMobSpawner.world;
    }

    @Override
    public int getX() {
        return this.anonMobSpawner.x;
    }

    @Override
    public int getY() {
        return this.anonMobSpawner.y;
    }

    @Override
    public int getZ() {
        return this.anonMobSpawner.z;
    }

    @Override
    public void setNextEntry(MobSpawner__Entry var1) {
        super.setNextEntry(var1);
        if (this.getWorld() != null) {
            this.getWorld().notifyBlockChanged(this.anonMobSpawner.x, this.anonMobSpawner.y, this.anonMobSpawner.z);
        }
    }
}

