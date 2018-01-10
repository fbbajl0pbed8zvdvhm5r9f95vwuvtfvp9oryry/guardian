package net.minecraft.block;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldView;

public class FloorSkullBlock extends SkullBlock {
    public static final IntegerProperty ROTATION = IntegerProperty.of("rotation", 0, 15);
    protected static final VoxelShape SHAPE = VoxelShapes.block(0.25, 0.0, 0.25, 0.75, 0.5, 0.75);

    protected FloorSkullBlock(FloorSkullBlock.Type type, Block.Properties properties) {
        super(type, properties);
        this.setDefaultState(this.stateDefinition.any().set(ROTATION, 0));
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return VoxelShapes.empty();
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(ROTATION, MathHelper.floor(blockPlaceContext.getRotation() * 16.0F / 360.0F + 0.5) & 15);
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(ROTATION, blockRotation.apply(blockState.get(ROTATION), 16));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.set(ROTATION, blockMirror.apply(blockState.get(ROTATION), 16));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, ROTATION);
    }

    public interface Type {
    }

    public enum Types implements FloorSkullBlock.Type {
        SKELETON,
        WITHER_SKELETON,
        PLAYER,
        ZOMBIE,
        CREEPER,
        DRAGON;
    }
}

