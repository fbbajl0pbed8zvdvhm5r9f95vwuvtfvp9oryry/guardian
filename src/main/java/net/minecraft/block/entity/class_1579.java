package net.minecraft.block.entity;

import net.minecraft.entity.vehicle.SpawnerMinecartEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

class class_1579 extends SpawnerBlockEntityBehavior {
    class_1579(SpawnerMinecartEntity var1) {
        this.spawnerMinecart = var1;
    }

    @Override
    public void sendStatus(int var1) {
        this.spawnerMinecart.world.sendEntityStatus(this.spawnerMinecart, (byte)var1);
    }

    @Override
    public World getWorld() {
        return this.spawnerMinecart.world;
    }

    @Override
    public int getX() {
        return MathHelper.floor(this.spawnerMinecart.x);
    }

    @Override
    public int getY() {
        return MathHelper.floor(this.spawnerMinecart.y);
    }

    @Override
    public int getZ() {
        return MathHelper.floor(this.spawnerMinecart.z);
    }
}

