package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.BlockLayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class RedStoneWireBlock extends Block {
    public static final EnumProperty<RedstoneSide> NORTH;
    public static final EnumProperty<RedstoneSide> EAST;
    public static final EnumProperty<RedstoneSide> SOUTH;
    public static final EnumProperty<RedstoneSide> WEST;
    public static final IntegerProperty POWER;
    public static final Map<Direction, EnumProperty<RedstoneSide>> PROPERTY_BY_DIRECTION;
    protected static final VoxelShape[] SHAPE_BY_INDEX;
    private boolean shouldSignal = true;
    private final Set<BlockPos> toUpdate = Sets.newHashSet();

    public RedStoneWireBlock(Block.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(NORTH, RedstoneSide.NONE)).setValue(EAST, RedstoneSide.NONE)).setValue(SOUTH, RedstoneSide.NONE)).setValue(WEST, RedstoneSide.NONE)).setValue(POWER, 0));
    }

    public VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return SHAPE_BY_INDEX[getAABBIndex(blockState)];
    }

    private static int getAABBIndex(BlockState blockState) {
        int i = 0;
        boolean bl = blockState.getValue(NORTH) != RedstoneSide.NONE;
        boolean bl2 = blockState.getValue(EAST) != RedstoneSide.NONE;
        boolean bl3 = blockState.getValue(SOUTH) != RedstoneSide.NONE;
        boolean bl4 = blockState.getValue(WEST) != RedstoneSide.NONE;
        if (bl || bl3 && !bl && !bl2 && !bl4) {
            i |= 1 << Direction.NORTH.get2DDataValue();
        }

        if (bl2 || bl4 && !bl && !bl2 && !bl3) {
            i |= 1 << Direction.EAST.get2DDataValue();
        }

        if (bl3 || bl && !bl2 && !bl3 && !bl4) {
            i |= 1 << Direction.SOUTH.get2DDataValue();
        }

        if (bl4 || bl2 && !bl && !bl3 && !bl4) {
            i |= 1 << Direction.WEST.get2DDataValue();
        }

        return i;
    }

    public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
        BlockGetter blockGetter = blockPlaceContext.getLevel();
        BlockPos blockPos = blockPlaceContext.getClickedPos();
        return (BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(WEST, this.getConnectingSide(blockGetter, blockPos, Direction.WEST))).setValue(EAST, this.getConnectingSide(blockGetter, blockPos, Direction.EAST))).setValue(NORTH, this.getConnectingSide(blockGetter, blockPos, Direction.NORTH))).setValue(SOUTH, this.getConnectingSide(blockGetter, blockPos, Direction.SOUTH));
    }

    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos2) {
        if (direction == Direction.DOWN) {
            return blockState;
        } else {
            return direction == Direction.UP ? (BlockState)((BlockState)((BlockState)((BlockState)blockState.setValue(WEST, this.getConnectingSide(levelAccessor, blockPos, Direction.WEST))).setValue(EAST, this.getConnectingSide(levelAccessor, blockPos, Direction.EAST))).setValue(NORTH, this.getConnectingSide(levelAccessor, blockPos, Direction.NORTH))).setValue(SOUTH, this.getConnectingSide(levelAccessor, blockPos, Direction.SOUTH)) : (BlockState)blockState.setValue((Property)PROPERTY_BY_DIRECTION.get(direction), this.getConnectingSide(levelAccessor, blockPos, direction));
        }
    }

    public void updateIndirectNeighbourShapes(BlockState blockState, LevelAccessor levelAccessor, BlockPos blockPos, int i) {
        BlockPos.PooledMutableBlockPos pooledMutableBlockPos = BlockPos.PooledMutableBlockPos.acquire();
        Throwable var6 = null;

        try {
            Iterator var7 = Direction.Plane.HORIZONTAL.iterator();

            while(var7.hasNext()) {
                Direction direction = (Direction)var7.next();
                RedstoneSide redstoneSide = (RedstoneSide)blockState.getValue((Property)PROPERTY_BY_DIRECTION.get(direction));
                if (redstoneSide != RedstoneSide.NONE && levelAccessor.getBlockState(pooledMutableBlockPos.set((Vec3i)blockPos).move(direction)).getBlock() != this) {
                    pooledMutableBlockPos.move(Direction.DOWN);
                    BlockState blockState2 = levelAccessor.getBlockState(pooledMutableBlockPos);
                    if (blockState2.getBlock() != Blocks.OBSERVER) {
                        BlockPos blockPos2 = pooledMutableBlockPos.relative(direction.getOpposite());
                        BlockState blockState3 = blockState2.updateShape(direction.getOpposite(), levelAccessor.getBlockState(blockPos2), levelAccessor, pooledMutableBlockPos, blockPos2);
                        updateOrDestroy(blockState2, blockState3, levelAccessor, pooledMutableBlockPos, i);
                    }

                    pooledMutableBlockPos.set((Vec3i)blockPos).move(direction).move(Direction.UP);
                    BlockState blockState4 = levelAccessor.getBlockState(pooledMutableBlockPos);
                    if (blockState4.getBlock() != Blocks.OBSERVER) {
                        BlockPos blockPos3 = pooledMutableBlockPos.relative(direction.getOpposite());
                        BlockState blockState5 = blockState4.updateShape(direction.getOpposite(), levelAccessor.getBlockState(blockPos3), levelAccessor, pooledMutableBlockPos, blockPos3);
                        updateOrDestroy(blockState4, blockState5, levelAccessor, pooledMutableBlockPos, i);
                    }
                }
            }
        } catch (Throwable var21) {
            var6 = var21;
            throw var21;
        } finally {
            if (pooledMutableBlockPos != null) {
                if (var6 != null) {
                    try {
                        pooledMutableBlockPos.close();
                    } catch (Throwable var20) {
                        var6.addSuppressed(var20);
                    }
                } else {
                    pooledMutableBlockPos.close();
                }
            }

        }

    }

    private RedstoneSide getConnectingSide(BlockGetter blockGetter, BlockPos blockPos, Direction direction) {
        BlockPos blockPos2 = blockPos.relative(direction);
        BlockState blockState = blockGetter.getBlockState(blockPos2);
        BlockPos blockPos3 = blockPos.above();
        BlockState blockState2 = blockGetter.getBlockState(blockPos3);
        if (!blockState2.isRedstoneConductor(blockGetter, blockPos3)) {
            boolean bl = blockState.isFaceSturdy(blockGetter, blockPos2, Direction.UP) || blockState.getBlock() == Blocks.HOPPER;
            if (bl && shouldConnectTo(blockGetter.getBlockState(blockPos2.above()))) {
                if (blockState.isCollisionShapeFullBlock(blockGetter, blockPos2)) {
                    return RedstoneSide.UP;
                }

                return RedstoneSide.SIDE;
            }
        }

        return !shouldConnectTo(blockState, direction) && (blockState.isRedstoneConductor(blockGetter, blockPos2) || !shouldConnectTo(blockGetter.getBlockState(blockPos2.below()))) ? RedstoneSide.NONE : RedstoneSide.SIDE;
    }

    public boolean canSurvive(BlockState blockState, LevelReader levelReader, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.below();
        BlockState blockState2 = levelReader.getBlockState(blockPos2);
        return blockState2.isFaceSturdy(levelReader, blockPos2, Direction.UP) || blockState2.getBlock() == Blocks.HOPPER;
    }

    private BlockState updatePowerStrength(Level level, BlockPos blockPos, BlockState blockState) {
        blockState = this.updatePowerStrengthImpl(level, blockPos, blockState);
        List<BlockPos> list = Lists.newArrayList((Iterable)this.toUpdate);
        this.toUpdate.clear();
        Iterator var5 = list.iterator();

        while(var5.hasNext()) {
            BlockPos blockPos2 = (BlockPos)var5.next();
            level.updateNeighborsAt(blockPos2, this);
        }

        return blockState;
    }

    private BlockState updatePowerStrengthImpl(Level level, BlockPos blockPos, BlockState blockState) {
        BlockState blockState2 = blockState;
        int i = (Integer)blockState.getValue(POWER);
        this.shouldSignal = false;
        int j = level.getBestNeighborSignal(blockPos);
        this.shouldSignal = true;
        int k = 0;
        if (j < 15) {
            Iterator var8 = Direction.Plane.HORIZONTAL.iterator();

            label43:
            while(true) {
                while(true) {
                    if (!var8.hasNext()) {
                        break label43;
                    }

                    Direction direction = (Direction)var8.next();
                    BlockPos blockPos2 = blockPos.relative(direction);
                    BlockState blockState3 = level.getBlockState(blockPos2);
                    k = this.checkTarget(k, blockState3);
                    BlockPos blockPos3 = blockPos.above();
                    if (blockState3.isRedstoneConductor(level, blockPos2) && !level.getBlockState(blockPos3).isRedstoneConductor(level, blockPos3)) {
                        k = this.checkTarget(k, level.getBlockState(blockPos2.above()));
                    } else if (!blockState3.isRedstoneConductor(level, blockPos2)) {
                        k = this.checkTarget(k, level.getBlockState(blockPos2.below()));
                    }
                }
            }
        }

        int l = k - 1;
        if (j > l) {
            l = j;
        }

        if (i != l) {
            blockState = (BlockState)blockState.setValue(POWER, l);
            if (level.getBlockState(blockPos) == blockState2) {
                level.setBlock(blockPos, blockState, 2);
            }

            this.toUpdate.add(blockPos);
            Direction[] var14 = Direction.values();
            int var15 = var14.length;

            for(int var16 = 0; var16 < var15; ++var16) {
                Direction direction2 = var14[var16];
                this.toUpdate.add(blockPos.relative(direction2));
            }
        }

        return blockState;
    }

    private void checkCornerChangeAt(Level level, BlockPos blockPos) {
        if (level.getBlockState(blockPos).getBlock() == this) {
            level.updateNeighborsAt(blockPos, this);
            Direction[] var3 = Direction.values();
            int var4 = var3.length;

            for(int var5 = 0; var5 < var4; ++var5) {
                Direction direction = var3[var5];
                level.updateNeighborsAt(blockPos.relative(direction), this);
            }

        }
    }

    public void onPlace(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (blockState2.getBlock() != blockState.getBlock() && !level.isClientSide) {
            this.updatePowerStrength(level, blockPos, blockState);
            Iterator var6 = Direction.Plane.VERTICAL.iterator();

            Direction direction3;
            while(var6.hasNext()) {
                direction3 = (Direction)var6.next();
                level.updateNeighborsAt(blockPos.relative(direction3), this);
            }

            var6 = Direction.Plane.HORIZONTAL.iterator();

            while(var6.hasNext()) {
                direction3 = (Direction)var6.next();
                this.checkCornerChangeAt(level, blockPos.relative(direction3));
            }

            var6 = Direction.Plane.HORIZONTAL.iterator();

            while(var6.hasNext()) {
                direction3 = (Direction)var6.next();
                BlockPos blockPos2 = blockPos.relative(direction3);
                if (level.getBlockState(blockPos2).isRedstoneConductor(level, blockPos2)) {
                    this.checkCornerChangeAt(level, blockPos2.above());
                } else {
                    this.checkCornerChangeAt(level, blockPos2.below());
                }
            }

        }
    }

    public void onRemove(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (!bl && blockState.getBlock() != blockState2.getBlock()) {
            super.onRemove(blockState, level, blockPos, blockState2, bl);
            if (!level.isClientSide) {
                Direction[] var6 = Direction.values();
                int var7 = var6.length;

                for(int var8 = 0; var8 < var7; ++var8) {
                    Direction direction = var6[var8];
                    level.updateNeighborsAt(blockPos.relative(direction), this);
                }

                this.updatePowerStrength(level, blockPos, blockState);
                Iterator var10 = Direction.Plane.HORIZONTAL.iterator();

                Direction direction3;
                while(var10.hasNext()) {
                    direction3 = (Direction)var10.next();
                    this.checkCornerChangeAt(level, blockPos.relative(direction3));
                }

                var10 = Direction.Plane.HORIZONTAL.iterator();

                while(var10.hasNext()) {
                    direction3 = (Direction)var10.next();
                    BlockPos blockPos2 = blockPos.relative(direction3);
                    if (level.getBlockState(blockPos2).isRedstoneConductor(level, blockPos2)) {
                        this.checkCornerChangeAt(level, blockPos2.above());
                    } else {
                        this.checkCornerChangeAt(level, blockPos2.below());
                    }
                }

            }
        }
    }

    private int checkTarget(int i, BlockState blockState) {
        if (blockState.getBlock() != this) {
            return i;
        } else {
            int j = (Integer)blockState.getValue(POWER);
            return j > i ? j : i;
        }
    }

    public void neighborChanged(BlockState blockState, Level level, BlockPos blockPos, Block block, BlockPos blockPos2, boolean bl) {
        if (!level.isClientSide) {
            if (blockState.canSurvive(level, blockPos)) {
                this.updatePowerStrength(level, blockPos, blockState);
            } else {
                dropResources(blockState, level, blockPos);
                level.removeBlock(blockPos, false);
            }

        }
    }

    public int getDirectSignal(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, Direction direction) {
        return !this.shouldSignal ? 0 : blockState.getSignal(blockGetter, blockPos, direction);
    }

    public int getSignal(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, Direction direction) {
        if (!this.shouldSignal) {
            return 0;
        } else {
            int i = (Integer)blockState.getValue(POWER);
            if (i == 0) {
                return 0;
            } else if (direction == Direction.UP) {
                return i;
            } else {
                EnumSet<Direction> enumSet = EnumSet.noneOf(Direction.class);
                Iterator var7 = Direction.Plane.HORIZONTAL.iterator();

                while(var7.hasNext()) {
                    Direction direction2 = (Direction)var7.next();
                    if (this.isPowerSourceAt(blockGetter, blockPos, direction2)) {
                        enumSet.add(direction2);
                    }
                }

                if (direction.getAxis().isHorizontal() && enumSet.isEmpty()) {
                    return i;
                } else if (enumSet.contains(direction) && !enumSet.contains(direction.getCounterClockWise()) && !enumSet.contains(direction.getClockWise())) {
                    return i;
                } else {
                    return 0;
                }
            }
        }
    }

    private boolean isPowerSourceAt(BlockGetter blockGetter, BlockPos blockPos, Direction direction) {
        BlockPos blockPos2 = blockPos.relative(direction);
        BlockState blockState = blockGetter.getBlockState(blockPos2);
        boolean bl = blockState.isRedstoneConductor(blockGetter, blockPos2);
        BlockPos blockPos3 = blockPos.above();
        boolean bl2 = blockGetter.getBlockState(blockPos3).isRedstoneConductor(blockGetter, blockPos3);
        if (!bl2 && bl && shouldConnectTo(blockGetter, blockPos2.above())) {
            return true;
        } else if (shouldConnectTo(blockState, direction)) {
            return true;
        } else if (blockState.getBlock() == Blocks.REPEATER && (Boolean)blockState.getValue(DiodeBlock.POWERED) && blockState.getValue(DiodeBlock.FACING) == direction) {
            return true;
        } else {
            return !bl && shouldConnectTo(blockGetter, blockPos2.below());
        }
    }

    protected static boolean shouldConnectTo(BlockGetter blockGetter, BlockPos blockPos) {
        return shouldConnectTo(blockGetter.getBlockState(blockPos));
    }

    protected static boolean shouldConnectTo(BlockState blockState) {
        return shouldConnectTo((BlockState)blockState, (Direction)null);
    }

    protected static boolean shouldConnectTo(BlockState blockState, @Nullable Direction direction) {
        Block block = blockState.getBlock();
        if (block == Blocks.REDSTONE_WIRE) {
            return true;
        } else if (blockState.getBlock() == Blocks.REPEATER) {
            Direction direction2 = (Direction)blockState.getValue(RepeaterBlock.FACING);
            return direction2 == direction || direction2.getOpposite() == direction;
        } else if (Blocks.OBSERVER == blockState.getBlock()) {
            return direction == blockState.getValue(ObserverBlock.FACING);
        } else {
            return blockState.isSignalSource() && direction != null;
        }
    }

    public boolean isSignalSource(BlockState blockState) {
        return this.shouldSignal;
    }

    @Environment(EnvType.CLIENT)
    public static int getColorForData(int i) {
        float f = (float)i / 15.0F;
        float g = f * 0.6F + 0.4F;
        if (i == 0) {
            g = 0.3F;
        }

        float h = f * f * 0.7F - 0.5F;
        float j = f * f * 0.6F - 0.7F;
        if (h < 0.0F) {
            h = 0.0F;
        }

        if (j < 0.0F) {
            j = 0.0F;
        }

        int k = Mth.clamp((int)(g * 255.0F), 0, 255);
        int l = Mth.clamp((int)(h * 255.0F), 0, 255);
        int m = Mth.clamp((int)(j * 255.0F), 0, 255);
        return -16777216 | k << 16 | l << 8 | m;
    }

    @Environment(EnvType.CLIENT)
    public void animateTick(BlockState blockState, Level level, BlockPos blockPos, Random random) {
        int i = (Integer)blockState.getValue(POWER);
        if (i != 0) {
            double d = (double)blockPos.getX() + 0.5 + ((double)random.nextFloat() - 0.5) * 0.2;
            double e = (double)((float)blockPos.getY() + 0.0625F);
            double f = (double)blockPos.getZ() + 0.5 + ((double)random.nextFloat() - 0.5) * 0.2;
            float g = (float)i / 15.0F;
            float h = g * 0.6F + 0.4F;
            float j = Math.max(0.0F, g * g * 0.7F - 0.5F);
            float k = Math.max(0.0F, g * g * 0.6F - 0.7F);
            level.addParticle(new DustParticleOptions(h, j, k, 1.0F), d, e, f, 0.0, 0.0, 0.0);
        }
    }

    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    public BlockState rotate(BlockState blockState, Rotation rotation) {
        switch (rotation) {
            case CLOCKWISE_180:
                return (BlockState)((BlockState)((BlockState)((BlockState)blockState.setValue(NORTH, blockState.getValue(SOUTH))).setValue(EAST, blockState.getValue(WEST))).setValue(SOUTH, blockState.getValue(NORTH))).setValue(WEST, blockState.getValue(EAST));
            case COUNTERCLOCKWISE_90:
                return (BlockState)((BlockState)((BlockState)((BlockState)blockState.setValue(NORTH, blockState.getValue(EAST))).setValue(EAST, blockState.getValue(SOUTH))).setValue(SOUTH, blockState.getValue(WEST))).setValue(WEST, blockState.getValue(NORTH));
            case CLOCKWISE_90:
                return (BlockState)((BlockState)((BlockState)((BlockState)blockState.setValue(NORTH, blockState.getValue(WEST))).setValue(EAST, blockState.getValue(NORTH))).setValue(SOUTH, blockState.getValue(EAST))).setValue(WEST, blockState.getValue(SOUTH));
            default:
                return blockState;
        }
    }

    public BlockState mirror(BlockState blockState, Mirror mirror) {
        switch (mirror) {
            case LEFT_RIGHT:
                return (BlockState)((BlockState)blockState.setValue(NORTH, blockState.getValue(SOUTH))).setValue(SOUTH, blockState.getValue(NORTH));
            case FRONT_BACK:
                return (BlockState)((BlockState)blockState.setValue(EAST, blockState.getValue(WEST))).setValue(WEST, blockState.getValue(EAST));
            default:
                return super.mirror(blockState, mirror);
        }
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, POWER);
    }

    static {
        NORTH = BlockStateProperties.NORTH_REDSTONE;
        EAST = BlockStateProperties.EAST_REDSTONE;
        SOUTH = BlockStateProperties.SOUTH_REDSTONE;
        WEST = BlockStateProperties.WEST_REDSTONE;
        POWER = BlockStateProperties.POWER;
        PROPERTY_BY_DIRECTION = Maps.newEnumMap((Map)ImmutableMap.of(Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH, Direction.WEST, WEST));
        SHAPE_BY_INDEX = new VoxelShape[]{Block.box(3.0, 0.0, 3.0, 13.0, 1.0, 13.0), Block.box(3.0, 0.0, 3.0, 13.0, 1.0, 16.0), Block.box(0.0, 0.0, 3.0, 13.0, 1.0, 13.0), Block.box(0.0, 0.0, 3.0, 13.0, 1.0, 16.0), Block.box(3.0, 0.0, 0.0, 13.0, 1.0, 13.0), Block.box(3.0, 0.0, 0.0, 13.0, 1.0, 16.0), Block.box(0.0, 0.0, 0.0, 13.0, 1.0, 13.0), Block.box(0.0, 0.0, 0.0, 13.0, 1.0, 16.0), Block.box(3.0, 0.0, 3.0, 16.0, 1.0, 13.0), Block.box(3.0, 0.0, 3.0, 16.0, 1.0, 16.0), Block.box(0.0, 0.0, 3.0, 16.0, 1.0, 13.0), Block.box(0.0, 0.0, 3.0, 16.0, 1.0, 16.0), Block.box(3.0, 0.0, 0.0, 16.0, 1.0, 13.0), Block.box(3.0, 0.0, 0.0, 16.0, 1.0, 16.0), Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 13.0), Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0)};
    }
}

