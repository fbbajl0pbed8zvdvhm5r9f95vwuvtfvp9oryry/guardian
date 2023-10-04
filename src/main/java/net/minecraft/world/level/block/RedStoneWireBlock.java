package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.serialization.MapCodec;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class RedStoneWireBlock extends Block {
    public static final MapCodec<RedStoneWireBlock> CODEC = simpleCodec(RedStoneWireBlock::new);
    public static final EnumProperty<RedstoneSide> NORTH;
    public static final EnumProperty<RedstoneSide> EAST;
    public static final EnumProperty<RedstoneSide> SOUTH;
    public static final EnumProperty<RedstoneSide> WEST;
    public static final IntegerProperty POWER;
    public static final Map<Direction, EnumProperty<RedstoneSide>> PROPERTY_BY_DIRECTION;
    protected static final int H = 1;
    protected static final int W = 3;
    protected static final int E = 13;
    protected static final int N = 3;
    protected static final int S = 13;
    private static final VoxelShape SHAPE_DOT;
    private static final Map<Direction, VoxelShape> SHAPES_FLOOR;
    private static final Map<Direction, VoxelShape> SHAPES_UP;
    private static final Map<BlockState, VoxelShape> SHAPES_CACHE;
    private static final Vec3[] COLORS;
    private static final float PARTICLE_DENSITY = 0.2F;
    private final BlockState crossState;
    private boolean shouldSignal = true;

    public MapCodec<RedStoneWireBlock> codec() {
        return CODEC;
    }

    public RedStoneWireBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(NORTH, RedstoneSide.NONE)).setValue(EAST, RedstoneSide.NONE)).setValue(SOUTH, RedstoneSide.NONE)).setValue(WEST, RedstoneSide.NONE)).setValue(POWER, 0));
        this.crossState = (BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(NORTH, RedstoneSide.SIDE)).setValue(EAST, RedstoneSide.SIDE)).setValue(SOUTH, RedstoneSide.SIDE)).setValue(WEST, RedstoneSide.SIDE);
        UnmodifiableIterator var2 = this.getStateDefinition().getPossibleStates().iterator();

        while(var2.hasNext()) {
            BlockState blockState = (BlockState)var2.next();
            if ((Integer)blockState.getValue(POWER) == 0) {
                SHAPES_CACHE.put(blockState, this.calculateShape(blockState));
            }
        }

    }

    private VoxelShape calculateShape(BlockState blockState) {
        VoxelShape voxelShape = SHAPE_DOT;
        Iterator var3 = Direction.Plane.HORIZONTAL.iterator();

        while(var3.hasNext()) {
            Direction direction = (Direction)var3.next();
            RedstoneSide redstoneSide = (RedstoneSide)blockState.getValue((Property)PROPERTY_BY_DIRECTION.get(direction));
            if (redstoneSide == RedstoneSide.SIDE) {
                voxelShape = Shapes.or(voxelShape, (VoxelShape)SHAPES_FLOOR.get(direction));
            } else if (redstoneSide == RedstoneSide.UP) {
                voxelShape = Shapes.or(voxelShape, (VoxelShape)SHAPES_UP.get(direction));
            }
        }

        return voxelShape;
    }

    public VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return (VoxelShape)SHAPES_CACHE.get(blockState.setValue(POWER, 0));
    }

    public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
        return this.getConnectionState(blockPlaceContext.getLevel(), this.crossState, blockPlaceContext.getClickedPos());
    }

    private BlockState getConnectionState(BlockGetter blockGetter, BlockState blockState, BlockPos blockPos) {
        boolean bl = isDot(blockState);
        blockState = this.getMissingConnections(blockGetter, (BlockState)this.defaultBlockState().setValue(POWER, (Integer)blockState.getValue(POWER)), blockPos);
        if (bl && isDot(blockState)) {
            return blockState;
        } else {
            boolean bl2 = ((RedstoneSide)blockState.getValue(NORTH)).isConnected();
            boolean bl3 = ((RedstoneSide)blockState.getValue(SOUTH)).isConnected();
            boolean bl4 = ((RedstoneSide)blockState.getValue(EAST)).isConnected();
            boolean bl5 = ((RedstoneSide)blockState.getValue(WEST)).isConnected();
            boolean bl6 = !bl2 && !bl3;
            boolean bl7 = !bl4 && !bl5;
            if (!bl5 && bl6) {
                blockState = (BlockState)blockState.setValue(WEST, RedstoneSide.SIDE);
            }

            if (!bl4 && bl6) {
                blockState = (BlockState)blockState.setValue(EAST, RedstoneSide.SIDE);
            }

            if (!bl2 && bl7) {
                blockState = (BlockState)blockState.setValue(NORTH, RedstoneSide.SIDE);
            }

            if (!bl3 && bl7) {
                blockState = (BlockState)blockState.setValue(SOUTH, RedstoneSide.SIDE);
            }

            return blockState;
        }
    }

    private BlockState getMissingConnections(BlockGetter blockGetter, BlockState blockState, BlockPos blockPos) {
        boolean bl = !blockGetter.getBlockState(blockPos.above()).isRedstoneConductor(blockGetter, blockPos);
        Iterator var5 = Direction.Plane.HORIZONTAL.iterator();

        while(var5.hasNext()) {
            Direction direction = (Direction)var5.next();
            if (!((RedstoneSide)blockState.getValue((Property)PROPERTY_BY_DIRECTION.get(direction))).isConnected()) {
                RedstoneSide redstoneSide = this.getConnectingSide(blockGetter, blockPos, direction, bl);
                blockState = (BlockState)blockState.setValue((Property)PROPERTY_BY_DIRECTION.get(direction), redstoneSide);
            }
        }

        return blockState;
    }

    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos2) {
        if (direction == Direction.DOWN) {
            return !this.canSurviveOn(levelAccessor, blockPos2, blockState2) ? Blocks.AIR.defaultBlockState() : blockState;
        } else if (direction == Direction.UP) {
            return this.getConnectionState(levelAccessor, blockState, blockPos);
        } else {
            RedstoneSide redstoneSide = this.getConnectingSide(levelAccessor, blockPos, direction);
            return redstoneSide.isConnected() == ((RedstoneSide)blockState.getValue((Property)PROPERTY_BY_DIRECTION.get(direction))).isConnected() && !isCross(blockState) ? (BlockState)blockState.setValue((Property)PROPERTY_BY_DIRECTION.get(direction), redstoneSide) : this.getConnectionState(levelAccessor, (BlockState)((BlockState)this.crossState.setValue(POWER, (Integer)blockState.getValue(POWER))).setValue((Property)PROPERTY_BY_DIRECTION.get(direction), redstoneSide), blockPos);
        }
    }

    private static boolean isCross(BlockState blockState) {
        return ((RedstoneSide)blockState.getValue(NORTH)).isConnected() && ((RedstoneSide)blockState.getValue(SOUTH)).isConnected() && ((RedstoneSide)blockState.getValue(EAST)).isConnected() && ((RedstoneSide)blockState.getValue(WEST)).isConnected();
    }

    private static boolean isDot(BlockState blockState) {
        return !((RedstoneSide)blockState.getValue(NORTH)).isConnected() && !((RedstoneSide)blockState.getValue(SOUTH)).isConnected() && !((RedstoneSide)blockState.getValue(EAST)).isConnected() && !((RedstoneSide)blockState.getValue(WEST)).isConnected();
    }

    public void updateIndirectNeighbourShapes(BlockState blockState, LevelAccessor levelAccessor, BlockPos blockPos, int i, int j) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        Iterator var7 = Direction.Plane.HORIZONTAL.iterator();

        while(var7.hasNext()) {
            Direction direction = (Direction)var7.next();
            RedstoneSide redstoneSide = (RedstoneSide)blockState.getValue((Property)PROPERTY_BY_DIRECTION.get(direction));
            if (redstoneSide != RedstoneSide.NONE && !levelAccessor.getBlockState(mutableBlockPos.setWithOffset(blockPos, (Direction)direction)).is(this)) {
                mutableBlockPos.move(Direction.DOWN);
                BlockState blockState2 = levelAccessor.getBlockState(mutableBlockPos);
                if (blockState2.is(this)) {
                    BlockPos blockPos2 = mutableBlockPos.relative(direction.getOpposite());
                    levelAccessor.neighborShapeChanged(direction.getOpposite(), levelAccessor.getBlockState(blockPos2), mutableBlockPos, blockPos2, i, j);
                }

                mutableBlockPos.setWithOffset(blockPos, (Direction)direction).move(Direction.UP);
                BlockState blockState3 = levelAccessor.getBlockState(mutableBlockPos);
                if (blockState3.is(this)) {
                    BlockPos blockPos3 = mutableBlockPos.relative(direction.getOpposite());
                    levelAccessor.neighborShapeChanged(direction.getOpposite(), levelAccessor.getBlockState(blockPos3), mutableBlockPos, blockPos3, i, j);
                }
            }
        }

    }

    private RedstoneSide getConnectingSide(BlockGetter blockGetter, BlockPos blockPos, Direction direction) {
        return this.getConnectingSide(blockGetter, blockPos, direction, !blockGetter.getBlockState(blockPos.above()).isRedstoneConductor(blockGetter, blockPos));
    }

    private RedstoneSide getConnectingSide(BlockGetter blockGetter, BlockPos blockPos, Direction direction, boolean bl) {
        BlockPos blockPos2 = blockPos.relative(direction);
        BlockState blockState = blockGetter.getBlockState(blockPos2);
        if (bl) {
            boolean bl2 = blockState.getBlock() instanceof TrapDoorBlock || this.canSurviveOn(blockGetter, blockPos2, blockState);
            if (bl2 && shouldConnectTo(blockGetter.getBlockState(blockPos2.above()))) {
                if (blockState.isFaceSturdy(blockGetter, blockPos2, direction.getOpposite())) {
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
        return this.canSurviveOn(levelReader, blockPos2, blockState2);
    }

    private boolean canSurviveOn(BlockGetter blockGetter, BlockPos blockPos, BlockState blockState) {
        return blockState.isFaceSturdy(blockGetter, blockPos, Direction.UP) || blockState.is(Blocks.HOPPER);
    }

    private void updatePowerStrength(Level level, BlockPos blockPos, BlockState blockState) {
        int i = this.calculateTargetStrength(level, blockPos);
        if ((Integer)blockState.getValue(POWER) != i) {
            if (level.getBlockState(blockPos) == blockState) {
                level.setBlock(blockPos, (BlockState)blockState.setValue(POWER, i), 2);
            }

            Set<BlockPos> set = Sets.newHashSet();
            set.add(blockPos);
            Direction[] var6 = Direction.values();
            int var7 = var6.length;

            for(int var8 = 0; var8 < var7; ++var8) {
                Direction direction = var6[var8];
                set.add(blockPos.relative(direction));
            }

            Iterator var10 = set.iterator();

            while(var10.hasNext()) {
                BlockPos blockPos2 = (BlockPos)var10.next();
                level.updateNeighborsAt(blockPos2, this);
            }
        }

    }

    private int calculateTargetStrength(Level level, BlockPos blockPos) {
        this.shouldSignal = false;
        int i = level.getBestNeighborSignal(blockPos);
        this.shouldSignal = true;
        int j = 0;
        if (i < 15) {
            Iterator var5 = Direction.Plane.HORIZONTAL.iterator();

            while(true) {
                while(var5.hasNext()) {
                    Direction direction = (Direction)var5.next();
                    BlockPos blockPos2 = blockPos.relative(direction);
                    BlockState blockState = level.getBlockState(blockPos2);
                    j = Math.max(j, this.getWireSignal(blockState));
                    BlockPos blockPos3 = blockPos.above();
                    if (blockState.isRedstoneConductor(level, blockPos2) && !level.getBlockState(blockPos3).isRedstoneConductor(level, blockPos3)) {
                        j = Math.max(j, this.getWireSignal(level.getBlockState(blockPos2.above())));
                    } else if (!blockState.isRedstoneConductor(level, blockPos2)) {
                        j = Math.max(j, this.getWireSignal(level.getBlockState(blockPos2.below())));
                    }
                }

                return Math.max(i, j - 1);
            }
        } else {
            return Math.max(i, j - 1);
        }
    }

    private int getWireSignal(BlockState blockState) {
        return blockState.is(this) ? (Integer)blockState.getValue(POWER) : 0;
    }

    private void checkCornerChangeAt(Level level, BlockPos blockPos) {
        if (level.getBlockState(blockPos).is(this)) {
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
        if (!blockState2.is(blockState.getBlock()) && !level.isClientSide) {
            this.updatePowerStrength(level, blockPos, blockState);
            Iterator var6 = Direction.Plane.VERTICAL.iterator();

            while(var6.hasNext()) {
                Direction direction = (Direction)var6.next();
                level.updateNeighborsAt(blockPos.relative(direction), this);
            }

            this.updateNeighborsOfNeighboringWires(level, blockPos);
        }
    }

    public void onRemove(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (!bl && !blockState.is(blockState2.getBlock())) {
            super.onRemove(blockState, level, blockPos, blockState2, bl);
            if (!level.isClientSide) {
                Direction[] var6 = Direction.values();
                int var7 = var6.length;

                for(int var8 = 0; var8 < var7; ++var8) {
                    Direction direction = var6[var8];
                    level.updateNeighborsAt(blockPos.relative(direction), this);
                }

                this.updatePowerStrength(level, blockPos, blockState);
                this.updateNeighborsOfNeighboringWires(level, blockPos);
            }
        }
    }

    private void updateNeighborsOfNeighboringWires(Level level, BlockPos blockPos) {
        Iterator var3 = Direction.Plane.HORIZONTAL.iterator();

        Direction direction2;
        while(var3.hasNext()) {
            direction2 = (Direction)var3.next();
            this.checkCornerChangeAt(level, blockPos.relative(direction2));
        }

        var3 = Direction.Plane.HORIZONTAL.iterator();

        while(var3.hasNext()) {
            direction2 = (Direction)var3.next();
            BlockPos blockPos2 = blockPos.relative(direction2);
            if (level.getBlockState(blockPos2).isRedstoneConductor(level, blockPos2)) {
                this.checkCornerChangeAt(level, blockPos2.above());
            } else {
                this.checkCornerChangeAt(level, blockPos2.below());
            }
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
        if (this.shouldSignal && direction != Direction.DOWN) {
            int i = (Integer)blockState.getValue(POWER);
            if (i == 0) {
                return 0;
            } else {
                return direction != Direction.UP && !((RedstoneSide)this.getConnectionState(blockGetter, blockState, blockPos).getValue((Property)PROPERTY_BY_DIRECTION.get(direction.getOpposite()))).isConnected() ? 0 : i;
            }
        } else {
            return 0;
        }
    }

    protected static boolean shouldConnectTo(BlockState blockState) {
        return shouldConnectTo(blockState, (Direction)null);
    }

    protected static boolean shouldConnectTo(BlockState blockState, @Nullable Direction direction) {
        if (blockState.is(Blocks.REDSTONE_WIRE)) {
            return true;
        } else if (blockState.is(Blocks.REPEATER)) {
            Direction direction2 = (Direction)blockState.getValue(RepeaterBlock.FACING);
            return direction2 == direction || direction2.getOpposite() == direction;
        } else if (blockState.is(Blocks.OBSERVER)) {
            return direction == blockState.getValue(ObserverBlock.FACING);
        } else {
            return blockState.isSignalSource() && direction != null;
        }
    }

    public boolean isSignalSource(BlockState blockState) {
        return this.shouldSignal;
    }

    public static int getColorForPower(int i) {
        Vec3 vec3 = COLORS[i];
        return Mth.color((float)vec3.x(), (float)vec3.y(), (float)vec3.z());
    }

    private void spawnParticlesAlongLine(Level level, RandomSource randomSource, BlockPos blockPos, Vec3 vec3, Direction direction, Direction direction2, float f, float g) {
        float h = g - f;
        if (!(randomSource.nextFloat() >= 0.2F * h)) {
            float i = 0.4375F;
            float j = f + h * randomSource.nextFloat();
            double d = 0.5 + (double)(0.4375F * (float)direction.getStepX()) + (double)(j * (float)direction2.getStepX());
            double e = 0.5 + (double)(0.4375F * (float)direction.getStepY()) + (double)(j * (float)direction2.getStepY());
            double k = 0.5 + (double)(0.4375F * (float)direction.getStepZ()) + (double)(j * (float)direction2.getStepZ());
            level.addParticle(new DustParticleOptions(vec3.toVector3f(), 1.0F), (double)blockPos.getX() + d, (double)blockPos.getY() + e, (double)blockPos.getZ() + k, 0.0, 0.0, 0.0);
        }
    }

    public void animateTick(BlockState blockState, Level level, BlockPos blockPos, RandomSource randomSource) {
        int i = (Integer)blockState.getValue(POWER);
        if (i != 0) {
            Iterator var6 = Direction.Plane.HORIZONTAL.iterator();

            while(var6.hasNext()) {
                Direction direction = (Direction)var6.next();
                RedstoneSide redstoneSide = (RedstoneSide)blockState.getValue((Property)PROPERTY_BY_DIRECTION.get(direction));
                switch (redstoneSide) {
                    case UP:
                        this.spawnParticlesAlongLine(level, randomSource, blockPos, COLORS[i], direction, Direction.UP, -0.5F, 0.5F);
                    case SIDE:
                        this.spawnParticlesAlongLine(level, randomSource, blockPos, COLORS[i], Direction.DOWN, direction, 0.0F, 0.5F);
                        break;
                    case NONE:
                    default:
                        this.spawnParticlesAlongLine(level, randomSource, blockPos, COLORS[i], Direction.DOWN, direction, 0.0F, 0.3F);
                }
            }

        }
    }

    public BlockState rotate(BlockState blockState, Rotation rotation) {
        switch (rotation) {
            case CLOCKWISE_180:
                return (BlockState)((BlockState)((BlockState)((BlockState)blockState.setValue(NORTH, (RedstoneSide)blockState.getValue(SOUTH))).setValue(EAST, (RedstoneSide)blockState.getValue(WEST))).setValue(SOUTH, (RedstoneSide)blockState.getValue(NORTH))).setValue(WEST, (RedstoneSide)blockState.getValue(EAST));
            case COUNTERCLOCKWISE_90:
                return (BlockState)((BlockState)((BlockState)((BlockState)blockState.setValue(NORTH, (RedstoneSide)blockState.getValue(EAST))).setValue(EAST, (RedstoneSide)blockState.getValue(SOUTH))).setValue(SOUTH, (RedstoneSide)blockState.getValue(WEST))).setValue(WEST, (RedstoneSide)blockState.getValue(NORTH));
            case CLOCKWISE_90:
                return (BlockState)((BlockState)((BlockState)((BlockState)blockState.setValue(NORTH, (RedstoneSide)blockState.getValue(WEST))).setValue(EAST, (RedstoneSide)blockState.getValue(NORTH))).setValue(SOUTH, (RedstoneSide)blockState.getValue(EAST))).setValue(WEST, (RedstoneSide)blockState.getValue(SOUTH));
            default:
                return blockState;
        }
    }

    public BlockState mirror(BlockState blockState, Mirror mirror) {
        switch (mirror) {
            case LEFT_RIGHT:
                return (BlockState)((BlockState)blockState.setValue(NORTH, (RedstoneSide)blockState.getValue(SOUTH))).setValue(SOUTH, (RedstoneSide)blockState.getValue(NORTH));
            case FRONT_BACK:
                return (BlockState)((BlockState)blockState.setValue(EAST, (RedstoneSide)blockState.getValue(WEST))).setValue(WEST, (RedstoneSide)blockState.getValue(EAST));
            default:
                return super.mirror(blockState, mirror);
        }
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, POWER);
    }

    public InteractionResult use(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        if (!player.getAbilities().mayBuild) {
            return InteractionResult.PASS;
        } else {
            if (isCross(blockState) || isDot(blockState)) {
                BlockState blockState2 = isCross(blockState) ? this.defaultBlockState() : this.crossState;
                blockState2 = (BlockState)blockState2.setValue(POWER, (Integer)blockState.getValue(POWER));
                blockState2 = this.getConnectionState(level, blockState2, blockPos);
                if (blockState2 != blockState) {
                    level.setBlock(blockPos, blockState2, 3);
                    this.updatesOnShapeChange(level, blockPos, blockState, blockState2);
                    return InteractionResult.SUCCESS;
                }
            }

            return InteractionResult.PASS;
        }
    }

    private void updatesOnShapeChange(Level level, BlockPos blockPos, BlockState blockState, BlockState blockState2) {
        Iterator var5 = Direction.Plane.HORIZONTAL.iterator();

        while(var5.hasNext()) {
            Direction direction = (Direction)var5.next();
            BlockPos blockPos2 = blockPos.relative(direction);
            if (((RedstoneSide)blockState.getValue((Property)PROPERTY_BY_DIRECTION.get(direction))).isConnected() != ((RedstoneSide)blockState2.getValue((Property)PROPERTY_BY_DIRECTION.get(direction))).isConnected() && level.getBlockState(blockPos2).isRedstoneConductor(level, blockPos2)) {
                level.updateNeighborsAtExceptFromFacing(blockPos2, blockState2.getBlock(), direction.getOpposite());
            }
        }

    }

    static {
        NORTH = BlockStateProperties.NORTH_REDSTONE;
        EAST = BlockStateProperties.EAST_REDSTONE;
        SOUTH = BlockStateProperties.SOUTH_REDSTONE;
        WEST = BlockStateProperties.WEST_REDSTONE;
        POWER = BlockStateProperties.POWER;
        PROPERTY_BY_DIRECTION = Maps.newEnumMap((Map)ImmutableMap.of(Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH, Direction.WEST, WEST));
        SHAPE_DOT = Block.box(3.0, 0.0, 3.0, 13.0, 1.0, 13.0);
        SHAPES_FLOOR = Maps.newEnumMap((Map)ImmutableMap.of(Direction.NORTH, Block.box(3.0, 0.0, 0.0, 13.0, 1.0, 13.0), Direction.SOUTH, Block.box(3.0, 0.0, 3.0, 13.0, 1.0, 16.0), Direction.EAST, Block.box(3.0, 0.0, 3.0, 16.0, 1.0, 13.0), Direction.WEST, Block.box(0.0, 0.0, 3.0, 13.0, 1.0, 13.0)));
        SHAPES_UP = Maps.newEnumMap((Map)ImmutableMap.of(Direction.NORTH, Shapes.or((VoxelShape)SHAPES_FLOOR.get(Direction.NORTH), Block.box(3.0, 0.0, 0.0, 13.0, 16.0, 1.0)), Direction.SOUTH, Shapes.or((VoxelShape)SHAPES_FLOOR.get(Direction.SOUTH), Block.box(3.0, 0.0, 15.0, 13.0, 16.0, 16.0)), Direction.EAST, Shapes.or((VoxelShape)SHAPES_FLOOR.get(Direction.EAST), Block.box(15.0, 0.0, 3.0, 16.0, 16.0, 13.0)), Direction.WEST, Shapes.or((VoxelShape)SHAPES_FLOOR.get(Direction.WEST), Block.box(0.0, 0.0, 3.0, 1.0, 16.0, 13.0))));
        SHAPES_CACHE = Maps.newHashMap();
        COLORS = (Vec3[])Util.make(new Vec3[16], (vec3s) -> {
            for(int i = 0; i <= 15; ++i) {
                float f = (float)i / 15.0F;
                float g = f * 0.6F + (f > 0.0F ? 0.4F : 0.3F);
                float h = Mth.clamp(f * f * 0.7F - 0.5F, 0.0F, 1.0F);
                float j = Mth.clamp(f * f * 0.6F - 0.7F, 0.0F, 1.0F);
                vec3s[i] = new Vec3((double)g, (double)h, (double)j);
            }

        });
    }
}

