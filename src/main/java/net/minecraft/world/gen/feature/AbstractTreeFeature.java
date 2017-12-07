package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.tag.BlockTags;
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
            || BlockTags.LOGS.contains(block)
            || BlockTags.SAPLINGS.contains(block)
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

