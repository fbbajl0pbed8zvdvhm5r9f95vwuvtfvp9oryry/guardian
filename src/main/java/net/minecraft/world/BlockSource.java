package net.minecraft.world;

import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;

public class BlockSource implements IBlockSource {
    private final World world;
    private final BlockPos pos;

    public BlockSource(World var1, BlockPos var2) {
        this.world = var1;
        this.pos = var2;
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
    public BlockPos getPos() {
        return this.pos;
    }

    @Override
    public Block getBlock() {
        return this.world.getBlockState(this.pos).getBlock();
    }

    @Override
    public int getBlockMetadata() {
        BlockState var1 = this.world.getBlockState(this.pos);
        return var1.getBlock().getMetadataFromState(var1);
    }

    @Override
    public BlockEntity getBlockEntity() {
        return this.world.getBlockEntity(this.pos);
    }
}

