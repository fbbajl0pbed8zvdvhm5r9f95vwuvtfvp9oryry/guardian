package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemLike;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class GrassPathBlock extends Block {
    protected static final VoxelShape SHAPE = FarmlandBlock.SHAPE;

    protected GrassPathBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public int getOpacity(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockView.getMaxLight();
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return !this.defaultState().canSurvive(blockPlaceContext.getWorld(), blockPlaceContext.getPos())
            ? Block.pushEntitiesUp(this.defaultState(), Blocks.DIRT.defaultState(), blockPlaceContext.getWorld(), blockPlaceContext.getPos())
            : super.getPlacementState(blockPlaceContext);
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (direction == Direction.UP && !blockState.canSurvive(worldAccess, blockPos)) {
            worldAccess.getBlockTicks().scheduleTick(blockPos, this, 1);
        }

        return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        FarmlandBlock.setDirt(blockState, world, blockPos);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockState blockState2 = worldView.getBlockState(blockPos.up());
        return !blockState2.getMaterial().isSolid() || blockState2.getBlock() instanceof FenceGateBlock;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Blocks.DIRT;
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? FaceShape.SOLID : FaceShape.UNDEFINED;
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }
}

