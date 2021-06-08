package net.minecraft.world.level.material;

import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.Object2ByteLinkedOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2BooleanMap;
import it.unimi.dsi.fastutil.shorts.Short2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class FlowingFluid extends Fluid {
    public static final BooleanProperty FALLING = BlockStateProperties.FALLING;
    public static final IntegerProperty LEVEL = BlockStateProperties.LEVEL_FLOWING;
    private static final int CACHE_SIZE = 200;
    private static final ThreadLocal<Object2ByteLinkedOpenHashMap<Block.BlockStatePairKey>> OCCLUSION_CACHE = ThreadLocal.withInitial(() -> {
        Object2ByteLinkedOpenHashMap<Block.BlockStatePairKey> object2ByteLinkedOpenHashMap = new Object2ByteLinkedOpenHashMap<Block.BlockStatePairKey>(200) {
            @Override
            protected void rehash(int i) {
            }
        };
        object2ByteLinkedOpenHashMap.defaultReturnValue((byte)127);
        return object2ByteLinkedOpenHashMap;
    });
    private final Map<FluidState, VoxelShape> shapes = Maps.newIdentityHashMap();

    @Override
    protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
        builder.add(FALLING);
    }

    @Override
    public Vec3 getFlow(BlockGetter blockReader, BlockPos pos, FluidState fluidState) {
        double d = 0.0;
        double e = 0.0;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            mutableBlockPos.setWithOffset(pos, direction);
            FluidState fluidState2 = blockReader.getFluidState(mutableBlockPos);
            if (this.affectsFlow(fluidState2)) {
                float f = fluidState2.getOwnHeight();
                float g = 0.0F;
                if (f == 0.0F) {
                    if (!blockReader.getBlockState(mutableBlockPos).getMaterial().blocksMotion()) {
                        BlockPos blockPos = mutableBlockPos.below();
                        FluidState fluidState3 = blockReader.getFluidState(blockPos);
                        if (this.affectsFlow(fluidState3)) {
                            f = fluidState3.getOwnHeight();
                            if (f > 0.0F) {
                                g = fluidState.getOwnHeight() - (f - 0.8888889F);
                            }
                        }
                    }
                } else if (f > 0.0F) {
                    g = fluidState.getOwnHeight() - f;
                }

                if (g != 0.0F) {
                    d += direction.getStepX() * g;
                    e += direction.getStepZ() * g;
                }
            }
        }

        Vec3 vec3 = new Vec3(d, 0.0, e);
        if (fluidState.getValue(FALLING)) {
            for (Direction direction2 : Direction.Plane.HORIZONTAL) {
                mutableBlockPos.setWithOffset(pos, direction2);
                if (this.isSolidFace(blockReader, mutableBlockPos, direction2) || this.isSolidFace(blockReader, mutableBlockPos.above(), direction2)) {
                    vec3 = vec3.normalize().add(0.0, -6.0, 0.0);
                    break;
                }
            }
        }

        return vec3.normalize();
    }

    private boolean affectsFlow(FluidState state) {
        return state.isEmpty() || state.getType().isSame(this);
    }

    protected boolean isSolidFace(BlockGetter level, BlockPos neighborPos, Direction side) {
        BlockState blockState = level.getBlockState(neighborPos);
        FluidState fluidState = level.getFluidState(neighborPos);
        if (fluidState.getType().isSame(this)) {
            return false;
        } else if (side == Direction.UP) {
            return true;
        } else {
            return blockState.getMaterial() == Material.ICE ? false : blockState.isFaceSturdy(level, neighborPos, side);
        }
    }

    protected void spread(LevelAccessor level, BlockPos pos, FluidState state) {
        if (!state.isEmpty()) {
            BlockState blockState = level.getBlockState(pos);
            BlockPos blockPos = pos.below();
            BlockState blockState2 = level.getBlockState(blockPos);
            FluidState fluidState = this.getNewLiquid(level, blockPos, blockState2);
            if (this.canSpreadTo(level, pos, blockState, Direction.DOWN, blockPos, blockState2, level.getFluidState(blockPos), fluidState.getType())) {
                this.spreadTo(level, blockPos, blockState2, Direction.DOWN, fluidState);
                if (this.sourceNeighborCount(level, pos) >= 3) {
                    this.spreadToSides(level, pos, state, blockState);
                }
            } else if (state.isSource() || !this.isWaterHole(level, fluidState.getType(), pos, blockState, blockPos, blockState2)) {
                this.spreadToSides(level, pos, state, blockState);
            }
        }
    }

    private void spreadToSides(LevelAccessor levelAccessor, BlockPos blockPos, FluidState fluidState, BlockState blockState) {
        int i = fluidState.getAmount() - this.getDropOff(levelAccessor);
        if (fluidState.getValue(FALLING)) {
            i = 7;
        }

        if (i > 0) {
            Map<Direction, FluidState> map = this.getSpread(levelAccessor, blockPos, blockState);

            for (Entry<Direction, FluidState> entry : map.entrySet()) {
                Direction direction = entry.getKey();
                FluidState fluidState2 = entry.getValue();
                BlockPos blockPos2 = blockPos.relative(direction);
                BlockState blockState2 = levelAccessor.getBlockState(blockPos2);
                if (this.canSpreadTo(
                    levelAccessor, blockPos, blockState, direction, blockPos2, blockState2, levelAccessor.getFluidState(blockPos2), fluidState2.getType()
                )) {
                    this.spreadTo(levelAccessor, blockPos2, blockState2, direction, fluidState2);
                }
            }
        }
    }

    protected FluidState getNewLiquid(LevelReader level, BlockPos pos, BlockState blockState) {
        int i = 0;
        int j = 0;

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos = pos.relative(direction);
            BlockState blockState2 = level.getBlockState(blockPos);
            FluidState fluidState = blockState2.getFluidState();
            if (fluidState.getType().isSame(this) && this.canPassThroughWall(direction, level, pos, blockState, blockPos, blockState2)) {
                if (fluidState.isSource()) {
                    j++;
                }

                i = Math.max(i, fluidState.getAmount());
            }
        }

        if (this.canConvertToSource() && j >= 2) {
            BlockState blockState3 = level.getBlockState(pos.below());
            FluidState fluidState2 = blockState3.getFluidState();
            if (blockState3.getMaterial().isSolid() || this.isSourceBlockOfThisType(fluidState2)) {
                return this.getSource(false);
            }
        }

        BlockPos blockPos2 = pos.above();
        BlockState blockState4 = level.getBlockState(blockPos2);
        FluidState fluidState3 = blockState4.getFluidState();
        if (!fluidState3.isEmpty()
            && fluidState3.getType().isSame(this)
            && this.canPassThroughWall(Direction.UP, level, pos, blockState, blockPos2, blockState4)) {
            return this.getFlowing(8, true);
        }

        int k = i - this.getDropOff(level);
        return k <= 0 ? Fluids.EMPTY.defaultFluidState() : this.getFlowing(k, false);
    }

    private boolean canPassThroughWall(
        Direction direction, BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, BlockPos blockPos2, BlockState blockState2
    ) {
        Object2ByteLinkedOpenHashMap<Block.BlockStatePairKey> object2ByteLinkedOpenHashMap2;
        if (!blockState.getBlock().hasDynamicShape() && !blockState2.getBlock().hasDynamicShape()) {
            object2ByteLinkedOpenHashMap2 = OCCLUSION_CACHE.get();
        } else {
            object2ByteLinkedOpenHashMap2 = null;
        }

        Block.BlockStatePairKey blockStatePairKey;
        if (object2ByteLinkedOpenHashMap2 != null) {
            blockStatePairKey = new Block.BlockStatePairKey(blockState, blockState2, direction);
            byte b = object2ByteLinkedOpenHashMap2.getAndMoveToFirst(blockStatePairKey);
            if (b != 127) {
                return b != 0;
            }
        } else {
            blockStatePairKey = null;
        }

        VoxelShape voxelShape = blockState.getCollisionShape(blockGetter, blockPos);
        VoxelShape voxelShape2 = blockState2.getCollisionShape(blockGetter, blockPos2);
        boolean bl = !Shapes.mergedFaceOccludes(voxelShape, voxelShape2, direction);
        if (object2ByteLinkedOpenHashMap2 != null) {
            if (object2ByteLinkedOpenHashMap2.size() == 200) {
                object2ByteLinkedOpenHashMap2.removeLastByte();
            }

            object2ByteLinkedOpenHashMap2.putAndMoveToFirst(blockStatePairKey, (byte)(bl ? 1 : 0));
        }

        return bl;
    }

    public abstract Fluid getFlowing();

    public FluidState getFlowing(int level, boolean falling) {
        return this.getFlowing().defaultFluidState().setValue(LEVEL, level).setValue(FALLING, falling);
    }

    public abstract Fluid getSource();

    public FluidState getSource(boolean falling) {
        return this.getSource().defaultFluidState().setValue(FALLING, falling);
    }

    protected abstract boolean canConvertToSource();

    protected void spreadTo(LevelAccessor level, BlockPos pos, BlockState blockState, Direction direction, FluidState fluidState) {
        if (blockState.getBlock() instanceof LiquidBlockContainer) {
            ((LiquidBlockContainer)blockState.getBlock()).placeLiquid(level, pos, blockState, fluidState);
        } else {
            if (!blockState.isAir()) {
                this.beforeDestroyingBlock(level, pos, blockState);
            }

            level.setBlock(pos, fluidState.createLegacyBlock(), 3);
        }
    }

    protected abstract void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state);

    private static short getCacheKey(BlockPos blockPos, BlockPos blockPos2) {
        int i = blockPos2.getX() - blockPos.getX();
        int j = blockPos2.getZ() - blockPos.getZ();
        return (short)((i + 128 & 0xFF) << 8 | j + 128 & 0xFF);
    }

    protected int getSlopeDistance(
        LevelReader levelReader,
        BlockPos blockPos,
        int i,
        Direction direction,
        BlockState blockState,
        BlockPos blockPos2,
        Short2ObjectMap<Pair<BlockState, FluidState>> short2ObjectMap,
        Short2BooleanMap short2BooleanMap
    ) {
        int j = 1000;

        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
            if (direction2 != direction) {
                BlockPos blockPos3 = blockPos.relative(direction2);
                short s = getCacheKey(blockPos2, blockPos3);
                Pair<BlockState, FluidState> pair = short2ObjectMap.computeIfAbsent(s, ix -> {
                    BlockState blockStatex = levelReader.getBlockState(blockPos3);
                    return Pair.of(blockStatex, blockStatex.getFluidState());
                });
                BlockState blockState2 = pair.getFirst();
                FluidState fluidState = pair.getSecond();
                if (this.canPassThrough(levelReader, this.getFlowing(), blockPos, blockState, direction2, blockPos3, blockState2, fluidState)) {
                    boolean bl = short2BooleanMap.computeIfAbsent(s, ix -> {
                        BlockPos blockPos2x = blockPos3.below();
                        BlockState blockState2x = levelReader.getBlockState(blockPos2x);
                        return this.isWaterHole(levelReader, this.getFlowing(), blockPos3, blockState2, blockPos2x, blockState2x);
                    });
                    if (bl) {
                        return i;
                    }

                    if (i < this.getSlopeFindDistance(levelReader)) {
                        int k = this.getSlopeDistance(
                            levelReader, blockPos3, i + 1, direction2.getOpposite(), blockState2, blockPos2, short2ObjectMap, short2BooleanMap
                        );
                        if (k < j) {
                            j = k;
                        }
                    }
                }
            }
        }

        return j;
    }

    private boolean isWaterHole(BlockGetter blockGetter, Fluid fluid, BlockPos blockPos, BlockState blockState, BlockPos blockPos2, BlockState blockState2) {
        if (!this.canPassThroughWall(Direction.DOWN, blockGetter, blockPos, blockState, blockPos2, blockState2)) {
            return false;
        } else {
            return blockState2.getFluidState().getType().isSame(this) ? true : this.canHoldFluid(blockGetter, blockPos2, blockState2, fluid);
        }
    }

    private boolean canPassThrough(
        BlockGetter blockGetter,
        Fluid fluid,
        BlockPos blockPos,
        BlockState blockState,
        Direction direction,
        BlockPos blockPos2,
        BlockState blockState2,
        FluidState fluidState
    ) {
        return !this.isSourceBlockOfThisType(fluidState)
            && this.canPassThroughWall(direction, blockGetter, blockPos, blockState, blockPos2, blockState2)
            && this.canHoldFluid(blockGetter, blockPos2, blockState2, fluid);
    }

    private boolean isSourceBlockOfThisType(FluidState state) {
        return state.getType().isSame(this) && state.isSource();
    }

    protected abstract int getSlopeFindDistance(LevelReader level);

    /**
     * Returns the number of immediately adjacent source blocks of the same fluid that lie on the horizontal plane.
     */
    private int sourceNeighborCount(LevelReader level, BlockPos pos) {
        int i = 0;

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos = pos.relative(direction);
            FluidState fluidState = level.getFluidState(blockPos);
            if (this.isSourceBlockOfThisType(fluidState)) {
                i++;
            }
        }

        return i;
    }

    protected Map<Direction, FluidState> getSpread(LevelReader levelReader, BlockPos blockPos, BlockState blockState) {
        int i = 1000;
        Map<Direction, FluidState> map = Maps.newEnumMap(Direction.class);
        Short2ObjectMap<Pair<BlockState, FluidState>> short2ObjectMap = new Short2ObjectOpenHashMap<>();
        Short2BooleanMap short2BooleanMap = new Short2BooleanOpenHashMap();

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.relative(direction);
            short s = getCacheKey(blockPos, blockPos2);
            Pair<BlockState, FluidState> pair = short2ObjectMap.computeIfAbsent(s, ix -> {
                BlockState blockStatex = levelReader.getBlockState(blockPos2);
                return Pair.of(blockStatex, blockStatex.getFluidState());
            });
            BlockState blockState2 = pair.getFirst();
            FluidState fluidState = pair.getSecond();
            FluidState fluidState2 = this.getNewLiquid(levelReader, blockPos2, blockState2);
            if (this.canPassThrough(levelReader, fluidState2.getType(), blockPos, blockState, direction, blockPos2, blockState2, fluidState)) {
                BlockPos blockPos3 = blockPos2.below();
                boolean bl = short2BooleanMap.computeIfAbsent(s, ix -> {
                    BlockState blockState2x = levelReader.getBlockState(blockPos3);
                    return this.isWaterHole(levelReader, this.getFlowing(), blockPos2, blockState2, blockPos3, blockState2x);
                });
                int j;
                if (bl) {
                    j = 0;
                } else {
                    j = this.getSlopeDistance(levelReader, blockPos2, 1, direction.getOpposite(), blockState2, blockPos, short2ObjectMap, short2BooleanMap);
                }

                if (j < i) {
                    map.clear();
                }

                if (j <= i) {
                    map.put(direction, fluidState2);
                    i = j;
                }
            }
        }

        return map;
    }

    private boolean canHoldFluid(BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
        Block block = state.getBlock();
        if (block instanceof LiquidBlockContainer) {
            return ((LiquidBlockContainer)block).canPlaceLiquid(level, pos, state, fluid);
        } else if (!(block instanceof DoorBlock)
            && !state.is(BlockTags.SIGNS)
            && !state.is(Blocks.LADDER)
            && !state.is(Blocks.SUGAR_CANE)
            && !state.is(Blocks.BUBBLE_COLUMN)) {
            Material material = state.getMaterial();
            return material != Material.PORTAL
                    && material != Material.STRUCTURAL_AIR
                    && material != Material.WATER_PLANT
                    && material != Material.REPLACEABLE_WATER_PLANT
                ? !material.blocksMotion()
                : false;
        } else {
            return false;
        }
    }

    protected boolean canSpreadTo(
        BlockGetter level,
        BlockPos fromPos,
        BlockState fromBlockState,
        Direction direction,
        BlockPos toPos,
        BlockState toBlockState,
        FluidState toFluidState,
        Fluid fluid
    ) {
        return toFluidState.canBeReplacedWith(level, toPos, fluid, direction)
            && this.canPassThroughWall(direction, level, fromPos, fromBlockState, toPos, toBlockState)
            && this.canHoldFluid(level, toPos, toBlockState, fluid);
    }

    protected abstract int getDropOff(LevelReader level);

    protected int getSpreadDelay(Level level, BlockPos blockPos, FluidState fluidState, FluidState fluidState2) {
        return this.getTickDelay(level);
    }

    @Override
    public void tick(Level level, BlockPos pos, FluidState state) {
        if (!state.isSource()) {
            FluidState fluidState = this.getNewLiquid(level, pos, level.getBlockState(pos));
            int i = this.getSpreadDelay(level, pos, state, fluidState);
            if (fluidState.isEmpty()) {
                state = fluidState;
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            } else if (!fluidState.equals(state)) {
                state = fluidState;
                BlockState blockState = state.createLegacyBlock();
                level.setBlock(pos, blockState, 2);
                level.getLiquidTicks().scheduleTick(pos, state.getType(), i);
                level.updateNeighborsAt(pos, blockState.getBlock());
            }
        }

        this.spread(level, pos, state);
    }

    protected static int getLegacyLevel(FluidState state) {
        return state.isSource() ? 0 : 8 - Math.min(state.getAmount(), 8) + (state.getValue(FALLING) ? 8 : 0);
    }

    private static boolean hasSameAbove(FluidState fluidState, BlockGetter blockGetter, BlockPos blockPos) {
        return fluidState.getType().isSame(blockGetter.getFluidState(blockPos.above()).getType());
    }

    @Override
    public float getHeight(FluidState fluidState, BlockGetter blockGetter, BlockPos blockPos) {
        return hasSameAbove(fluidState, blockGetter, blockPos) ? 1.0F : fluidState.getOwnHeight();
    }

    @Override
    public float getOwnHeight(FluidState fluidState) {
        return fluidState.getAmount() / 9.0F;
    }

    @Override
    public abstract int getAmount(FluidState state);

    @Override
    public VoxelShape getShape(FluidState fluidState, BlockGetter blockGetter, BlockPos blockPos) {
        return fluidState.getAmount() == 9 && hasSameAbove(fluidState, blockGetter, blockPos)
            ? Shapes.block()
            : this.shapes.computeIfAbsent(fluidState, fluidStatex -> Shapes.box(0.0, 0.0, 0.0, 1.0, fluidStatex.getHeight(blockGetter, blockPos), 1.0));
    }
}

