package net.minecraft.fluid;

import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.Object2ByteLinkedOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2BooleanMap;
import it.unimi.dsi.fastutil.shorts.Short2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.LiquidBlockContainer;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public abstract class FlowingFluid extends Fluid {
    public static final BooleanProperty FALLING = Properties.FALLING;
    public static final IntegerProperty LEVEL = Properties.LEVEL_8;
    private static final ThreadLocal<Object2ByteLinkedOpenHashMap<Block.StatePair>> OCCLUSION_CACHE = ThreadLocal.withInitial(() -> {
        Object2ByteLinkedOpenHashMap<Block.StatePair> object2ByteLinkedOpenHashMap = new Object2ByteLinkedOpenHashMap<Block.StatePair>(200) {
            @Override
            protected void rehash(int i) {
            }
        };
        object2ByteLinkedOpenHashMap.defaultReturnValue((byte)127);
        return object2ByteLinkedOpenHashMap;
    });
    private final Map<FluidState, VoxelShape> f_80406769 = Maps.newIdentityHashMap();

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
        builder.add(FALLING);
    }

    @Override
    public Vec3d getFlow(BlockView blockView, BlockPos blockPos, FluidState fluidState) {
        double d = 0.0;
        double e = 0.0;

        try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                pooledMutable.set(blockPos).move(direction);
                FluidState fluidState2 = blockView.getFluidState(pooledMutable);
                if (this.canFlowInto(fluidState2)) {
                    float f = fluidState2.getHeight(blockView, pooledMutable);
                    float g = 0.0F;
                    if (f == 0.0F) {
                        if (!blockView.getBlockState(pooledMutable).getMaterial().blocksMovement()) {
                            BlockPos blockPos2 = pooledMutable.down();
                            FluidState fluidState3 = blockView.getFluidState(blockPos2);
                            if (this.canFlowInto(fluidState3)) {
                                f = fluidState3.getHeight(blockView, blockPos2);
                                if (f > 0.0F) {
                                    g = fluidState.getHeight(blockView, blockPos) - (f - 0.8888889F);
                                }
                            }
                        }
                    } else if (f > 0.0F) {
                        g = fluidState.getHeight(blockView, blockPos) - f;
                    }

                    if (g != 0.0F) {
                        d += direction.getOffsetX() * g;
                        e += direction.getOffsetZ() * g;
                    }
                }
            }

            Vec3d vec3d = new Vec3d(d, 0.0, e);
            if (fluidState.get(FALLING)) {
                for (Direction direction2 : Direction.Plane.HORIZONTAL) {
                    pooledMutable.set(blockPos).move(direction2);
                    if (this.isSolidFace(blockView, pooledMutable, direction2) || this.isSolidFace(blockView, pooledMutable.up(), direction2)) {
                        vec3d = vec3d.normalize().add(0.0, -6.0, 0.0);
                        break;
                    }
                }
            }

            return vec3d.normalize();
        }
    }

    private boolean canFlowInto(FluidState fluidState) {
        return fluidState.isEmpty() || fluidState.getFluid().is(this);
    }

    protected boolean isSolidFace(BlockView blockView, BlockPos blockPos, Direction direction) {
        BlockState blockState = blockView.getBlockState(blockPos);
        Block block = blockState.getBlock();
        FluidState fluidState = blockView.getFluidState(blockPos);
        if (fluidState.getFluid().is(this)) {
            return false;
        }

        if (direction == Direction.UP) {
            return true;
        }

        if (blockState.getMaterial() == Material.ICE) {
            return false;
        }

        boolean bl = Block.isExceptionForAttachment(block) || block instanceof StairsBlock;
        return !bl && Block.isFaceFull(blockState.getCollisionShape(blockView, blockPos), direction);
    }

    protected void spread(WorldAccess worldAccess, BlockPos blockPos, FluidState fluidState) {
        if (!fluidState.isEmpty()) {
            BlockState blockState = worldAccess.getBlockState(blockPos);
            BlockPos blockPos2 = blockPos.down();
            BlockState blockState2 = worldAccess.getBlockState(blockPos2);
            FluidState fluidState2 = this.getSpreadFluid(worldAccess, blockPos2, blockState2);
            if (this.canSpreadTo(
                worldAccess, blockPos, blockState, Direction.DOWN, blockPos2, blockState2, worldAccess.getFluidState(blockPos2), fluidState2.getFluid()
            )) {
                this.spreadTo(worldAccess, blockPos2, blockState2, Direction.DOWN, fluidState2);
                if (this.findNeighborSources(worldAccess, blockPos) >= 3) {
                    this.spreadToSides(worldAccess, blockPos, fluidState, blockState);
                }
            } else if (fluidState.isSource() || !this.canFlowDownInto(worldAccess, fluidState2.getFluid(), blockPos, blockState, blockPos2, blockState2)) {
                this.spreadToSides(worldAccess, blockPos, fluidState, blockState);
            }
        }
    }

    private void spreadToSides(WorldAccess worldAccess, BlockPos blockPos, FluidState fluidState, BlockState blockState) {
        int i = fluidState.getLevel() - this.getLevelDrop(worldAccess);
        if (fluidState.get(FALLING)) {
            i = 7;
        }

        if (i > 0) {
            Map<Direction, FluidState> map = this.getSpread(worldAccess, blockPos, blockState);

            for (Entry<Direction, FluidState> entry : map.entrySet()) {
                Direction direction = entry.getKey();
                FluidState fluidState2 = entry.getValue();
                BlockPos blockPos2 = blockPos.offset(direction);
                BlockState blockState2 = worldAccess.getBlockState(blockPos2);
                if (this.canSpreadTo(
                    worldAccess, blockPos, blockState, direction, blockPos2, blockState2, worldAccess.getFluidState(blockPos2), fluidState2.getFluid()
                )) {
                    this.spreadTo(worldAccess, blockPos2, blockState2, direction, fluidState2);
                }
            }
        }
    }

    protected FluidState getSpreadFluid(WorldView worldView, BlockPos blockPos, BlockState blockState) {
        int i = 0;
        int j = 0;

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(direction);
            BlockState blockState2 = worldView.getBlockState(blockPos2);
            FluidState fluidState = blockState2.getFluidState();
            if (fluidState.getFluid().is(this) && this.canFlowInto(direction, worldView, blockPos, blockState, blockPos2, blockState2)) {
                if (fluidState.isSource()) {
                    j++;
                }

                i = Math.max(i, fluidState.getLevel());
            }
        }

        if (this.canConvertToSource() && j >= 2) {
            BlockState blockState3 = worldView.getBlockState(blockPos.down());
            FluidState fluidState2 = blockState3.getFluidState();
            if (blockState3.getMaterial().isSolid() || this.isSourceOfThisType(fluidState2)) {
                return this.asSource(false);
            }
        }

        BlockPos blockPos3 = blockPos.up();
        BlockState blockState4 = worldView.getBlockState(blockPos3);
        FluidState fluidState3 = blockState4.getFluidState();
        if (!fluidState3.isEmpty()
            && fluidState3.getFluid().is(this)
            && this.canFlowInto(Direction.UP, worldView, blockPos, blockState, blockPos3, blockState4)) {
            return this.asFlowing(8, true);
        }

        int k = i - this.getLevelDrop(worldView);
        return k <= 0 ? Fluids.EMPTY.defaultState() : this.asFlowing(k, false);
    }

    private boolean canFlowInto(Direction direction, BlockView blockView, BlockPos blockPos, BlockState blockState, BlockPos blockPos2, BlockState blockState2) {
        Object2ByteLinkedOpenHashMap<Block.StatePair> object2ByteLinkedOpenHashMap2;
        if (!blockState.getBlock().hasDynamicShape() && !blockState2.getBlock().hasDynamicShape()) {
            object2ByteLinkedOpenHashMap2 = OCCLUSION_CACHE.get();
        } else {
            object2ByteLinkedOpenHashMap2 = null;
        }

        Block.StatePair statePair;
        if (object2ByteLinkedOpenHashMap2 != null) {
            statePair = new Block.StatePair(blockState, blockState2, direction);
            byte b = object2ByteLinkedOpenHashMap2.getAndMoveToFirst(statePair);
            if (b != 127) {
                return b != 0;
            }
        } else {
            statePair = null;
        }

        VoxelShape voxelShape = blockState.getCollisionShape(blockView, blockPos);
        VoxelShape voxelShape2 = blockState2.getCollisionShape(blockView, blockPos2);
        boolean bl = !VoxelShapes.adjacentSidesCoverSquare(voxelShape, voxelShape2, direction);
        if (object2ByteLinkedOpenHashMap2 != null) {
            if (object2ByteLinkedOpenHashMap2.size() == 200) {
                object2ByteLinkedOpenHashMap2.removeLastByte();
            }

            object2ByteLinkedOpenHashMap2.putAndMoveToFirst(statePair, (byte)(bl ? 1 : 0));
        }

        return bl;
    }

    public abstract Fluid asFlowing();

    public FluidState asFlowing(int i, boolean bl) {
        return this.asFlowing().defaultState().set(LEVEL, i).set(FALLING, bl);
    }

    public abstract Fluid asSource();

    public FluidState asSource(boolean bl) {
        return this.asSource().defaultState().set(FALLING, bl);
    }

    protected abstract boolean canConvertToSource();

    protected void spreadTo(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, Direction direction, FluidState fluidState) {
        if (blockState.getBlock() instanceof LiquidBlockContainer) {
            ((LiquidBlockContainer)blockState.getBlock()).placeLiquid(worldAccess, blockPos, blockState, fluidState);
        } else {
            if (!blockState.isAir()) {
                this.beforeBreakBlock(worldAccess, blockPos, blockState);
            }

            worldAccess.setBlockState(blockPos, fluidState.getLegacyBlockState(), 3);
        }
    }

    protected abstract void beforeBreakBlock(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState);

    private static short getCacheKey(BlockPos blockPos, BlockPos blockPos2) {
        int i = blockPos2.getX() - blockPos.getX();
        int j = blockPos2.getZ() - blockPos.getZ();
        return (short)((i + 128 & 0xFF) << 8 | j + 128 & 0xFF);
    }

    protected int findDistanceToSlope(
        WorldView worldView,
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
                BlockPos blockPos3 = blockPos.offset(direction2);
                short s = getCacheKey(blockPos2, blockPos3);
                Pair<BlockState, FluidState> pair = short2ObjectMap.computeIfAbsent(s, ix -> {
                    BlockState blockStatex = worldView.getBlockState(blockPos3);
                    return Pair.of(blockStatex, blockStatex.getFluidState());
                });
                BlockState blockState2 = pair.getFirst();
                FluidState fluidState = pair.getSecond();
                if (this.canFlowThrough(worldView, this.asFlowing(), blockPos, blockState, direction2, blockPos3, blockState2, fluidState)) {
                    boolean bl = short2BooleanMap.computeIfAbsent(s, ix -> {
                        BlockPos blockPos2x = blockPos3.down();
                        BlockState blockState2x = worldView.getBlockState(blockPos2x);
                        return this.canFlowDownInto(worldView, this.asFlowing(), blockPos3, blockState2, blockPos2x, blockState2x);
                    });
                    if (bl) {
                        return i;
                    }

                    if (i < this.getSlopeFindDistance(worldView)) {
                        int k = this.findDistanceToSlope(
                            worldView, blockPos3, i + 1, direction2.getOpposite(), blockState2, blockPos2, short2ObjectMap, short2BooleanMap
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

    private boolean canFlowDownInto(BlockView blockView, Fluid fluid, BlockPos blockPos, BlockState blockState, BlockPos blockPos2, BlockState blockState2) {
        if (!this.canFlowInto(Direction.DOWN, blockView, blockPos, blockState, blockPos2, blockState2)) {
            return false;
        } else {
            return blockState2.getFluidState().getFluid().is(this) ? true : this.canHoldFluid(blockView, blockPos2, blockState2, fluid);
        }
    }

    private boolean canFlowThrough(
        BlockView blockView,
        Fluid fluid,
        BlockPos blockPos,
        BlockState blockState,
        Direction direction,
        BlockPos blockPos2,
        BlockState blockState2,
        FluidState fluidState
    ) {
        return !this.isSourceOfThisType(fluidState)
            && this.canFlowInto(direction, blockView, blockPos, blockState, blockPos2, blockState2)
            && this.canHoldFluid(blockView, blockPos2, blockState2, fluid);
    }

    private boolean isSourceOfThisType(FluidState fluidState) {
        return fluidState.getFluid().is(this) && fluidState.isSource();
    }

    protected abstract int getSlopeFindDistance(WorldView worldView);

    private int findNeighborSources(WorldView worldView, BlockPos blockPos) {
        int i = 0;

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(direction);
            FluidState fluidState = worldView.getFluidState(blockPos2);
            if (this.isSourceOfThisType(fluidState)) {
                i++;
            }
        }

        return i;
    }

    protected Map<Direction, FluidState> getSpread(WorldView worldView, BlockPos blockPos, BlockState blockState) {
        int i = 1000;
        Map<Direction, FluidState> map = Maps.newEnumMap(Direction.class);
        Short2ObjectMap<Pair<BlockState, FluidState>> short2ObjectMap = new Short2ObjectOpenHashMap<>();
        Short2BooleanMap short2BooleanMap = new Short2BooleanOpenHashMap();

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(direction);
            short s = getCacheKey(blockPos, blockPos2);
            Pair<BlockState, FluidState> pair = short2ObjectMap.computeIfAbsent(s, ix -> {
                BlockState blockStatex = worldView.getBlockState(blockPos2);
                return Pair.of(blockStatex, blockStatex.getFluidState());
            });
            BlockState blockState2 = pair.getFirst();
            FluidState fluidState = pair.getSecond();
            FluidState fluidState2 = this.getSpreadFluid(worldView, blockPos2, blockState2);
            if (this.canFlowThrough(worldView, fluidState2.getFluid(), blockPos, blockState, direction, blockPos2, blockState2, fluidState)) {
                BlockPos blockPos3 = blockPos2.down();
                boolean bl = short2BooleanMap.computeIfAbsent(s, ix -> {
                    BlockState blockState2x = worldView.getBlockState(blockPos3);
                    return this.canFlowDownInto(worldView, this.asFlowing(), blockPos2, blockState2, blockPos3, blockState2x);
                });
                int j;
                if (bl) {
                    j = 0;
                } else {
                    j = this.findDistanceToSlope(worldView, blockPos2, 1, direction.getOpposite(), blockState2, blockPos, short2ObjectMap, short2BooleanMap);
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

    private boolean canHoldFluid(BlockView blockView, BlockPos blockPos, BlockState blockState, Fluid fluid) {
        Block block = blockState.getBlock();
        if (block instanceof LiquidBlockContainer) {
            return ((LiquidBlockContainer)block).canPlaceLiquid(blockView, blockPos, blockState, fluid);
        } else if (!(block instanceof DoorBlock)
            && !block.is(BlockTags.SIGNS)
            && block != Blocks.LADDER
            && block != Blocks.REEDS
            && block != Blocks.BUBBLE_COLUMN) {
            Material material = blockState.getMaterial();
            return material != Material.PORTAL
                    && material != Material.STRUCTURE_VOID
                    && material != Material.WATER_PLANT
                    && material != Material.REPLACEABLE_WATER_PLANT
                ? !material.blocksMovement()
                : false;
        } else {
            return false;
        }
    }

    protected boolean canSpreadTo(
        BlockView blockView,
        BlockPos blockPos,
        BlockState blockState,
        Direction direction,
        BlockPos blockPos2,
        BlockState blockState2,
        FluidState fluidState,
        Fluid fluid
    ) {
        return fluidState.canBeReplaced(blockView, blockPos2, fluid, direction)
            && this.canFlowInto(direction, blockView, blockPos, blockState, blockPos2, blockState2)
            && this.canHoldFluid(blockView, blockPos2, blockState2, fluid);
    }

    protected abstract int getLevelDrop(WorldView worldView);

    protected int getSpreadDelay(World world, BlockPos blockPos, FluidState fluidState, FluidState fluidState2) {
        return this.getTickRate(world);
    }

    @Override
    public void tick(World world, BlockPos blockPos, FluidState fluidState) {
        if (!fluidState.isSource()) {
            FluidState fluidState2 = this.getSpreadFluid(world, blockPos, world.getBlockState(blockPos));
            int i = this.getSpreadDelay(world, blockPos, fluidState, fluidState2);
            if (fluidState2.isEmpty()) {
                fluidState = fluidState2;
                world.setBlockState(blockPos, Blocks.AIR.defaultState(), 3);
            } else if (!fluidState2.equals(fluidState)) {
                fluidState = fluidState2;
                BlockState blockState = fluidState.getLegacyBlockState();
                world.setBlockState(blockPos, blockState, 2);
                world.getFluidTicks().scheduleTick(blockPos, fluidState.getFluid(), i);
                world.updateNeighbors(blockPos, blockState.getBlock());
            }
        }

        this.spread(world, blockPos, fluidState);
    }

    protected static int getLegacyLevel(FluidState fluidState) {
        return fluidState.isSource() ? 0 : 8 - Math.min(fluidState.getLevel(), 8) + (fluidState.get(FALLING) ? 8 : 0);
    }

    private static boolean m_50081546(FluidState fluidState, BlockView blockView, BlockPos blockPos) {
        return fluidState.getFluid().is(blockView.getFluidState(blockPos.up()).getFluid());
    }

    @Override
    public float getHeight(FluidState fluidState, BlockView blockView, BlockPos blockPos) {
        return m_50081546(fluidState, blockView, blockPos) ? 1.0F : fluidState.getLevel() / 9.0F;
    }

    @Override
    public VoxelShape m_42859791(FluidState fluidState, BlockView blockView, BlockPos blockPos) {
        return fluidState.getLevel() == 9 && m_50081546(fluidState, blockView, blockPos)
            ? VoxelShapes.block()
            : this.f_80406769
                .computeIfAbsent(fluidState, fluidStatex -> VoxelShapes.block(0.0, 0.0, 0.0, 1.0, fluidStatex.getHeight(blockView, blockPos), 1.0));
    }
}

