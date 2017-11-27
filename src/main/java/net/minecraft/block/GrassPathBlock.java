package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class GrassPathBlock extends Block {
    protected static final VoxelShape SHAPE = FarmlandBlock.SHAPE;

    protected GrassPathBlock() {
        super(Material.DIRT);
        this.setOpacity(255);
        this.useNeighborLight = true;
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return !this.defaultState().getOutlineShape(blockPlaceContext.getWorld(), blockPlaceContext.getPos())
            ? Block.pushEntitiesUp(this.defaultState(), Blocks.DIRT.defaultState(), blockPlaceContext.getWorld(), blockPlaceContext.getPos())
            : super.getPlacementState(blockPlaceContext);
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        return direction == Direction.UP && !blockState.getOutlineShape(world, blockPos)
            ? Block.pushEntitiesUp(blockState, Blocks.DIRT.defaultState(), world, blockPos)
            : super.updateShape(blockState, direction, blockState2, world, blockPos, blockPos2);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        BlockState blockState2 = world.getBlockState(blockPos.up());
        return !blockState2.getMaterial().isSolid() || blockState2.getBlock() instanceof FenceGateBlock;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public Item getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Item.byBlock(Blocks.DIRT);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? FaceShape.SOLID : FaceShape.UNDEFINED;
    }
}

