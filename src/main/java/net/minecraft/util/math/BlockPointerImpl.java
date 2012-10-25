package net.minecraft.util.math;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.world.World;

public class BlockPointerImpl implements BlockPointer {
    private final World world;
    private final int x;
    private final int y;
    private final int z;

    public BlockPointerImpl(World var1, int var2, int var3, int var4) {
        this.world = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
    }

    @Override
    public World getWorld() {
        return this.world;
    }

    @Override
    public double getX() {
        return this.x + 0.5;
    }

    @Override
    public double getY() {
        return this.y + 0.5;
    }

    @Override
    public double getZ() {
        return this.z + 0.5;
    }

    @Override
    public int getBlockX() {
        return this.x;
    }

    @Override
    public int getBlockY() {
        return this.y;
    }

    @Override
    public int getBlockZ() {
        return this.z;
    }

    @Override
    public int getBlockStateData() {
        return this.world.getBlockData(this.x, this.y, this.z);
    }

    @Override
    public BlockEntity getBlockEntity() {
        return this.world.getBlockEntity(this.x, this.y, this.z);
    }
}

