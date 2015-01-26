package net.minecraft.util.math;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.world.World;

public class BlockPointerImpl implements BlockPointer {
    private final World world;
    private final BlockPos pos;

    public BlockPointerImpl(World world, BlockPos blockPos) {
        this.world = world;
        this.pos = blockPos;
    }

    @Override
    public World getWorld() {
        return this.world;
    }

    @Override
    public double getX() {
        return this.pos.getX() + 0.5;
    }

    @Override
    public double getY() {
        return this.pos.getY() + 0.5;
    }

    @Override
    public double getZ() {
        return this.pos.getZ() + 0.5;
    }

    @Override
    public BlockPos getBlockPos() {
        return this.pos;
    }

    @Override
    public Block method_21796() {
        return this.world.getBlockState(this.pos).getBlock();
    }

    @Override
    public int getBlockStateData() {
        BlockState blockState = this.world.getBlockState(this.pos);
        return blockState.getBlock().getData(blockState);
    }

    @Override
    public <T extends BlockEntity> T getBlockEntity() {
        return (T)this.world.getBlockEntity(this.pos);
    }
}

