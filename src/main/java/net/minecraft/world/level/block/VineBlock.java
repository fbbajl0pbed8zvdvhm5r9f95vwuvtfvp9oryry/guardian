package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class VineBlock extends Block {
    public static final MapCodec<VineBlock> CODEC = simpleCodec(VineBlock::new);
    public static final BooleanProperty UP;
    public static final BooleanProperty NORTH;
    public static final BooleanProperty EAST;
    public static final BooleanProperty SOUTH;
    public static final BooleanProperty WEST;
    public static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION;
    protected static final float AABB_OFFSET = 1.0F;
    private static final VoxelShape UP_AABB;
    private static final VoxelShape WEST_AABB;
    private static final VoxelShape EAST_AABB;
    private static final VoxelShape NORTH_AABB;
    private static final VoxelShape SOUTH_AABB;
    private final Map<BlockState, VoxelShape> shapesCache;

    public MapCodec<VineBlock> codec() {
        return CODEC;
    }

    public VineBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(UP, false)).setValue(NORTH, false)).setValue(EAST, false)).setValue(SOUTH, false)).setValue(WEST, false));
        this.shapesCache = ImmutableMap.copyOf((Map)this.stateDefinition.getPossibleStates().stream().collect(Collectors.toMap(Function.identity(), VineBlock::calculateShape)));
    }

    private static VoxelShape calculateShape(BlockState blockState) {
        VoxelShape voxelShape = Shapes.empty();
        if ((Boolean)blockState.getValue(UP)) {
            voxelShape = UP_AABB;
        }

        if ((Boolean)blockState.getValue(NORTH)) {
            voxelShape = Shapes.or(voxelShape, NORTH_AABB);
        }

        if ((Boolean)blockState.getValue(SOUTH)) {
            voxelShape = Shapes.or(voxelShape, SOUTH_AABB);
        }

        if ((Boolean)blockState.getValue(EAST)) {
            voxelShape = Shapes.or(voxelShape, EAST_AABB);
        }

        if ((Boolean)blockState.getValue(WEST)) {
            voxelShape = Shapes.or(voxelShape, WEST_AABB);
        }

        return voxelShape.isEmpty() ? Shapes.block() : voxelShape;
    }

    public VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return (VoxelShape)this.shapesCache.get(blockState);
    }

    public boolean propagatesSkylightDown(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
        return true;
    }

    public boolean canSurvive(BlockState blockState, LevelReader levelReader, BlockPos blockPos) {
        return this.hasFaces(this.getUpdatedState(blockState, levelReader, blockPos));
    }

    private boolean hasFaces(BlockState blockState) {
        return this.countFaces(blockState) > 0;
    }

    private int countFaces(BlockState blockState) {
        int i = 0;
        Iterator var3 = PROPERTY_BY_DIRECTION.values().iterator();

        while(var3.hasNext()) {
            BooleanProperty booleanProperty = (BooleanProperty)var3.next();
            if ((Boolean)blockState.getValue(booleanProperty)) {
                ++i;
            }
        }

        return i;
    }

    private boolean canSupportAtFace(BlockGetter blockGetter, BlockPos blockPos, Direction direction) {
        if (direction == Direction.DOWN) {
            return false;
        } else {
            BlockPos blockPos2 = blockPos.relative(direction);
            if (isAcceptableNeighbour(blockGetter, blockPos2, direction)) {
                return true;
            } else if (direction.getAxis() == Direction.Axis.Y) {
                return false;
            } else {
                BooleanProperty booleanProperty = (BooleanProperty)PROPERTY_BY_DIRECTION.get(direction);
                BlockState blockState = blockGetter.getBlockState(blockPos.above());
                return blockState.is(this) && (Boolean)blockState.getValue(booleanProperty);
            }
        }
    }

    public static boolean isAcceptableNeighbour(BlockGetter blockGetter, BlockPos blockPos, Direction direction) {
        return MultifaceBlock.canAttachTo(blockGetter, direction, blockPos, blockGetter.getBlockState(blockPos));
    }

    private BlockState getUpdatedState(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.above();
        if ((Boolean)blockState.getValue(UP)) {
            blockState = (BlockState)blockState.setValue(UP, isAcceptableNeighbour(blockGetter, blockPos2, Direction.DOWN));
        }

        BlockState blockState2 = null;
        Iterator var6 = Direction.Plane.HORIZONTAL.iterator();

        while(true) {
            Direction direction;
            BooleanProperty booleanProperty;
            do {
                if (!var6.hasNext()) {
                    return blockState;
                }

                direction = (Direction)var6.next();
                booleanProperty = getPropertyForFace(direction);
            } while(!(Boolean)blockState.getValue(booleanProperty));

            boolean bl = this.canSupportAtFace(blockGetter, blockPos, direction);
            if (!bl) {
                if (blockState2 == null) {
                    blockState2 = blockGetter.getBlockState(blockPos2);
                }

                bl = blockState2.is(this) && (Boolean)blockState2.getValue(booleanProperty);
            }

            blockState = (BlockState)blockState.setValue(booleanProperty, bl);
        }
    }

    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos2) {
        if (direction == Direction.DOWN) {
            return super.updateShape(blockState, direction, blockState2, levelAccessor, blockPos, blockPos2);
        } else {
            BlockState blockState3 = this.getUpdatedState(blockState, levelAccessor, blockPos);
            return !this.hasFaces(blockState3) ? Blocks.AIR.defaultBlockState() : blockState3;
        }
    }

    public void randomTick(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, RandomSource randomSource) {
        if (serverLevel.getGameRules().getBoolean(GameRules.RULE_DO_VINES_SPREAD)) {
            if (randomSource.nextInt(4) == 0) {
                Direction direction = Direction.getRandom(randomSource);
                BlockPos blockPos2 = blockPos.above();
                BlockPos blockPos3;
                BlockState blockState4;
                Direction direction5;
                if (direction.getAxis().isHorizontal() && !(Boolean)blockState.getValue(getPropertyForFace(direction))) {
                    if (this.canSpread(serverLevel, blockPos)) {
                        blockPos3 = blockPos.relative(direction);
                        blockState4 = serverLevel.getBlockState(blockPos3);
                        if (blockState4.isAir()) {
                            direction5 = direction.getClockWise();
                            Direction direction3 = direction.getCounterClockWise();
                            boolean bl = (Boolean)blockState.getValue(getPropertyForFace(direction5));
                            boolean bl2 = (Boolean)blockState.getValue(getPropertyForFace(direction3));
                            BlockPos blockPos4 = blockPos3.relative(direction5);
                            BlockPos blockPos5 = blockPos3.relative(direction3);
                            if (bl && isAcceptableNeighbour(serverLevel, blockPos4, direction5)) {
                                serverLevel.setBlock(blockPos3, (BlockState)this.defaultBlockState().setValue(getPropertyForFace(direction5), true), 2);
                            } else if (bl2 && isAcceptableNeighbour(serverLevel, blockPos5, direction3)) {
                                serverLevel.setBlock(blockPos3, (BlockState)this.defaultBlockState().setValue(getPropertyForFace(direction3), true), 2);
                            } else {
                                Direction direction4 = direction.getOpposite();
                                if (bl && serverLevel.isEmptyBlock(blockPos4) && isAcceptableNeighbour(serverLevel, blockPos.relative(direction5), direction4)) {
                                    serverLevel.setBlock(blockPos4, (BlockState)this.defaultBlockState().setValue(getPropertyForFace(direction4), true), 2);
                                } else if (bl2 && serverLevel.isEmptyBlock(blockPos5) && isAcceptableNeighbour(serverLevel, blockPos.relative(direction3), direction4)) {
                                    serverLevel.setBlock(blockPos5, (BlockState)this.defaultBlockState().setValue(getPropertyForFace(direction4), true), 2);
                                } else if ((double)randomSource.nextFloat() < 0.05 && isAcceptableNeighbour(serverLevel, blockPos3.above(), Direction.UP)) {
                                    serverLevel.setBlock(blockPos3, (BlockState)this.defaultBlockState().setValue(UP, true), 2);
                                }
                            }
                        } else if (isAcceptableNeighbour(serverLevel, blockPos3, direction)) {
                            serverLevel.setBlock(blockPos, (BlockState)blockState.setValue(getPropertyForFace(direction), true), 2);
                        }

                    }
                } else {
                    if (direction == Direction.UP && blockPos.getY() < serverLevel.getMaxBuildHeight() - 1) {
                        if (this.canSupportAtFace(serverLevel, blockPos, direction)) {
                            serverLevel.setBlock(blockPos, (BlockState)blockState.setValue(UP, true), 2);
                            return;
                        }

                        if (serverLevel.isEmptyBlock(blockPos2)) {
                            if (!this.canSpread(serverLevel, blockPos)) {
                                return;
                            }

                            BlockState blockState3 = blockState;
                            Iterator var17 = Direction.Plane.HORIZONTAL.iterator();

                            while(true) {
                                do {
                                    if (!var17.hasNext()) {
                                        if (this.hasHorizontalConnection(blockState3)) {
                                            serverLevel.setBlock(blockPos2, blockState3, 2);
                                        }

                                        return;
                                    }

                                    direction5 = (Direction)var17.next();
                                } while(!randomSource.nextBoolean() && isAcceptableNeighbour(serverLevel, blockPos2.relative(direction5), direction5));

                                blockState3 = (BlockState)blockState3.setValue(getPropertyForFace(direction5), false);
                            }
                        }
                    }

                    if (blockPos.getY() > serverLevel.getMinBuildHeight()) {
                        blockPos3 = blockPos.below();
                        blockState4 = serverLevel.getBlockState(blockPos3);
                        if (blockState4.isAir() || blockState4.is(this)) {
                            BlockState blockState5 = blockState4.isAir() ? this.defaultBlockState() : blockState4;
                            BlockState blockState6 = this.copyRandomFaces(blockState, blockState5, randomSource);
                            if (blockState5 != blockState6 && this.hasHorizontalConnection(blockState6)) {
                                serverLevel.setBlock(blockPos3, blockState6, 2);
                            }
                        }
                    }

                }
            }
        }
    }

    private BlockState copyRandomFaces(BlockState blockState, BlockState blockState2, RandomSource randomSource) {
        Iterator var4 = Direction.Plane.HORIZONTAL.iterator();

        while(var4.hasNext()) {
            Direction direction = (Direction)var4.next();
            if (randomSource.nextBoolean()) {
                BooleanProperty booleanProperty = getPropertyForFace(direction);
                if ((Boolean)blockState.getValue(booleanProperty)) {
                    blockState2 = (BlockState)blockState2.setValue(booleanProperty, true);
                }
            }
        }

        return blockState2;
    }

    private boolean hasHorizontalConnection(BlockState blockState) {
        return (Boolean)blockState.getValue(NORTH) || (Boolean)blockState.getValue(EAST) || (Boolean)blockState.getValue(SOUTH) || (Boolean)blockState.getValue(WEST);
    }

    private boolean canSpread(BlockGetter blockGetter, BlockPos blockPos) {
        int i = true;
        Iterable<BlockPos> iterable = BlockPos.betweenClosed(blockPos.getX() - 4, blockPos.getY() - 1, blockPos.getZ() - 4, blockPos.getX() + 4, blockPos.getY() + 1, blockPos.getZ() + 4);
        int j = 5;
        Iterator var6 = iterable.iterator();

        while(var6.hasNext()) {
            BlockPos blockPos2 = (BlockPos)var6.next();
            if (blockGetter.getBlockState(blockPos2).is(this)) {
                --j;
                if (j <= 0) {
                    return false;
                }
            }
        }

        return true;
    }

    public boolean canBeReplaced(BlockState blockState, BlockPlaceContext blockPlaceContext) {
        BlockState blockState2 = blockPlaceContext.getLevel().getBlockState(blockPlaceContext.getClickedPos());
        if (blockState2.is(this)) {
            return this.countFaces(blockState2) < PROPERTY_BY_DIRECTION.size();
        } else {
            return super.canBeReplaced(blockState, blockPlaceContext);
        }
    }

    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = blockPlaceContext.getLevel().getBlockState(blockPlaceContext.getClickedPos());
        boolean bl = blockState.is(this);
        BlockState blockState2 = bl ? blockState : this.defaultBlockState();
        Direction[] var5 = blockPlaceContext.getNearestLookingDirections();
        int var6 = var5.length;

        for(int var7 = 0; var7 < var6; ++var7) {
            Direction direction = var5[var7];
            if (direction != Direction.DOWN) {
                BooleanProperty booleanProperty = getPropertyForFace(direction);
                boolean bl2 = bl && (Boolean)blockState.getValue(booleanProperty);
                if (!bl2 && this.canSupportAtFace(blockPlaceContext.getLevel(), blockPlaceContext.getClickedPos(), direction)) {
                    return (BlockState)blockState2.setValue(booleanProperty, true);
                }
            }
        }

        return bl ? blockState2 : null;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(UP, NORTH, EAST, SOUTH, WEST);
    }

    public BlockState rotate(BlockState blockState, Rotation rotation) {
        switch (rotation) {
            case CLOCKWISE_180:
                return (BlockState)((BlockState)((BlockState)((BlockState)blockState.setValue(NORTH, (Boolean)blockState.getValue(SOUTH))).setValue(EAST, (Boolean)blockState.getValue(WEST))).setValue(SOUTH, (Boolean)blockState.getValue(NORTH))).setValue(WEST, (Boolean)blockState.getValue(EAST));
            case COUNTERCLOCKWISE_90:
                return (BlockState)((BlockState)((BlockState)((BlockState)blockState.setValue(NORTH, (Boolean)blockState.getValue(EAST))).setValue(EAST, (Boolean)blockState.getValue(SOUTH))).setValue(SOUTH, (Boolean)blockState.getValue(WEST))).setValue(WEST, (Boolean)blockState.getValue(NORTH));
            case CLOCKWISE_90:
                return (BlockState)((BlockState)((BlockState)((BlockState)blockState.setValue(NORTH, (Boolean)blockState.getValue(WEST))).setValue(EAST, (Boolean)blockState.getValue(NORTH))).setValue(SOUTH, (Boolean)blockState.getValue(EAST))).setValue(WEST, (Boolean)blockState.getValue(SOUTH));
            default:
                return blockState;
        }
    }

    public BlockState mirror(BlockState blockState, Mirror mirror) {
        switch (mirror) {
            case LEFT_RIGHT:
                return (BlockState)((BlockState)blockState.setValue(NORTH, (Boolean)blockState.getValue(SOUTH))).setValue(SOUTH, (Boolean)blockState.getValue(NORTH));
            case FRONT_BACK:
                return (BlockState)((BlockState)blockState.setValue(EAST, (Boolean)blockState.getValue(WEST))).setValue(WEST, (Boolean)blockState.getValue(EAST));
            default:
                return super.mirror(blockState, mirror);
        }
    }

    public static BooleanProperty getPropertyForFace(Direction direction) {
        return (BooleanProperty)PROPERTY_BY_DIRECTION.get(direction);
    }

    static {
        UP = PipeBlock.UP;
        NORTH = PipeBlock.NORTH;
        EAST = PipeBlock.EAST;
        SOUTH = PipeBlock.SOUTH;
        WEST = PipeBlock.WEST;
        PROPERTY_BY_DIRECTION = (Map)PipeBlock.PROPERTY_BY_DIRECTION.entrySet().stream().filter((entry) -> {
            return entry.getKey() != Direction.DOWN;
        }).collect(Util.toMap());
        UP_AABB = Block.box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0);
        WEST_AABB = Block.box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0);
        EAST_AABB = Block.box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0);
        NORTH_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0);
        SOUTH_AABB = Block.box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0);
    }
}

