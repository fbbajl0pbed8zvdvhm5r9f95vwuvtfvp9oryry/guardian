package net.minecraft.block.entity;

import net.minecraft.block.Block;
import net.minecraft.world.World;

class class_1464 extends SpawnerBlockEntityBehavior {
    class_1464(MobSpawnerBlockEntity var1) {
        this.mobSpawner = var1;
    }

    @Override
    public void sendStatus(int var1) {
        this.mobSpawner.world.method_3654(this.mobSpawner.x, this.mobSpawner.y, this.mobSpawner.z, Block.SPAWNER.id, var1, 0);
    }

    @Override
    public World getWorld() {
        return this.mobSpawner.world;
    }

    @Override
    public int getX() {
        return this.mobSpawner.x;
    }

    @Override
    public int getY() {
        return this.mobSpawner.y;
    }

    @Override
    public int getZ() {
        return this.mobSpawner.z;
    }

    @Override
    public void setSpawnData(SpawnerBlockEntityBehaviorEntry var1) {
        super.setSpawnData(var1);
        if (this.getWorld() != null) {
            this.getWorld().method_3709(this.mobSpawner.x, this.mobSpawner.y, this.mobSpawner.z);
        }
    }
}

