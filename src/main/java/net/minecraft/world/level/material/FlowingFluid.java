package net.minecraft.world.level.material;

import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.Object2ByteLinkedOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2BooleanMap;
import it.unimi.dsi.fastutil.shorts.Short2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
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
    public static final BooleanProperty FALLING;
    public static final IntegerProperty LEVEL;
    private static final ThreadLocal<Object2ByteLinkedOpenHashMap<Block.BlockStatePairKey>> OCCLUSION_CACHE;
    private final Map<FluidState, VoxelShape> shapes = Maps.newIdentityHashMap();

    protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
        builder.add(FALLING);
    }

    public Vec3 getFlow(BlockGetter blockGetter, BlockPos blockPos, FluidState fluidState) {
        double d = 0.0;
        double e = 0.0;
        BlockPos.PooledMutableBlockPos pooledMutableBlockPos = BlockPos.PooledMutableBlockPos.acquire();
        Throwable var9 = null;

        try {
            Iterator var10 = Direction.Plane.HORIZONTAL.iterator();

            while(var10.hasNext()) {
                Direction direction = (Direction)var10.next();
                pooledMutableBlockPos.set((Vec3i)blockPos).move(direction);
                FluidState fluidState2 = blockGetter.getFluidState(pooledMutableBlockPos);
                if (this.affectsFlow(fluidState2)) {
                    float f = fluidState2.getOwnHeight();
                    float g = 0.0F;
                    if (f == 0.0F) {
                        if (!blockGetter.getBlockState(pooledMutableBlockPos).getMaterial().blocksMotion()) {
                            BlockPos blockPos2 = pooledMutableBlockPos.below();
                            FluidState fluidState3 = blockGetter.getFluidState(blockPos2);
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
                        d += (double)((float)direction.getStepX() * g);
                        e += (double)((float)direction.getStepZ() * g);
                    }
                }
            }

            Vec3 vec3 = new Vec3(d, 0.0, e);
            if ((Boolean)fluidState.getValue(FALLING)) {
                label164: {
                    Iterator var27 = Direction.Plane.HORIZONTAL.iterator();

                    Direction direction2;
                    do {
                        if (!var27.hasNext()) {
                            break label164;
                        }

                        direction2 = (Direction)var27.next();
                        pooledMutableBlockPos.set((Vec3i)blockPos).move(direction2);
                    } while(!this.isSolidFace(blockGetter, pooledMutableBlockPos, direction2) && !this.isSolidFace(blockGetter, pooledMutableBlockPos.above(), direction2));

                    vec3 = vec3.normalize().add(0.0, -6.0, 0.0);
                }
            }

            Vec3 var28 = vec3.normalize();
            return var28;
        } catch (Throwable var24) {
            var9 = var24;
            throw var24;
        } finally {
            if (pooledMutableBlockPos != null) {
                if (var9 != null) {
                    try {
                        pooledMutableBlockPos.close();
                    } catch (Throwable var23) {
                        var9.addSuppressed(var23);
                    }
                } else {
                    pooledMutableBlockPos.close();
                }
            }

        }
    }

    private boolean affectsFlow(FluidState fluidState) {
        return fluidState.isEmpty() || fluidState.getType().isSame(this);
    }

    protected boolean isSolidFace(BlockGetter blockGetter, BlockPos blockPos, Direction direction) {
        BlockState blockState = blockGetter.getBlockState(blockPos);
        FluidState fluidState = blockGetter.getFluidState(blockPos);
        if (fluidState.getType().isSame(this)) {
            return false;
        } else if (direction == Direction.UP) {
            return true;
        } else {
            return blockState.getMaterial() == Material.ICE ? false : blockState.isFaceSturdy(blockGetter, blockPos, direction);
        }
    }

    protected void spread(LevelAccessor levelAccessor, BlockPos blockPos, FluidState fluidState) {
        if (!fluidState.isEmpty()) {
            BlockState blockState = levelAccessor.getBlockState(blockPos);
            BlockPos blockPos2 = blockPos.below();
            BlockState blockState2 = levelAccessor.getBlockState(blockPos2);
            FluidState fluidState2 = this.getNewLiquid(levelAccessor, blockPos2, blockState2);
            if (this.canSpreadTo(levelAccessor, blockPos, blockState, Direction.DOWN, blockPos2, blockState2, levelAccessor.getFluidState(blockPos2), fluidState2.getType())) {
                this.spreadTo(levelAccessor, blockPos2, blockState2, Direction.DOWN, fluidState2);
                if (this.sourceNeighborCount(levelAccessor, blockPos) >= 3) {
                    this.spreadToSides(levelAccessor, blockPos, fluidState, blockState);
                }
            } else if (fluidState.isSource() || !this.isWaterHole(levelAccessor, fluidState2.getType(), blockPos, blockState, blockPos2, blockState2)) {
                this.spreadToSides(levelAccessor, blockPos, fluidState, blockState);
            }

        }
    }

    private void spreadToSides(LevelAccessor levelAccessor, BlockPos blockPos, FluidState fluidState, BlockState blockState) {
        int i = fluidState.getAmount() - this.getDropOff(levelAccessor);
        if ((Boolean)fluidState.getValue(FALLING)) {
            i = 7;
        }

        if (i > 0) {
            Map<Direction, FluidState> map = this.getSpread(levelAccessor, blockPos, blockState);
            Iterator var7 = map.entrySet().iterator();

            while(var7.hasNext()) {
                Map.Entry<Direction, FluidState> entry = (Map.Entry)var7.next();
                Direction direction = (Direction)entry.getKey();
                FluidState fluidState2 = (FluidState)entry.getValue();
                BlockPos blockPos2 = blockPos.relative(direction);
                BlockState blockState2 = levelAccessor.getBlockState(blockPos2);
                if (this.canSpreadTo(levelAccessor, blockPos, blockState, direction, blockPos2, blockState2, levelAccessor.getFluidState(blockPos2), fluidState2.getType())) {
                    this.spreadTo(levelAccessor, blockPos2, blockState2, direction, fluidState2);
                }
            }

        }
    }

    protected FluidState getNewLiquid(LevelReader levelReader, BlockPos blockPos, BlockState blockState) {
        int i = 0;
        int j = 0;
        Iterator var6 = Direction.Plane.HORIZONTAL.iterator();

        while(var6.hasNext()) {
            Direction direction = (Direction)var6.next();
            BlockPos blockPos2 = blockPos.relative(direction);
            BlockState blockState2 = levelReader.getBlockState(blockPos2);
            FluidState fluidState = blockState2.getFluidState();
            if (fluidState.getType().isSame(this) && this.canPassThroughWall(direction, levelReader, blockPos, blockState, blockPos2, blockState2)) {
                if (fluidState.isSource()) {
                    ++j;
                }

                i = Math.max(i, fluidState.getAmount());
            }
        }

        if (this.canConvertToSource() && j >= 2) {
            BlockState blockState3 = levelReader.getBlockState(blockPos.below());
            FluidState fluidState2 = blockState3.getFluidState();
            if (blockState3.getMaterial().isSolid() || this.isSourceBlockOfThisType(fluidState2)) {
                return this.getSource(false);
            }
        }

        BlockPos blockPos3 = blockPos.above();
        BlockState blockState4 = levelReader.getBlockState(blockPos3);
        FluidState fluidState3 = blockState4.getFluidState();
        if (!fluidState3.isEmpty() && fluidState3.getType().isSame(this) && this.canPassThroughWall(Direction.UP, levelReader, blockPos, blockState, blockPos3, blockState4)) {
            return this.getFlowing(8, true);
        } else {
            int k = i - this.getDropOff(levelReader);
            if (k <= 0) {
                return Fluids.EMPTY.defaultFluidState();
            } else {
                return this.getFlowing(k, false);
            }
        }
    }

    private boolean canPassThroughWall(Direction direction, BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, BlockPos blockPos2, BlockState blockState2) {
        Object2ByteLinkedOpenHashMap object2ByteLinkedOpenHashMap2;
        if (!blockState.getBlock().hasDynamicShape() && !blockState2.getBlock().hasDynamicShape()) {
            object2ByteLinkedOpenHashMap2 = (Object2ByteLinkedOpenHashMap)OCCLUSION_CACHE.get();
        } else {
            object2ByteLinkedOpenHashMap2 = null;
        }

        Block.BlockStatePairKey blockStatePairKey2;
        if (object2ByteLinkedOpenHashMap2 != null) {
            blockStatePairKey2 = new Block.BlockStatePairKey(blockState, blockState2, direction);
            byte b = object2ByteLinkedOpenHashMap2.getAndMoveToFirst(blockStatePairKey2);
            if (b != 127) {
                return b != 0;
            }
        } else {
            blockStatePairKey2 = null;
        }

        VoxelShape voxelShape = blockState.getCollisionShape(blockGetter, blockPos);
        VoxelShape voxelShape2 = blockState2.getCollisionShape(blockGetter, blockPos2);
        boolean bl = !Shapes.mergedFaceOccludes(voxelShape, voxelShape2, direction);
        if (object2ByteLinkedOpenHashMap2 != null) {
            if (object2ByteLinkedOpenHashMap2.size() == 200) {
                object2ByteLinkedOpenHashMap2.removeLastByte();
            }

            object2ByteLinkedOpenHashMap2.putAndMoveToFirst(blockStatePairKey2, (byte)(bl ? 1 : 0));
        }

        return bl;
    }

    public abstract Fluid getFlowing();

    public FluidState getFlowing(int i, boolean bl) {
        return (FluidState)((FluidState)this.getFlowing().defaultFluidState().setValue(LEVEL, i)).setValue(FALLING, bl);
    }

    public abstract Fluid getSource();

    public FluidState getSource(boolean bl) {
        return (FluidState)this.getSource().defaultFluidState().setValue(FALLING, bl);
    }

    protected abstract boolean canConvertToSource();

    protected void spreadTo(LevelAccessor levelAccessor, BlockPos blockPos, BlockState blockState, Direction direction, FluidState fluidState) {
        if (blockState.getBlock() instanceof LiquidBlockContainer) {
            ((LiquidBlockContainer)blockState.getBlock()).placeLiquid(levelAccessor, blockPos, blockState, fluidState);
        } else {
            if (!blockState.isAir()) {
                this.beforeDestroyingBlock(levelAccessor, blockPos, blockState);
            }

            levelAccessor.setBlock(blockPos, fluidState.createLegacyBlock(), 3);
        }

    }

    protected abstract void beforeDestroyingBlock(LevelAccessor var1, BlockPos var2, BlockState var3);

    private static short getCacheKey(BlockPos blockPos, BlockPos blockPos2) {
        int i = blockPos2.getX() - blockPos.getX();
        int j = blockPos2.getZ() - blockPos.getZ();
        return (short)((i + 128 & 255) << 8 | j + 128 & 255);
    }

    protected int getSlopeDistance(LevelReader levelReader, BlockPos blockPos, int i, Direction direction, BlockState blockState, BlockPos blockPos2, Short2ObjectMap<Pair<BlockState, FluidState>> short2ObjectMap, Short2BooleanMap short2BooleanMap) {
        int j = 1000;
        Iterator var10 = Direction.Plane.HORIZONTAL.iterator();

        while(var10.hasNext()) {
            Direction direction2 = (Direction)var10.next();
            if (direction2 != direction) {
                BlockPos blockPos3 = blockPos.relative(direction2);
                short s = getCacheKey(blockPos2, blockPos3);
                Pair<BlockState, FluidState> pair = (Pair)short2ObjectMap.computeIfAbsent(s, (ix) -> {
                    BlockState blockState = levelReader.getBlockState(blockPos3);
                    return Pair.of(blockState, blockState.getFluidState());
                });
                BlockState blockState2 = (BlockState)pair.getFirst();
                FluidState fluidState = (FluidState)pair.getSecond();
                if (this.canPassThrough(levelReader, this.getFlowing(), blockPos, blockState, direction2, blockPos3, blockState2, fluidState)) {
                    boolean bl = short2BooleanMap.computeIfAbsent(s, (ix) -> {
                        BlockPos blockPos2 = blockPos3.below();
                        BlockState blockState2x = levelReader.getBlockState(blockPos2);
                        return this.isWaterHole(levelReader, this.getFlowing(), blockPos3, blockState2, blockPos2, blockState2x);
                    });
                    if (bl) {
                        return i;
                    }

                    if (i < this.getSlopeFindDistance(levelReader)) {
                        int k = this.getSlopeDistance(levelReader, blockPos3, i + 1, direction2.getOpposite(), blockState2, blockPos2, short2ObjectMap, short2BooleanMap);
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

    private boolean canPassThrough(BlockGetter blockGetter, Fluid fluid, BlockPos blockPos, BlockState blockState, Direction direction, BlockPos blockPos2, BlockState blockState2, FluidState fluidState) {
        return !this.isSourceBlockOfThisType(fluidState) && this.canPassThroughWall(direction, blockGetter, blockPos, blockState, blockPos2, blockState2) && this.canHoldFluid(blockGetter, blockPos2, blockState2, fluid);
    }

    private boolean isSourceBlockOfThisType(FluidState fluidState) {
        return fluidState.getType().isSame(this) && fluidState.isSource();
    }

    protected abstract int getSlopeFindDistance(LevelReader var1);

    private int sourceNeighborCount(LevelReader levelReader, BlockPos blockPos) {
        int i = 0;
        Iterator var4 = Direction.Plane.HORIZONTAL.iterator();

        while(var4.hasNext()) {
            Direction direction = (Direction)var4.next();
            BlockPos blockPos2 = blockPos.relative(direction);
            FluidState fluidState = levelReader.getFluidState(blockPos2);
            if (this.isSourceBlockOfThisType(fluidState)) {
                ++i;
            }
        }

        return i;
    }

    protected Map<Direction, FluidState> getSpread(LevelReader levelReader, BlockPos blockPos, BlockState blockState) {
        int i = 1000;
        Map<Direction, FluidState> map = Maps.newEnumMap(Direction.class);
        Short2ObjectMap<Pair<BlockState, FluidState>> short2ObjectMap = new Short2ObjectOpenHashMap();
        Short2BooleanMap short2BooleanMap = new Short2BooleanOpenHashMap();
        Iterator var8 = Direction.Plane.HORIZONTAL.iterator();

        while(var8.hasNext()) {
            Direction direction = (Direction)var8.next();
            BlockPos blockPos2 = blockPos.relative(direction);
            short s = getCacheKey(blockPos, blockPos2);
            Pair<BlockState, FluidState> pair = (Pair)short2ObjectMap.computeIfAbsent(s, (ix) -> {
                BlockState blockState = levelReader.getBlockState(blockPos2);
                return Pair.of(blockState, blockState.getFluidState());
            });
            BlockState blockState2 = (BlockState)pair.getFirst();
            FluidState fluidState = (FluidState)pair.getSecond();
            FluidState fluidState2 = this.getNewLiquid(levelReader, blockPos2, blockState2);
            if (this.canPassThrough(levelReader, fluidState2.getType(), blockPos, blockState, direction, blockPos2, blockState2, fluidState)) {
                BlockPos blockPos3 = blockPos2.below();
                boolean bl = short2BooleanMap.computeIfAbsent(s, (ix) -> {
                    BlockState blockState2x = levelReader.getBlockState(blockPos3);
                    return this.isWaterHole(levelReader, this.getFlowing(), blockPos2, blockState2, blockPos3, blockState2x);
                });
                int k;
                if (bl) {
                    k = 0;
                } else {
                    k = this.getSlopeDistance(levelReader, blockPos2, 1, direction.getOpposite(), blockState2, blockPos, short2ObjectMap, short2BooleanMap);
                }

                if (k < i) {
                    map.clear();
                }

                if (k <= i) {
                    map.put(direction, fluidState2);
                    i = k;
                }
            }
        }

        return map;
    }

    private boolean canHoldFluid(BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, Fluid fluid) {
        Block block = blockState.getBlock();
        if (block instanceof LiquidBlockContainer) {
            return ((LiquidBlockContainer)block).canPlaceLiquid(blockGetter, blockPos, blockState, fluid);
        } else if (!(block instanceof DoorBlock) && !block.is(BlockTags.SIGNS) && block != Blocks.LADDER && block != Blocks.SUGAR_CANE && block != Blocks.BUBBLE_COLUMN) {
            Material material = blockState.getMaterial();
            if (material != Material.PORTAL && material != Material.STRUCTURAL_AIR && material != Material.WATER_PLANT && material != Material.REPLACEABLE_WATER_PLANT) {
                return !material.blocksMotion();
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    protected boolean canSpreadTo(BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, Direction direction, BlockPos blockPos2, BlockState blockState2, FluidState fluidState, Fluid fluid) {
        return fluidState.canBeReplacedWith(blockGetter, blockPos2, fluid, direction) && this.canPassThroughWall(direction, blockGetter, blockPos, blockState, blockPos2, blockState2) && this.canHoldFluid(blockGetter, blockPos2, blockState2, fluid);
    }

    protected abstract int getDropOff(LevelReader var1);

    protected int getSpreadDelay(Level level, BlockPos blockPos, FluidState fluidState, FluidState fluidState2) {
        return this.getTickDelay(level);
    }

    public void tick(Level level, BlockPos blockPos, FluidState fluidState) {
        if (!fluidState.isSource()) {
            FluidState fluidState2 = this.getNewLiquid(level, blockPos, level.getBlockState(blockPos));
            int i = this.getSpreadDelay(level, blockPos, fluidState, fluidState2);
            if (fluidState2.isEmpty()) {
                fluidState = fluidState2;
                level.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 3);
            } else if (!fluidState2.equals(fluidState)) {
                fluidState = fluidState2;
                BlockState blockState = fluidState2.createLegacyBlock();
                level.setBlock(blockPos, blockState, 2);
                level.getLiquidTicks().scheduleTick(blockPos, fluidState2.getType(), i);
                level.updateNeighborsAt(blockPos, blockState.getBlock());
            }
        }

        this.spread(level, blockPos, fluidState);
    }

    protected static int getLegacyLevel(FluidState fluidState) {
        return fluidState.isSource() ? 0 : 8 - Math.min(fluidState.getAmount(), 8) + ((Boolean)fluidState.getValue(FALLING) ? 8 : 0);
    }

    private static boolean hasSameAbove(FluidState fluidState, BlockGetter blockGetter, BlockPos blockPos) {
        return fluidState.getType().isSame(blockGetter.getFluidState(blockPos.above()).getType());
    }

    public float getHeight(FluidState fluidState, BlockGetter blockGetter, BlockPos blockPos) {
        return hasSameAbove(fluidState, blockGetter, blockPos) ? 1.0F : fluidState.getOwnHeight();
    }

    public float getOwnHeight(FluidState fluidState) {
        return (float)fluidState.getAmount() / 9.0F;
    }

    public VoxelShape getShape(FluidState fluidState, BlockGetter blockGetter, BlockPos blockPos) {
        return fluidState.getAmount() == 9 && hasSameAbove(fluidState, blockGetter, blockPos) ? Shapes.block() : (VoxelShape)this.shapes.computeIfAbsent(fluidState, (fluidStatex) -> {
            return Shapes.box(0.0, 0.0, 0.0, 1.0, (double)fluidStatex.getHeight(blockGetter, blockPos), 1.0);
        });
    }

    static {
        FALLING = BlockStateProperties.FALLING;
        LEVEL = BlockStateProperties.LEVEL_FLOWING;
        OCCLUSION_CACHE = ThreadLocal.withInitial(() -> {
            Object2ByteLinkedOpenHashMap<Block.BlockStatePairKey> object2ByteLinkedOpenHashMap = new Object2ByteLinkedOpenHashMap<Block.BlockStatePairKey>(200) {
                protected void rehash(int i) {
                }
            };
            object2ByteLinkedOpenHashMap.defaultReturnValue((byte)127);
            return object2ByteLinkedOpenHashMap;
        });
    }
}

