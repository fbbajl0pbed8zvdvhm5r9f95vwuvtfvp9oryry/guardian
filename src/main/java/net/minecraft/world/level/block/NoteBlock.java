package net.minecraft.world.level.block;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

public class NoteBlock extends Block {
    public static final EnumProperty<NoteBlockInstrument> INSTRUMENT;
    public static final BooleanProperty POWERED;
    public static final IntegerProperty NOTE;
    public static final int NOTE_VOLUME = 3;

    public NoteBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(INSTRUMENT, NoteBlockInstrument.HARP)).setValue(NOTE, 0)).setValue(POWERED, false));
    }

    private static boolean isFeatureFlagEnabled(LevelAccessor levelAccessor) {
        return levelAccessor.enabledFeatures().contains(FeatureFlags.UPDATE_1_20);
    }

    private BlockState setInstrument(LevelAccessor levelAccessor, BlockPos blockPos, BlockState blockState) {
        if (isFeatureFlagEnabled(levelAccessor)) {
            BlockState blockState2 = levelAccessor.getBlockState(blockPos.above());
            return (BlockState)blockState.setValue(INSTRUMENT, (NoteBlockInstrument)NoteBlockInstrument.byStateAbove(blockState2).orElseGet(() -> {
                return NoteBlockInstrument.byStateBelow(levelAccessor.getBlockState(blockPos.below()));
            }));
        } else {
            return (BlockState)blockState.setValue(INSTRUMENT, NoteBlockInstrument.byStateBelow(levelAccessor.getBlockState(blockPos.below())));
        }
    }

    public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
        return this.setInstrument(blockPlaceContext.getLevel(), blockPlaceContext.getClickedPos(), this.defaultBlockState());
    }

    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos2) {
        boolean bl = isFeatureFlagEnabled(levelAccessor) ? direction.getAxis() == Direction.Axis.Y : direction == Direction.DOWN;
        return bl ? this.setInstrument(levelAccessor, blockPos, blockState) : super.updateShape(blockState, direction, blockState2, levelAccessor, blockPos, blockPos2);
    }

    public void neighborChanged(BlockState blockState, Level level, BlockPos blockPos, Block block, BlockPos blockPos2, boolean bl) {
        boolean bl2 = level.hasNeighborSignal(blockPos);
        if (bl2 != (Boolean)blockState.getValue(POWERED)) {
            if (bl2) {
                this.playNote((Entity)null, blockState, level, blockPos);
            }

            level.setBlock(blockPos, (BlockState)blockState.setValue(POWERED, bl2), 3);
        }

    }

    private void playNote(@Nullable Entity entity, BlockState blockState, Level level, BlockPos blockPos) {
        if (!((NoteBlockInstrument)blockState.getValue(INSTRUMENT)).requiresAirAbove() || level.getBlockState(blockPos.above()).isAir()) {
            level.blockEvent(blockPos, this, 0, 0);
            level.gameEvent(entity, GameEvent.NOTE_BLOCK_PLAY, blockPos);
        }

    }

    public InteractionResult use(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        if (isFeatureFlagEnabled(level)) {
            ItemStack itemStack = player.getItemInHand(interactionHand);
            if (itemStack.is(ItemTags.NOTE_BLOCK_TOP_INSTRUMENTS) && blockHitResult.getDirection() == Direction.UP) {
                return InteractionResult.PASS;
            }
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        } else {
            blockState = (BlockState)blockState.cycle(NOTE);
            level.setBlock(blockPos, blockState, 3);
            this.playNote(player, blockState, level, blockPos);
            player.awardStat(Stats.TUNE_NOTEBLOCK);
            return InteractionResult.CONSUME;
        }
    }

    public void attack(BlockState blockState, Level level, BlockPos blockPos, Player player) {
        if (!level.isClientSide) {
            this.playNote(player, blockState, level, blockPos);
            player.awardStat(Stats.PLAY_NOTEBLOCK);
        }
    }

    public boolean triggerEvent(BlockState blockState, Level level, BlockPos blockPos, int i, int j) {
        NoteBlockInstrument noteBlockInstrument = (NoteBlockInstrument)blockState.getValue(INSTRUMENT);
        float g;
        if (noteBlockInstrument.isTunable()) {
            int k = (Integer)blockState.getValue(NOTE);
            g = (float)Math.pow(2.0, (double)(k - 12) / 12.0);
            level.addParticle(ParticleTypes.NOTE, (double)blockPos.getX() + 0.5, (double)blockPos.getY() + 1.2, (double)blockPos.getZ() + 0.5, (double)k / 24.0, 0.0, 0.0);
        } else {
            g = 1.0F;
        }

        Holder holder2;
        if (noteBlockInstrument.hasCustomSound()) {
            ResourceLocation resourceLocation = this.getCustomSoundId(level, blockPos);
            if (resourceLocation == null) {
                return false;
            }

            holder2 = Holder.direct(SoundEvent.createVariableRangeEvent(resourceLocation));
        } else {
            holder2 = noteBlockInstrument.getSoundEvent();
        }

        level.playSeededSound((Player)null, (double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5, (Holder)holder2, SoundSource.RECORDS, 3.0F, g, level.random.nextLong());
        return true;
    }

    @Nullable
    private ResourceLocation getCustomSoundId(Level level, BlockPos blockPos) {
        BlockEntity var4 = level.getBlockEntity(blockPos.above());
        if (var4 instanceof SkullBlockEntity skullBlockEntity) {
            return skullBlockEntity.getNoteBlockSound();
        } else {
            return null;
        }
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(INSTRUMENT, POWERED, NOTE);
    }

    static {
        INSTRUMENT = BlockStateProperties.NOTEBLOCK_INSTRUMENT;
        POWERED = BlockStateProperties.POWERED;
        NOTE = BlockStateProperties.NOTE;
    }
}

