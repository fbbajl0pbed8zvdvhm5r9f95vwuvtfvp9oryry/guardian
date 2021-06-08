package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DeadBushBlock extends BushBlock {
    protected static final float AABB_OFFSET = 6.0F;
    protected static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 13.0, 14.0);

    protected DeadBushBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(Blocks.SAND)
            || state.is(Blocks.RED_SAND)
            || state.is(Blocks.TERRACOTTA)
            || state.is(Blocks.WHITE_TERRACOTTA)
            || state.is(Blocks.ORANGE_TERRACOTTA)
            || state.is(Blocks.MAGENTA_TERRACOTTA)
            || state.is(Blocks.LIGHT_BLUE_TERRACOTTA)
            || state.is(Blocks.YELLOW_TERRACOTTA)
            || state.is(Blocks.LIME_TERRACOTTA)
            || state.is(Blocks.PINK_TERRACOTTA)
            || state.is(Blocks.GRAY_TERRACOTTA)
            || state.is(Blocks.LIGHT_GRAY_TERRACOTTA)
            || state.is(Blocks.CYAN_TERRACOTTA)
            || state.is(Blocks.PURPLE_TERRACOTTA)
            || state.is(Blocks.BLUE_TERRACOTTA)
            || state.is(Blocks.BROWN_TERRACOTTA)
            || state.is(Blocks.GREEN_TERRACOTTA)
            || state.is(Blocks.RED_TERRACOTTA)
            || state.is(Blocks.BLACK_TERRACOTTA)
            || state.is(BlockTags.DIRT);
    }
}

