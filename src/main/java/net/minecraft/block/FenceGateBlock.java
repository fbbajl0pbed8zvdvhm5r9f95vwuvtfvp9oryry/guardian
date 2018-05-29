package net.minecraft.block;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class FenceGateBlock extends HorizontalFacingBlock {
    public static final BooleanProperty OPEN = net.minecraft.state.property.Properties.OPEN;
    public static final BooleanProperty POWERED = net.minecraft.state.property.Properties.POWERED;
    public static final BooleanProperty IN_WALL = net.minecraft.state.property.Properties.IN_WALL;
    protected static final VoxelShape SHAPE_Z = VoxelShapes.block(0.0, 0.0, 0.375, 1.0, 1.0, 0.625);
    protected static final VoxelShape SHAPE_X = VoxelShapes.block(0.375, 0.0, 0.0, 0.625, 1.0, 1.0);
    protected static final VoxelShape IN_WALL_SHAPE_Z = VoxelShapes.block(0.0, 0.0, 0.375, 1.0, 0.8125, 0.625);
    protected static final VoxelShape IN_WALL_SHAPE_X = VoxelShapes.block(0.375, 0.0, 0.0, 0.625, 0.8125, 1.0);
    protected static final VoxelShape COLLISION_SHAPE_Z = VoxelShapes.block(0.0, 0.0, 0.375, 1.0, 1.5, 0.625);
    protected static final VoxelShape COLLISION_SHAPE_X = VoxelShapes.block(0.375, 0.0, 0.0, 0.625, 1.5, 1.0);
    protected static final VoxelShape OCCLUSION_SHAPE_Z = VoxelShapes.or(
        VoxelShapes.block(0.0, 0.3125, 0.4375, 0.125, 1.0, 0.5625), VoxelShapes.block(0.875, 0.3125, 0.4375, 1.0, 1.0, 0.5625)
    );
    protected static final VoxelShape OCCLUSION_SHAPE_X = VoxelShapes.or(
        VoxelShapes.block(0.4375, 0.3125, 0.0, 0.5625, 1.0, 0.125), VoxelShapes.block(0.4375, 0.3125, 0.875, 0.5625, 1.0, 1.0)
    );
    protected static final VoxelShape IN_WALL_OCCLUSION_SHAPE_Z = VoxelShapes.or(
        VoxelShapes.block(0.0, 0.125, 0.4375, 0.125, 0.8125, 0.5625), VoxelShapes.block(0.875, 0.125, 0.4375, 1.0, 0.8125, 0.5625)
    );
    protected static final VoxelShape IN_WALL_OCCLUSION_SHAPE_X = VoxelShapes.or(
        VoxelShapes.block(0.4375, 0.125, 0.0, 0.5625, 0.8125, 0.125), VoxelShapes.block(0.4375, 0.125, 0.875, 0.5625, 0.8125, 1.0)
    );

    public FenceGateBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(OPEN, false).set(POWERED, false).set(IN_WALL, false));
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        if (blockState.get(IN_WALL)) {
            return blockState.get(FACING).getAxis() == Direction.Axis.X ? IN_WALL_SHAPE_X : IN_WALL_SHAPE_Z;
        } else {
            return blockState.get(FACING).getAxis() == Direction.Axis.X ? SHAPE_X : SHAPE_Z;
        }
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        Direction.Axis axis = direction.getAxis();
        if (blockState.get(FACING).clockwiseY().getAxis() != axis) {
            return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
        }

        boolean bl = this.isWall(blockState2) || this.isWall(worldAccess.getBlockState(blockPos.offset(direction.getOpposite())));
        return blockState.set(IN_WALL, bl);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        if (blockState.get(OPEN)) {
            return VoxelShapes.empty();
        } else {
            return blockState.get(FACING).getAxis() == Direction.Axis.Z ? COLLISION_SHAPE_Z : COLLISION_SHAPE_X;
        }
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        if (blockState.get(IN_WALL)) {
            return blockState.get(FACING).getAxis() == Direction.Axis.X ? IN_WALL_OCCLUSION_SHAPE_X : IN_WALL_OCCLUSION_SHAPE_Z;
        } else {
            return blockState.get(FACING).getAxis() == Direction.Axis.X ? OCCLUSION_SHAPE_X : OCCLUSION_SHAPE_Z;
        }
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState.get(OPEN);
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        World world = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        boolean bl = world.hasNeighborSignal(blockPos);
        Direction direction = blockPlaceContext.getFacing();
        Direction.Axis axis = direction.getAxis();
        boolean bl2 = axis == Direction.Axis.Z && (this.isWall(world.getBlockState(blockPos.west())) || this.isWall(world.getBlockState(blockPos.east())))
            || axis == Direction.Axis.X && (this.isWall(world.getBlockState(blockPos.north())) || this.isWall(world.getBlockState(blockPos.south())));
        return this.defaultState().set(FACING, direction).set(OPEN, bl).set(POWERED, bl).set(IN_WALL, bl2);
    }

    private boolean isWall(BlockState blockState) {
        return blockState.getBlock() == Blocks.COBBLESTONE_WALL || blockState.getBlock() == Blocks.MOSSY_COBBLESTONE_WALL;
    }

    @Override
    public boolean use(
        BlockState blockState,
        World world,
        BlockPos blockPos,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (blockState.get(OPEN)) {
            blockState = blockState.set(OPEN, false);
            world.setBlockState(blockPos, blockState, 10);
        } else {
            Direction direction2 = playerEntity.getHorizontalFacing();
            if (blockState.get(FACING) == direction2.getOpposite()) {
                blockState = blockState.set(FACING, direction2);
            }

            blockState = blockState.set(OPEN, true);
            world.setBlockState(blockPos, blockState, 10);
        }

        world.doEvent(playerEntity, blockState.get(OPEN) ? 1008 : 1014, blockPos, 0);
        return true;
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!world.isClient) {
            boolean bl = world.hasNeighborSignal(blockPos);
            if (blockState.get(POWERED) != bl) {
                world.setBlockState(blockPos, blockState.set(POWERED, bl).set(OPEN, bl), 2);
                if (blockState.get(OPEN) != bl) {
                    world.doEvent(null, bl ? 1008 : 1014, blockPos, 0);
                }
            }
        }
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN, POWERED, IN_WALL);
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        if (direction != Direction.UP && direction != Direction.DOWN) {
            return blockState.get(FACING).getAxis() == direction.clockwiseY().getAxis() ? FaceShape.MIDDLE_POLE : FaceShape.UNDEFINED;
        } else {
            return FaceShape.UNDEFINED;
        }
    }
}

