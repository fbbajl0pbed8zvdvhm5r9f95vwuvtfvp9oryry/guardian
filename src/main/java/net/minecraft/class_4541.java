package net.minecraft;

import net.minecraft.block.entity.SpawnerBlockEntityBehavior;
import net.minecraft.entity.vehicle.SpawnerMinecartEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

class class_4541 extends SpawnerBlockEntityBehavior {
    class_4541(SpawnerMinecartEntity var1) {
        this.field_6152 = var1;
    }

    @Override
    public void sendStatus(int var1) {
        this.field_6152.world.sendEntityStatus(this.field_6152, (byte)var1);
    }

    @Override
    public World getWorld() {
        return this.field_6152.world;
    }

    @Override
    public BlockPos getPos() {
        return new BlockPos(this.field_6152);
    }
}

