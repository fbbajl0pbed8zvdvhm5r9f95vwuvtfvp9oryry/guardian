package net.minecraft.world.gen.feature;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.Configuration;

public abstract class AbstractTreeFeature<T extends Configuration> extends Feature<T> {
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
            || block.is(BlockTags.LOGS)
            || block.is(BlockTags.SAPLINGS)
            || block == Blocks.VINE;
    }

    protected void placeDirt(WorldAccess worldAccess, BlockPos blockPos) {
        if (!Block.isDirt(worldAccess.getBlockState(blockPos).getBlock())) {
            this.setBlockState(worldAccess, blockPos, Blocks.DIRT.defaultState());
        }
    }
}

