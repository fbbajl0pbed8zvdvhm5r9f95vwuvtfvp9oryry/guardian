package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemLike;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class PodzolBlock extends Block {
    public static final BooleanProperty SNOWY = net.minecraft.state.property.Properties.SNOWY;

    protected PodzolBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(SNOWY, false));
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (direction != Direction.UP) {
            return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
        }

        Block block = blockState2.getBlock();
        return blockState.set(SNOWY, block == Blocks.SNOW || block == Blocks.SNOW_LAYER);
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        Block block = blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos().up()).getBlock();
        return this.defaultState().set(SNOWY, block == Blocks.SNOW || block == Blocks.SNOW_LAYER);
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SNOWY);
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Blocks.DIRT;
    }
}

