package net.minecraft.block;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;

public class FloorSkullBlock extends BannerBlock {
    public static final IntegerProperty ROTATION = net.minecraft.state.property.Properties.ROTATION;
    protected static final VoxelShape SHAPE = Block.block(4.0, 0.0, 4.0, 12.0, 8.0, 12.0);

    protected FloorSkullBlock(FloorSkullBlock.Type type, Block.Properties properties) {
        super(type, properties);
        this.setDefaultState(this.stateDefinition.any().set(ROTATION, 0));
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return SHAPE;
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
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
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ROTATION);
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

