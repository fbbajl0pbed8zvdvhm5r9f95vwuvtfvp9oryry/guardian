package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class LadderBlock extends Block {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    protected static final Box EAST_SHAPE = new Box(0.0, 0.0, 0.0, 0.1875, 1.0, 1.0);
    protected static final Box WEST_SHAPE = new Box(0.8125, 0.0, 0.0, 1.0, 1.0, 1.0);
    protected static final Box SOUTH_SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 1.0, 0.1875);
    protected static final Box NORTH_SHAPE = new Box(0.0, 0.0, 0.8125, 1.0, 1.0, 1.0);

    protected LadderBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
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

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos, Direction direction) {
        if (this.canAttach(world, blockPos.west(), direction)) {
            return true;
        } else if (this.canAttach(world, blockPos.east(), direction)) {
            return true;
        } else {
            return this.canAttach(world, blockPos.north(), direction) ? true : this.canAttach(world, blockPos.south(), direction);
        }
    }

    private boolean canAttach(World world, BlockPos blockPos, Direction direction) {
        BlockState blockState = world.getBlockState(blockPos);
        boolean bl = isExceptionForAttachment(blockState.getBlock());
        return !bl && blockState.getFaceShape(world, blockPos, direction) == FaceShape.SOLID && !blockState.isSignalSource();
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        if (direction.getAxis().isHorizontal() && this.canSurvive(world, blockPos, direction)) {
            return this.defaultState().set(FACING, direction);
        }

        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
            if (this.canSurvive(world, blockPos, direction2)) {
                return this.defaultState().set(FACING, direction2);
            }
        }

        return this.defaultState();
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        Direction direction = blockState.get(FACING);
        if (!this.canSurvive(world, blockPos, direction)) {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);
        }

        super.neighborChanged(blockState, world, blockPos, block, blockPos2);
    }

    protected boolean canSurvive(World world, BlockPos blockPos, Direction direction) {
        BlockPos blockPos2 = blockPos.offset(direction.getOpposite());
        BlockState blockState = world.getBlockState(blockPos2);
        return blockState.getFaceShape(world, blockPos2, direction) == FaceShape.SOLID && !blockState.isSignalSource();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        Direction direction = Direction.byId(i);
        if (direction.getAxis() == Direction.Axis.Y) {
            direction = Direction.NORTH;
        }

        return this.defaultState().set(FACING, direction);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(FACING).getId();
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

