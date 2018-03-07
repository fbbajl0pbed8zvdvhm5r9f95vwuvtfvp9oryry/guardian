package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class CoralBlock extends Block {
    private final Block deadBlock;

    public CoralBlock(Block block, Block.Properties properties) {
        super(properties);
        this.deadBlock = block;
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.canSurvive(blockPlaceContext.getWorld(), blockPlaceContext.getPos()) ? this.defaultState() : this.deadBlock.defaultState();
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        BlockState blockState2 = this.canSurvive(world, blockPos) ? this.defaultState() : this.deadBlock.defaultState();
        if (blockState2 != blockState) {
            world.setBlockState(blockPos, blockState2, 2);
        }

        super.neighborChanged(blockState, world, blockPos, block, blockPos2);
    }

    private boolean canSurvive(World world, BlockPos blockPos) {
        for (Direction direction : Direction.values()) {
            BlockState blockState = world.getBlockState(blockPos.offset(direction));
            if (blockState.is(BlockTags.WATERLOGGED) || blockState.getMaterial() == Material.WATER) {
                return true;
            }
        }

        return false;
    }
}

