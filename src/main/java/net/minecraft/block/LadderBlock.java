package net.minecraft.block;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class LadderBlock extends Block {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    protected static final VoxelShape EAST_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 0.1875, 1.0, 1.0);
    protected static final VoxelShape WEST_SHAPE = VoxelShapes.block(0.8125, 0.0, 0.0, 1.0, 1.0, 1.0);
    protected static final VoxelShape SOUTH_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 1.0, 0.1875);
    protected static final VoxelShape NORTH_SHAPE = VoxelShapes.block(0.0, 0.0, 0.8125, 1.0, 1.0, 1.0);

    protected LadderBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        switch ((Direction)blockState.get(FACING)) {
            case NORTH:
                return NORTH_SHAPE;
            case SOUTH:
                return SOUTH_SHAPE;
            case WEST:
                return WEST_SHAPE;
            case EAST:
            default:
                return EAST_SHAPE;
        }
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    private boolean canAttach(WorldView worldView, BlockPos blockPos, Direction direction) {
        BlockState blockState = worldView.getBlockState(blockPos);
        boolean bl = isExceptionForAttachment(blockState.getBlock());
        return !bl && blockState.getFaceShape(worldView, blockPos, direction) == FaceShape.SOLID && !blockState.isSignalSource();
    }

    @Override
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        Direction direction = blockState.get(FACING);
        return this.canAttach(world, blockPos.offset(direction.getOpposite()), direction);
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        return direction.getOpposite() == blockState.get(FACING) && !blockState.getOutlineShape(world, blockPos) ? Blocks.AIR.defaultState() : blockState;
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        if (!blockPlaceContext.canReplace()) {
            BlockState blockState = blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos().offset(blockPlaceContext.getFace().getOpposite()));
            if (blockState.getBlock() == this && blockState.get(FACING) == blockPlaceContext.getFace()) {
                return null;
            }
        }

        BlockState blockState2 = this.defaultState();
        World world = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();

        for (Direction direction : blockPlaceContext.getNearestLookingDirections()) {
            if (direction.getAxis().isHorizontal()) {
                blockState2 = blockState2.set(FACING, direction.getOpposite());
                if (blockState2.getOutlineShape(world, blockPos)) {
                    return blockState2;
                }
            }
        }

        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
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
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

