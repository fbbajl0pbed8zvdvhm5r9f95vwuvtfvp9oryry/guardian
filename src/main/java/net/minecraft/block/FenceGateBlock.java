package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FenceGateBlock extends HorizontalFacingBlock {
    public static final BooleanProperty OPEN = BooleanProperty.of("open");
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final BooleanProperty IN_WALL = BooleanProperty.of("in_wall");
    protected static final VoxelShape SHAPE_Z = VoxelShapes.block(0.0, 0.0, 0.375, 1.0, 1.0, 0.625);
    protected static final VoxelShape SHAPE_X = VoxelShapes.block(0.375, 0.0, 0.0, 0.625, 1.0, 1.0);
    protected static final VoxelShape IN_WALL_SHAPE_Z = VoxelShapes.block(0.0, 0.0, 0.375, 1.0, 0.8125, 0.625);
    protected static final VoxelShape IN_WALL_SHAPE_X = VoxelShapes.block(0.375, 0.0, 0.0, 0.625, 0.8125, 1.0);
    protected static final VoxelShape COLLISION_SHAPE_Z = VoxelShapes.block(0.0, 0.0, 0.375, 1.0, 1.5, 0.625);
    protected static final VoxelShape COLLISION_SHAPE_X = VoxelShapes.block(0.375, 0.0, 0.0, 0.625, 1.5, 1.0);

    public FenceGateBlock(MapColor mapColor) {
        super(Material.WOOD, mapColor);
        this.setDefaultState(this.stateDefinition.any().set(OPEN, false).set(POWERED, false).set(IN_WALL, false));
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        if (blockState.get(IN_WALL)) {
            return blockState.get(FACING).getAxis() == Direction.Axis.X ? IN_WALL_SHAPE_X : IN_WALL_SHAPE_Z;
        } else {
            return blockState.get(FACING).getAxis() == Direction.Axis.X ? SHAPE_X : SHAPE_Z;
        }
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        Direction.Axis axis = direction.getAxis();
        if (blockState.get(FACING).clockwiseY().getAxis() != axis) {
            return blockState;
        }

        boolean bl = this.isWall(blockState2) || this.isWall(world.getBlockState(blockPos.offset(direction.getOpposite())));
        return blockState.set(IN_WALL, bl);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        if (blockState.get(OPEN)) {
            return VoxelShapes.empty();
        } else {
            return blockState.get(FACING).getAxis() == Direction.Axis.Z ? COLLISION_SHAPE_Z : COLLISION_SHAPE_X;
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
    public boolean canWalkThrough(BlockState blockState, WorldView worldView, BlockPos blockPos) {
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
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, OPEN, POWERED, IN_WALL);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        if (direction != Direction.UP && direction != Direction.DOWN) {
            return blockState.get(FACING).getAxis() == direction.clockwiseY().getAxis() ? FaceShape.MIDDLE_POLE : FaceShape.UNDEFINED;
        } else {
            return FaceShape.UNDEFINED;
        }
    }
}

