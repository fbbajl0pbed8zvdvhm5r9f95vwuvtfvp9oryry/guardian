package net.minecraft.block;

import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.EntityContext;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.CollisionView;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;

public class VineBlock extends Block {
    public static final BooleanProperty UP = ConnectingBlock.UP;
    public static final BooleanProperty NORTH = ConnectingBlock.NORTH;
    public static final BooleanProperty EAST = ConnectingBlock.EAST;
    public static final BooleanProperty SOUTH = ConnectingBlock.SOUTH;
    public static final BooleanProperty WEST = ConnectingBlock.WEST;
    public static final Map<Direction, BooleanProperty> FACING_PROPERTIES = ConnectingBlock.FACING_PROPERTIES
        .entrySet()
        .stream()
        .filter(entry -> entry.getKey() != Direction.DOWN)
        .collect(Util.toMap());
    protected static final VoxelShape UP_SHAPE = Block.createCuboidShape(0.0, 15.0, 0.0, 16.0, 16.0, 16.0);
    protected static final VoxelShape WEST_SHAPE = Block.createCuboidShape(0.0, 0.0, 0.0, 1.0, 16.0, 16.0);
    protected static final VoxelShape EAST_SHAPE = Block.createCuboidShape(15.0, 0.0, 0.0, 16.0, 16.0, 16.0);
    protected static final VoxelShape NORTH_SHAPE = Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 16.0, 1.0);
    protected static final VoxelShape SOUTH_SHAPE = Block.createCuboidShape(0.0, 0.0, 15.0, 16.0, 16.0, 16.0);

    public VineBlock(Block.Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(UP, false).with(NORTH, false).with(EAST, false).with(SOUTH, false).with(WEST, false));
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView view, BlockPos pos, EntityContext context) {
        VoxelShape voxelShape = VoxelShapes.empty();
        if (state.get(UP)) {
            voxelShape = VoxelShapes.union(voxelShape, UP_SHAPE);
        }

        if (state.get(NORTH)) {
            voxelShape = VoxelShapes.union(voxelShape, NORTH_SHAPE);
        }

        if (state.get(EAST)) {
            voxelShape = VoxelShapes.union(voxelShape, EAST_SHAPE);
        }

        if (state.get(SOUTH)) {
            voxelShape = VoxelShapes.union(voxelShape, SOUTH_SHAPE);
        }

        if (state.get(WEST)) {
            voxelShape = VoxelShapes.union(voxelShape, WEST_SHAPE);
        }

        return voxelShape;
    }

    @Override
    public boolean canPlaceAt(BlockState state, CollisionView world, BlockPos pos) {
        return this.hasAdjacentBlocks(this.getPlacementShape(state, world, pos));
    }

    private boolean hasAdjacentBlocks(BlockState state) {
        return this.getAdjacentBlockCount(state) > 0;
    }

    private int getAdjacentBlockCount(BlockState state) {
        int i = 0;

        for (BooleanProperty booleanProperty : FACING_PROPERTIES.values()) {
            if (state.get(booleanProperty)) {
                i++;
            }
        }

        return i;
    }

    private boolean shouldHaveSide(BlockView world, BlockPos pos, Direction side) {
        if (side == Direction.DOWN) {
            return false;
        }

        BlockPos blockPos = pos.offset(side);
        if (shouldConnectTo(world, blockPos, side)) {
            return true;
        }

        if (side.getAxis() == Direction.Axis.Y) {
            return false;
        }

        BooleanProperty booleanProperty = FACING_PROPERTIES.get(side);
        BlockState blockState = world.getBlockState(pos.up());
        return blockState.getBlock() == this && blockState.get(booleanProperty);
    }

    public static boolean shouldConnectTo(BlockView world, BlockPos pos, Direction direction) {
        BlockState blockState = world.getBlockState(pos);
        return Block.isFaceFullSquare(blockState.getCollisionShape(world, pos), direction.getOpposite());
    }

    private BlockState getPlacementShape(BlockState state, BlockView world, BlockPos pos) {
        BlockPos blockPos = pos.up();
        if (state.get(UP)) {
            state = state.with(UP, shouldConnectTo(world, blockPos, Direction.DOWN));
        }

        BlockState blockState = null;

        for (Direction direction : Direction.Type.HORIZONTAL) {
            BooleanProperty booleanProperty = getFacingProperty(direction);
            if (state.get(booleanProperty)) {
                boolean bl = this.shouldHaveSide(world, pos, direction);
                if (!bl) {
                    if (blockState == null) {
                        blockState = world.getBlockState(blockPos);
                    }

                    bl = blockState.getBlock() == this && blockState.get(booleanProperty);
                }

                state = state.with(booleanProperty, bl);
            }
        }

        return state;
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction facing, BlockState neighborState, IWorld world, BlockPos pos, BlockPos neighborPos) {
        if (facing == Direction.DOWN) {
            return super.getStateForNeighborUpdate(state, facing, neighborState, world, pos, neighborPos);
        }

        BlockState blockState = this.getPlacementShape(state, world, pos);
        return !this.hasAdjacentBlocks(blockState) ? Blocks.AIR.getDefaultState() : blockState;
    }

    @Override
    public void onScheduledTick(BlockState state, World world, BlockPos pos, Random random) {
        if (!world.isClient) {
            BlockState blockState = this.getPlacementShape(state, world, pos);
            if (blockState != state) {
                if (this.hasAdjacentBlocks(blockState)) {
                    world.setBlockState(pos, blockState, 2);
                } else {
                    dropStacks(state, world, pos);
                    world.removeBlock(pos, false);
                }
            } else if (world.random.nextInt(4) == 0) {
                Direction direction = Direction.random(random);
                BlockPos blockPos = pos.up();
                if (direction.getAxis().isHorizontal() && !state.get(getFacingProperty(direction))) {
                    if (this.canGrowAt(world, pos)) {
                        BlockPos blockPos2 = pos.offset(direction);
                        BlockState blockState2 = world.getBlockState(blockPos2);
                        if (blockState2.isAir()) {
                            Direction direction2 = direction.rotateYClockwise();
                            Direction direction3 = direction.rotateYCounterclockwise();
                            boolean bl = state.get(getFacingProperty(direction2));
                            boolean bl2 = state.get(getFacingProperty(direction3));
                            BlockPos blockPos3 = blockPos2.offset(direction2);
                            BlockPos blockPos4 = blockPos2.offset(direction3);
                            if (bl && shouldConnectTo(world, blockPos3, direction2)) {
                                world.setBlockState(blockPos2, this.getDefaultState().with(getFacingProperty(direction2), true), 2);
                            } else if (bl2 && shouldConnectTo(world, blockPos4, direction3)) {
                                world.setBlockState(blockPos2, this.getDefaultState().with(getFacingProperty(direction3), true), 2);
                            } else {
                                Direction direction4 = direction.getOpposite();
                                if (bl && world.isAir(blockPos3) && shouldConnectTo(world, pos.offset(direction2), direction4)) {
                                    world.setBlockState(blockPos3, this.getDefaultState().with(getFacingProperty(direction4), true), 2);
                                } else if (bl2 && world.isAir(blockPos4) && shouldConnectTo(world, pos.offset(direction3), direction4)) {
                                    world.setBlockState(blockPos4, this.getDefaultState().with(getFacingProperty(direction4), true), 2);
                                } else if (world.random.nextFloat() < 0.05 && shouldConnectTo(world, blockPos2.up(), Direction.UP)) {
                                    world.setBlockState(blockPos2, this.getDefaultState().with(UP, true), 2);
                                }
                            }
                        } else if (shouldConnectTo(world, blockPos2, direction)) {
                            world.setBlockState(pos, state.with(getFacingProperty(direction), true), 2);
                        }
                    }
                } else {
                    if (direction == Direction.UP && pos.getY() < 255) {
                        if (this.shouldHaveSide(world, pos, direction)) {
                            world.setBlockState(pos, state.with(UP, true), 2);
                            return;
                        }

                        if (world.isAir(blockPos)) {
                            if (!this.canGrowAt(world, pos)) {
                                return;
                            }

                            BlockState blockState3 = state;

                            for (Direction direction5 : Direction.Type.HORIZONTAL) {
                                if (random.nextBoolean() || !shouldConnectTo(world, blockPos.offset(direction5), Direction.UP)) {
                                    blockState3 = blockState3.with(getFacingProperty(direction5), false);
                                }
                            }

                            if (this.hasHorizontalSide(blockState3)) {
                                world.setBlockState(blockPos, blockState3, 2);
                            }

                            return;
                        }
                    }

                    if (pos.getY() > 0) {
                        BlockPos blockPos5 = pos.down();
                        BlockState blockState4 = world.getBlockState(blockPos5);
                        if (blockState4.isAir() || blockState4.getBlock() == this) {
                            BlockState blockState5 = blockState4.isAir() ? this.getDefaultState() : blockState4;
                            BlockState blockState6 = this.getGrownState(state, blockState5, random);
                            if (blockState5 != blockState6 && this.hasHorizontalSide(blockState6)) {
                                world.setBlockState(blockPos5, blockState6, 2);
                            }
                        }
                    }
                }
            }
        }
    }

    private BlockState getGrownState(BlockState above, BlockState state, Random random) {
        for (Direction direction : Direction.Type.HORIZONTAL) {
            if (random.nextBoolean()) {
                BooleanProperty booleanProperty = getFacingProperty(direction);
                if (above.get(booleanProperty)) {
                    state = state.with(booleanProperty, true);
                }
            }
        }

        return state;
    }

    private boolean hasHorizontalSide(BlockState state) {
        return state.get(NORTH) || state.get(EAST) || state.get(SOUTH) || state.get(WEST);
    }

    private boolean canGrowAt(BlockView world, BlockPos pos) {
        int i = 4;
        Iterable<BlockPos> iterable = BlockPos.iterate(pos.getX() - 4, pos.getY() - 1, pos.getZ() - 4, pos.getX() + 4, pos.getY() + 1, pos.getZ() + 4);
        int j = 5;

        for (BlockPos blockPos : iterable) {
            if (world.getBlockState(blockPos).getBlock() == this && --j <= 0) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean canReplace(BlockState state, ItemPlacementContext ctx) {
        BlockState blockState = ctx.getWorld().getBlockState(ctx.getBlockPos());
        return blockState.getBlock() == this ? this.getAdjacentBlockCount(blockState) < FACING_PROPERTIES.size() : super.canReplace(state, ctx);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        BlockState blockState = ctx.getWorld().getBlockState(ctx.getBlockPos());
        boolean bl = blockState.getBlock() == this;
        BlockState blockState2 = bl ? blockState : this.getDefaultState();

        for (Direction direction : ctx.getPlacementDirections()) {
            if (direction != Direction.DOWN) {
                BooleanProperty booleanProperty = getFacingProperty(direction);
                boolean bl2 = bl && blockState.get(booleanProperty);
                if (!bl2 && this.shouldHaveSide(ctx.getWorld(), ctx.getBlockPos(), direction)) {
                    return blockState2.with(booleanProperty, true);
                }
            }
        }

        return bl ? blockState2 : null;
    }

    @Override
    public RenderLayer getRenderLayer() {
        return RenderLayer.CUTOUT;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(UP, NORTH, EAST, SOUTH, WEST);
    }

    @Override
    public BlockState rotate(BlockState state, BlockRotation rotation) {
        switch (rotation) {
            case CLOCKWISE_180:
                return state.with(NORTH, state.get(SOUTH)).with(EAST, state.get(WEST)).with(SOUTH, state.get(NORTH)).with(WEST, state.get(EAST));
            case COUNTERCLOCKWISE_90:
                return state.with(NORTH, state.get(EAST)).with(EAST, state.get(SOUTH)).with(SOUTH, state.get(WEST)).with(WEST, state.get(NORTH));
            case CLOCKWISE_90:
                return state.with(NORTH, state.get(WEST)).with(EAST, state.get(NORTH)).with(SOUTH, state.get(EAST)).with(WEST, state.get(SOUTH));
            default:
                return state;
        }
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        switch (mirror) {
            case LEFT_RIGHT:
                return state.with(NORTH, state.get(SOUTH)).with(SOUTH, state.get(NORTH));
            case FRONT_BACK:
                return state.with(EAST, state.get(WEST)).with(WEST, state.get(EAST));
            default:
                return super.mirror(state, mirror);
        }
    }

    public static BooleanProperty getFacingProperty(Direction direction) {
        return FACING_PROPERTIES.get(direction);
    }
}

