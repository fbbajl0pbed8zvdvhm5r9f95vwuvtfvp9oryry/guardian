package net.minecraft.world.level.block;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SculkSensorBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SculkSensorBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final int ACTIVE_TICKS = 40;
    public static final int COOLDOWN_TICKS = 1;
    public static final Object2IntMap<GameEvent> VIBRATION_STRENGTH_FOR_EVENT = Object2IntMaps.unmodifiable(
        Util.make(new Object2IntOpenHashMap<>(), object2IntOpenHashMap -> {
            object2IntOpenHashMap.put(GameEvent.STEP, 1);
            object2IntOpenHashMap.put(GameEvent.FLAP, 2);
            object2IntOpenHashMap.put(GameEvent.SWIM, 3);
            object2IntOpenHashMap.put(GameEvent.ELYTRA_FREE_FALL, 4);
            object2IntOpenHashMap.put(GameEvent.HIT_GROUND, 5);
            object2IntOpenHashMap.put(GameEvent.SPLASH, 6);
            object2IntOpenHashMap.put(GameEvent.WOLF_SHAKING, 6);
            object2IntOpenHashMap.put(GameEvent.MINECART_MOVING, 6);
            object2IntOpenHashMap.put(GameEvent.RING_BELL, 6);
            object2IntOpenHashMap.put(GameEvent.BLOCK_CHANGE, 6);
            object2IntOpenHashMap.put(GameEvent.PROJECTILE_SHOOT, 7);
            object2IntOpenHashMap.put(GameEvent.DRINKING_FINISH, 7);
            object2IntOpenHashMap.put(GameEvent.PRIME_FUSE, 7);
            object2IntOpenHashMap.put(GameEvent.PROJECTILE_LAND, 8);
            object2IntOpenHashMap.put(GameEvent.EAT, 8);
            object2IntOpenHashMap.put(GameEvent.MOB_INTERACT, 8);
            object2IntOpenHashMap.put(GameEvent.ENTITY_DAMAGED, 8);
            object2IntOpenHashMap.put(GameEvent.EQUIP, 9);
            object2IntOpenHashMap.put(GameEvent.SHEAR, 9);
            object2IntOpenHashMap.put(GameEvent.RAVAGER_ROAR, 9);
            object2IntOpenHashMap.put(GameEvent.BLOCK_CLOSE, 10);
            object2IntOpenHashMap.put(GameEvent.BLOCK_UNSWITCH, 10);
            object2IntOpenHashMap.put(GameEvent.BLOCK_UNPRESS, 10);
            object2IntOpenHashMap.put(GameEvent.BLOCK_DETACH, 10);
            object2IntOpenHashMap.put(GameEvent.DISPENSE_FAIL, 10);
            object2IntOpenHashMap.put(GameEvent.BLOCK_OPEN, 11);
            object2IntOpenHashMap.put(GameEvent.BLOCK_SWITCH, 11);
            object2IntOpenHashMap.put(GameEvent.BLOCK_PRESS, 11);
            object2IntOpenHashMap.put(GameEvent.BLOCK_ATTACH, 11);
            object2IntOpenHashMap.put(GameEvent.ENTITY_PLACE, 12);
            object2IntOpenHashMap.put(GameEvent.BLOCK_PLACE, 12);
            object2IntOpenHashMap.put(GameEvent.FLUID_PLACE, 12);
            object2IntOpenHashMap.put(GameEvent.ENTITY_KILLED, 13);
            object2IntOpenHashMap.put(GameEvent.BLOCK_DESTROY, 13);
            object2IntOpenHashMap.put(GameEvent.FLUID_PICKUP, 13);
            object2IntOpenHashMap.put(GameEvent.FISHING_ROD_REEL_IN, 14);
            object2IntOpenHashMap.put(GameEvent.CONTAINER_CLOSE, 14);
            object2IntOpenHashMap.put(GameEvent.PISTON_CONTRACT, 14);
            object2IntOpenHashMap.put(GameEvent.SHULKER_CLOSE, 14);
            object2IntOpenHashMap.put(GameEvent.PISTON_EXTEND, 15);
            object2IntOpenHashMap.put(GameEvent.CONTAINER_OPEN, 15);
            object2IntOpenHashMap.put(GameEvent.FISHING_ROD_CAST, 15);
            object2IntOpenHashMap.put(GameEvent.EXPLODE, 15);
            object2IntOpenHashMap.put(GameEvent.LIGHTNING_STRIKE, 15);
            object2IntOpenHashMap.put(GameEvent.SHULKER_OPEN, 15);
        })
    );
    public static final EnumProperty<SculkSensorPhase> PHASE = BlockStateProperties.SCULK_SENSOR_PHASE;
    public static final IntegerProperty POWER = BlockStateProperties.POWER;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    protected static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
    private final int listenerRange;

    public SculkSensorBlock(BlockBehaviour.Properties properties, int i) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(PHASE, SculkSensorPhase.INACTIVE).setValue(POWER, 0).setValue(WATERLOGGED, false));
        this.listenerRange = i;
    }

    public int getListenerRange() {
        return this.listenerRange;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos blockPos = context.getClickedPos();
        FluidState fluidState = context.getLevel().getFluidState(blockPos);
        return this.defaultBlockState().setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, Random rand) {
        if (getPhase(state) != SculkSensorPhase.ACTIVE) {
            if (getPhase(state) == SculkSensorPhase.COOLDOWN) {
                level.setBlock(pos, state.setValue(PHASE, SculkSensorPhase.INACTIVE), 3);
            }
        } else {
            deactivate(level, pos, state);
        }
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide() && !state.is(oldState.getBlock())) {
            if (state.getValue(POWER) > 0 && !level.getBlockTicks().hasScheduledTick(pos, this)) {
                level.setBlock(pos, state.setValue(POWER, 0), 18);
            }

            level.getBlockTicks().scheduleTick(new BlockPos(pos), state.getBlock(), 1);
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            if (getPhase(state) == SculkSensorPhase.ACTIVE) {
                updateNeighbours(level, pos);
            }

            super.onRemove(state, level, pos, newState, isMoving);
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        if (state.getValue(WATERLOGGED)) {
            level.getLiquidTicks().scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }

    private static void updateNeighbours(Level level, BlockPos blockPos) {
        level.updateNeighborsAt(blockPos, Blocks.SCULK_SENSOR);
        level.updateNeighborsAt(blockPos.relative(Direction.UP.getOpposite()), Blocks.SCULK_SENSOR);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new SculkSensorBlockEntity(blockPos, blockState);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> GameEventListener getListener(Level level, T blockEntity) {
        return blockEntity instanceof SculkSensorBlockEntity ? ((SculkSensorBlockEntity)blockEntity).getListener() : null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> blockEntityType) {
        return !level.isClientSide
            ? createTickerHelper(
                blockEntityType,
                BlockEntityType.SCULK_SENSOR,
                (levelx, blockPos, blockStatex, sculkSensorBlockEntity) -> sculkSensorBlockEntity.getListener().tick(levelx)
            )
            : null;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState blockState, BlockGetter blockAccess, BlockPos pos, Direction side) {
        return blockState.getValue(POWER);
    }

    public static SculkSensorPhase getPhase(BlockState blockState) {
        return blockState.getValue(PHASE);
    }

    public static boolean canActivate(BlockState blockState) {
        return getPhase(blockState) == SculkSensorPhase.INACTIVE;
    }

    public static void deactivate(Level level, BlockPos blockPos, BlockState blockState) {
        level.setBlock(blockPos, blockState.setValue(PHASE, SculkSensorPhase.COOLDOWN).setValue(POWER, 0), 3);
        level.getBlockTicks().scheduleTick(new BlockPos(blockPos), blockState.getBlock(), 1);
        if (!blockState.getValue(WATERLOGGED)) {
            level.playSound(null, blockPos, SoundEvents.SCULK_CLICKING_STOP, SoundSource.BLOCKS, 1.0F, level.random.nextFloat() * 0.2F + 0.8F);
        }

        updateNeighbours(level, blockPos);
    }

    public static void activate(Level level, BlockPos blockPos, BlockState blockState, int i) {
        level.setBlock(blockPos, blockState.setValue(PHASE, SculkSensorPhase.ACTIVE).setValue(POWER, i), 3);
        level.getBlockTicks().scheduleTick(new BlockPos(blockPos), blockState.getBlock(), 40);
        updateNeighbours(level, blockPos);
        if (!blockState.getValue(WATERLOGGED)) {
            level.playSound(
                null,
                blockPos.getX() + 0.5,
                blockPos.getY() + 0.5,
                blockPos.getZ() + 0.5,
                SoundEvents.SCULK_CLICKING,
                SoundSource.BLOCKS,
                1.0F,
                level.random.nextFloat() * 0.2F + 0.8F
            );
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, Random rand) {
        if (getPhase(state) == SculkSensorPhase.ACTIVE) {
            Direction direction = Direction.getRandom(rand);
            if (direction != Direction.UP && direction != Direction.DOWN) {
                double d = pos.getX() + 0.5 + (direction.getStepX() == 0 ? 0.5 - rand.nextDouble() : direction.getStepX() * 0.6);
                double e = pos.getY() + 0.25;
                double f = pos.getZ() + 0.5 + (direction.getStepZ() == 0 ? 0.5 - rand.nextDouble() : direction.getStepZ() * 0.6);
                double g = rand.nextFloat() * 0.04;
                level.addParticle(DustColorTransitionOptions.SCULK_TO_REDSTONE, d, e, f, 0.0, g, 0.0);
            }
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PHASE, POWER, WATERLOGGED);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState blockState, Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof SculkSensorBlockEntity sculkSensorBlockEntity) {
            return getPhase(blockState) == SculkSensorPhase.ACTIVE ? sculkSensorBlockEntity.getLastVibrationFrequency() : 0;
        } else {
            return 0;
        }
    }

    @Override
    public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
        return false;
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }
}

