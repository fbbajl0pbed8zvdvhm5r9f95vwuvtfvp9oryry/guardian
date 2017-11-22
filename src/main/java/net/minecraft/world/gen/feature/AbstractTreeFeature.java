package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class AbstractTreeFeature extends Feature {
    public AbstractTreeFeature(boolean bl) {
        super(bl);
    }

    protected boolean canReplace(Block block) {
        BlockState blockState = block.defaultState();
        Material material = blockState.getMaterial();
        return blockState.isAir()
            || material == Material.LEAVES
            || block == Blocks.GRASS_BLOCK
            || Block.isDirt(block)
            || block == Blocks.OAK_WOOD
            || block == Blocks.SPRUCE_WOOD
            || block == Blocks.BIRCH_WOOD
            || block == Blocks.JUNGLE_WOOD
            || block == Blocks.ACACIA_WOOD
            || block == Blocks.DARK_OAK_WOOD
            || block == Blocks.OAK_LOG
            || block == Blocks.SPRUCE_LOG
            || block == Blocks.BIRCH_LOG
            || block == Blocks.JUNGLE_LOG
            || block == Blocks.ACACIA_LOG
            || block == Blocks.DARK_OAK_LOG
            || block == Blocks.OAK_SAPLING
            || block == Blocks.POTTED_CORNFLOWER
            || block == Blocks.BIRCH_SAPLING
            || block == Blocks.JUNGLE_SAPLING
            || block == Blocks.ACACIA_SAPLING
            || block == Blocks.DARK_OAK_SAPLING
            || block == Blocks.VINE;
    }

    public void placeSoil(World world, Random random, BlockPos blockPos) {
    }

    protected void placeDirt(World world, BlockPos blockPos) {
        if (!Block.isDirt(world.getBlockState(blockPos).getBlock())) {
            this.setBlockState(world, blockPos, Blocks.DIRT.defaultState());
        }
    }
}

