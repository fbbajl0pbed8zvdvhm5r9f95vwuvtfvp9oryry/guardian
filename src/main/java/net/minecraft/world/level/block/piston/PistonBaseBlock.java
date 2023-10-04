package net.minecraft.world.level.block.piston;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PistonBaseBlock extends DirectionalBlock {
    public static final MapCodec<PistonBaseBlock> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
        return instance.group(Codec.BOOL.fieldOf("sticky").forGetter((pistonBaseBlock) -> {
            return pistonBaseBlock.isSticky;
        }), propertiesCodec()).apply(instance, (BiFunction)(PistonBaseBlock::new));
    });
    public static final BooleanProperty EXTENDED;
    public static final int TRIGGER_EXTEND = 0;
    public static final int TRIGGER_CONTRACT = 1;
    public static final int TRIGGER_DROP = 2;
    public static final float PLATFORM_THICKNESS = 4.0F;
    protected static final VoxelShape EAST_AABB;
    protected static final VoxelShape WEST_AABB;
    protected static final VoxelShape SOUTH_AABB;
    protected static final VoxelShape NORTH_AABB;
    protected static final VoxelShape UP_AABB;
    protected static final VoxelShape DOWN_AABB;
    private final boolean isSticky;

    public MapCodec<PistonBaseBlock> codec() {
        return CODEC;
    }

    public PistonBaseBlock(boolean bl, BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(EXTENDED, false));
        this.isSticky = bl;
    }

    public VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        if ((Boolean)blockState.getValue(EXTENDED)) {
            switch ((Direction)blockState.getValue(FACING)) {
                case DOWN:
                    return DOWN_AABB;
                case UP:
                default:
                    return UP_AABB;
                case NORTH:
                    return NORTH_AABB;
                case SOUTH:
                    return SOUTH_AABB;
                case WEST:
                    return WEST_AABB;
                case EAST:
                    return EAST_AABB;
            }
        } else {
            return Shapes.block();
        }
    }

    public void setPlacedBy(Level level, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        if (!level.isClientSide) {
            this.checkIfExtend(level, blockPos, blockState);
        }

    }

    public void neighborChanged(BlockState blockState, Level level, BlockPos blockPos, Block block, BlockPos blockPos2, boolean bl) {
        if (!level.isClientSide) {
            this.checkIfExtend(level, blockPos, blockState);
        }

    }

    public void onPlace(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (!blockState2.is(blockState.getBlock())) {
            if (!level.isClientSide && level.getBlockEntity(blockPos) == null) {
                this.checkIfExtend(level, blockPos, blockState);
            }

        }
    }

    public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
        return (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, blockPlaceContext.getNearestLookingDirection().getOpposite())).setValue(EXTENDED, false);
    }

    private void checkIfExtend(Level level, BlockPos blockPos, BlockState blockState) {
        Direction direction = (Direction)blockState.getValue(FACING);
        boolean bl = this.getNeighborSignal(level, blockPos, direction);
        if (bl && !(Boolean)blockState.getValue(EXTENDED)) {
            if ((new PistonStructureResolver(level, blockPos, direction, true)).resolve()) {
                level.blockEvent(blockPos, this, 0, direction.get3DDataValue());
            }
        } else if (!bl && (Boolean)blockState.getValue(EXTENDED)) {
            BlockPos blockPos2 = blockPos.relative((Direction)direction, 2);
            BlockState blockState2 = level.getBlockState(blockPos2);
            int i = 1;
            if (blockState2.is(Blocks.MOVING_PISTON) && blockState2.getValue(FACING) == direction) {
                BlockEntity blockEntity = level.getBlockEntity(blockPos2);
                if (blockEntity instanceof PistonMovingBlockEntity) {
                    PistonMovingBlockEntity pistonMovingBlockEntity = (PistonMovingBlockEntity)blockEntity;
                    if (pistonMovingBlockEntity.isExtending() && (pistonMovingBlockEntity.getProgress(0.0F) < 0.5F || level.getGameTime() == pistonMovingBlockEntity.getLastTicked() || ((ServerLevel)level).isHandlingTick())) {
                        i = 2;
                    }
                }
            }

            level.blockEvent(blockPos, this, i, direction.get3DDataValue());
        }

    }

    private boolean getNeighborSignal(SignalGetter signalGetter, BlockPos blockPos, Direction direction) {
        Direction[] var4 = Direction.values();
        int var5 = var4.length;

        int var6;
        for(var6 = 0; var6 < var5; ++var6) {
            Direction direction2 = var4[var6];
            if (direction2 != direction && signalGetter.hasSignal(blockPos.relative(direction2), direction2)) {
                return true;
            }
        }

        if (signalGetter.hasSignal(blockPos, Direction.DOWN)) {
            return true;
        } else {
            BlockPos blockPos2 = blockPos.above();
            Direction[] var10 = Direction.values();
            var6 = var10.length;

            for(int var11 = 0; var11 < var6; ++var11) {
                Direction direction3 = var10[var11];
                if (direction3 != Direction.DOWN && signalGetter.hasSignal(blockPos2.relative(direction3), direction3)) {
                    return true;
                }
            }

            return false;
        }
    }

    public boolean triggerEvent(BlockState blockState, Level level, BlockPos blockPos, int i, int j) {
        Direction direction = (Direction)blockState.getValue(FACING);
        BlockState blockState2 = (BlockState)blockState.setValue(EXTENDED, true);
        if (!level.isClientSide) {
            boolean bl = this.getNeighborSignal(level, blockPos, direction);
            if (bl && (i == 1 || i == 2)) {
                level.setBlock(blockPos, blockState2, 2);
                return false;
            }

            if (!bl && i == 0) {
                return false;
            }
        }

        if (i == 0) {
            if (!this.moveBlocks(level, blockPos, direction, true)) {
                return false;
            }

            level.setBlock(blockPos, blockState2, 67);
            level.playSound((Player)null, (BlockPos)blockPos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.5F, level.random.nextFloat() * 0.25F + 0.6F);
            level.gameEvent(GameEvent.BLOCK_ACTIVATE, blockPos, GameEvent.Context.of(blockState2));
        } else if (i == 1 || i == 2) {
            BlockEntity blockEntity = level.getBlockEntity(blockPos.relative(direction));
            if (blockEntity instanceof PistonMovingBlockEntity) {
                ((PistonMovingBlockEntity)blockEntity).finalTick();
            }

            BlockState blockState3 = (BlockState)((BlockState)Blocks.MOVING_PISTON.defaultBlockState().setValue(MovingPistonBlock.FACING, direction)).setValue(MovingPistonBlock.TYPE, this.isSticky ? PistonType.STICKY : PistonType.DEFAULT);
            level.setBlock(blockPos, blockState3, 20);
            level.setBlockEntity(MovingPistonBlock.newMovingBlockEntity(blockPos, blockState3, (BlockState)this.defaultBlockState().setValue(FACING, Direction.from3DDataValue(j & 7)), direction, false, true));
            level.blockUpdated(blockPos, blockState3.getBlock());
            blockState3.updateNeighbourShapes(level, blockPos, 2);
            if (this.isSticky) {
                BlockPos blockPos2 = blockPos.offset(direction.getStepX() * 2, direction.getStepY() * 2, direction.getStepZ() * 2);
                BlockState blockState4 = level.getBlockState(blockPos2);
                boolean bl2 = false;
                if (blockState4.is(Blocks.MOVING_PISTON)) {
                    BlockEntity blockEntity2 = level.getBlockEntity(blockPos2);
                    if (blockEntity2 instanceof PistonMovingBlockEntity) {
                        PistonMovingBlockEntity pistonMovingBlockEntity = (PistonMovingBlockEntity)blockEntity2;
                        if (pistonMovingBlockEntity.getDirection() == direction && pistonMovingBlockEntity.isExtending()) {
                            pistonMovingBlockEntity.finalTick();
                            bl2 = true;
                        }
                    }
                }

                if (!bl2) {
                    if (i != 1 || blockState4.isAir() || !isPushable(blockState4, level, blockPos2, direction.getOpposite(), false, direction) || blockState4.getPistonPushReaction() != PushReaction.NORMAL && !blockState4.is(Blocks.PISTON) && !blockState4.is(Blocks.STICKY_PISTON)) {
                        level.removeBlock(blockPos.relative(direction), false);
                    } else {
                        this.moveBlocks(level, blockPos, direction, false);
                    }
                }
            } else {
                level.removeBlock(blockPos.relative(direction), false);
            }

            level.playSound((Player)null, (BlockPos)blockPos, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.5F, level.random.nextFloat() * 0.15F + 0.6F);
            level.gameEvent(GameEvent.BLOCK_DEACTIVATE, blockPos, GameEvent.Context.of(blockState3));
        }

        return true;
    }

    public static boolean isPushable(BlockState blockState, Level level, BlockPos blockPos, Direction direction, boolean bl, Direction direction2) {
        if (blockPos.getY() >= level.getMinBuildHeight() && blockPos.getY() <= level.getMaxBuildHeight() - 1 && level.getWorldBorder().isWithinBounds(blockPos)) {
            if (blockState.isAir()) {
                return true;
            } else if (!blockState.is(Blocks.OBSIDIAN) && !blockState.is(Blocks.CRYING_OBSIDIAN) && !blockState.is(Blocks.RESPAWN_ANCHOR) && !blockState.is(Blocks.REINFORCED_DEEPSLATE)) {
                if (direction == Direction.DOWN && blockPos.getY() == level.getMinBuildHeight()) {
                    return false;
                } else if (direction == Direction.UP && blockPos.getY() == level.getMaxBuildHeight() - 1) {
                    return false;
                } else {
                    if (!blockState.is(Blocks.PISTON) && !blockState.is(Blocks.STICKY_PISTON)) {
                        if (blockState.getDestroySpeed(level, blockPos) == -1.0F) {
                            return false;
                        }

                        switch (blockState.getPistonPushReaction()) {
                            case BLOCK:
                                return false;
                            case DESTROY:
                                return bl;
                            case PUSH_ONLY:
                                return direction == direction2;
                        }
                    } else if ((Boolean)blockState.getValue(EXTENDED)) {
                        return false;
                    }

                    return !blockState.hasBlockEntity();
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private boolean moveBlocks(Level level, BlockPos blockPos, Direction direction, boolean bl) {
        BlockPos blockPos2 = blockPos.relative(direction);
        if (!bl && level.getBlockState(blockPos2).is(Blocks.PISTON_HEAD)) {
            level.setBlock(blockPos2, Blocks.AIR.defaultBlockState(), 20);
        }

        PistonStructureResolver pistonStructureResolver = new PistonStructureResolver(level, blockPos, direction, bl);
        if (!pistonStructureResolver.resolve()) {
            return false;
        } else {
            Map<BlockPos, BlockState> map = Maps.newHashMap();
            List<BlockPos> list = pistonStructureResolver.getToPush();
            List<BlockState> list2 = Lists.newArrayList();
            Iterator var10 = list.iterator();

            while(var10.hasNext()) {
                BlockPos blockPos3 = (BlockPos)var10.next();
                BlockState blockState = level.getBlockState(blockPos3);
                list2.add(blockState);
                map.put(blockPos3, blockState);
            }

            List<BlockPos> list3 = pistonStructureResolver.getToDestroy();
            BlockState[] blockStates = new BlockState[list.size() + list3.size()];
            Direction direction2 = bl ? direction : direction.getOpposite();
            int i = 0;

            int k;
            BlockPos blockPos5;
            BlockState blockState9;
            for(k = list3.size() - 1; k >= 0; --k) {
                blockPos5 = (BlockPos)list3.get(k);
                blockState9 = level.getBlockState(blockPos5);
                BlockEntity blockEntity = blockState9.hasBlockEntity() ? level.getBlockEntity(blockPos5) : null;
                dropResources(blockState9, level, blockPos5, blockEntity);
                level.setBlock(blockPos5, Blocks.AIR.defaultBlockState(), 18);
                level.gameEvent(GameEvent.BLOCK_DESTROY, blockPos5, GameEvent.Context.of(blockState9));
                if (!blockState9.is(BlockTags.FIRE)) {
                    level.addDestroyBlockEffect(blockPos5, blockState9);
                }

                blockStates[i++] = blockState9;
            }

            for(k = list.size() - 1; k >= 0; --k) {
                blockPos5 = (BlockPos)list.get(k);
                blockState9 = level.getBlockState(blockPos5);
                blockPos5 = blockPos5.relative(direction2);
                map.remove(blockPos5);
                BlockState blockState4 = (BlockState)Blocks.MOVING_PISTON.defaultBlockState().setValue(FACING, direction);
                level.setBlock(blockPos5, blockState4, 68);
                level.setBlockEntity(MovingPistonBlock.newMovingBlockEntity(blockPos5, blockState4, (BlockState)list2.get(k), direction, bl, false));
                blockStates[i++] = blockState9;
            }

            if (bl) {
                PistonType pistonType = this.isSticky ? PistonType.STICKY : PistonType.DEFAULT;
                BlockState blockState5 = (BlockState)((BlockState)Blocks.PISTON_HEAD.defaultBlockState().setValue(PistonHeadBlock.FACING, direction)).setValue(PistonHeadBlock.TYPE, pistonType);
                blockState9 = (BlockState)((BlockState)Blocks.MOVING_PISTON.defaultBlockState().setValue(MovingPistonBlock.FACING, direction)).setValue(MovingPistonBlock.TYPE, this.isSticky ? PistonType.STICKY : PistonType.DEFAULT);
                map.remove(blockPos2);
                level.setBlock(blockPos2, blockState9, 68);
                level.setBlockEntity(MovingPistonBlock.newMovingBlockEntity(blockPos2, blockState9, blockState5, direction, true, true));
            }

            BlockState blockState7 = Blocks.AIR.defaultBlockState();
            Iterator var25 = map.keySet().iterator();

            while(var25.hasNext()) {
                BlockPos blockPos6 = (BlockPos)var25.next();
                level.setBlock(blockPos6, blockState7, 82);
            }

            var25 = map.entrySet().iterator();

            BlockPos blockPos8;
            while(var25.hasNext()) {
                Map.Entry<BlockPos, BlockState> entry = (Map.Entry)var25.next();
                blockPos8 = (BlockPos)entry.getKey();
                BlockState blockState8 = (BlockState)entry.getValue();
                blockState8.updateIndirectNeighbourShapes(level, blockPos8, 2);
                blockState7.updateNeighbourShapes(level, blockPos8, 2);
                blockState7.updateIndirectNeighbourShapes(level, blockPos8, 2);
            }

            i = 0;

            int m;
            for(m = list3.size() - 1; m >= 0; --m) {
                blockState9 = blockStates[i++];
                blockPos8 = (BlockPos)list3.get(m);
                blockState9.updateIndirectNeighbourShapes(level, blockPos8, 2);
                level.updateNeighborsAt(blockPos8, blockState9.getBlock());
            }

            for(m = list.size() - 1; m >= 0; --m) {
                level.updateNeighborsAt((BlockPos)list.get(m), blockStates[i++].getBlock());
            }

            if (bl) {
                level.updateNeighborsAt(blockPos2, Blocks.PISTON_HEAD);
            }

            return true;
        }
    }

    public BlockState rotate(BlockState blockState, Rotation rotation) {
        return (BlockState)blockState.setValue(FACING, rotation.rotate((Direction)blockState.getValue(FACING)));
    }

    public BlockState mirror(BlockState blockState, Mirror mirror) {
        return blockState.rotate(mirror.getRotation((Direction)blockState.getValue(FACING)));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, EXTENDED);
    }

    public boolean useShapeForLightOcclusion(BlockState blockState) {
        return (Boolean)blockState.getValue(EXTENDED);
    }

    public boolean isPathfindable(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, PathComputationType pathComputationType) {
        return false;
    }

    static {
        EXTENDED = BlockStateProperties.EXTENDED;
        EAST_AABB = Block.box(0.0, 0.0, 0.0, 12.0, 16.0, 16.0);
        WEST_AABB = Block.box(4.0, 0.0, 0.0, 16.0, 16.0, 16.0);
        SOUTH_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 12.0);
        NORTH_AABB = Block.box(0.0, 0.0, 4.0, 16.0, 16.0, 16.0);
        UP_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0);
        DOWN_AABB = Block.box(0.0, 4.0, 0.0, 16.0, 16.0, 16.0);
    }
}

