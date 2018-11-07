package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LecternBlockEntity;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.unmapped.C_2273071;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;

public class LecternBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final VoxelShape f_1432649 = Block.block(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);
    public static final VoxelShape f_3448513 = Block.block(4.0, 2.0, 4.0, 12.0, 14.0, 12.0);
    public static final VoxelShape f_4354320 = VoxelShapes.or(f_1432649, f_3448513);

    protected LecternBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(FACING, blockPlaceContext.getFacing().getOpposite());
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_2273071 c_2273071) {
        return f_4354320;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return f_4354320;
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return new LecternBlockEntity();
    }
}

