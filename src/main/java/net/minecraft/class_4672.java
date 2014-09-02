package net.minecraft;

import net.minecraft.block.Blocks;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.SpawnerBlockEntityBehavior;
import net.minecraft.block.entity.SpawnerBlockEntityBehaviorEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

class class_4672 extends SpawnerBlockEntityBehavior {
    class_4672(MobSpawnerBlockEntity var1) {
        this.field_5664 = var1;
    }

    @Override
    public void sendStatus(int var1) {
        this.field_5664.world.addBlockAction(this.field_5664.pos, Blocks.SPAWNER, var1, 0);
    }

    @Override
    public World getWorld() {
        return this.field_5664.world;
    }

    @Override
    public BlockPos getPos() {
        return this.field_5664.pos;
    }

    @Override
    public void setSpawnData(SpawnerBlockEntityBehaviorEntry var1) {
        super.setSpawnData(var1);
        if (this.getWorld() != null) {
            this.getWorld().onBlockUpdate(this.field_5664.pos);
        }
    }
}

