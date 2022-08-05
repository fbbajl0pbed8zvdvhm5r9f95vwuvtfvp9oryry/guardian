package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Clearable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public class JukeboxBlockEntity extends BlockEntity implements Clearable {
    private ItemStack record = ItemStack.EMPTY;
    private int ticksSinceLastEvent;
    private long tickCount;
    private long recordStartedTick;
    private boolean isPlaying;

    public JukeboxBlockEntity(BlockPos pos, BlockState blockState) {
        super(BlockEntityType.JUKEBOX, pos, blockState);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("RecordItem", 10)) {
            this.setRecord(ItemStack.of(tag.getCompound("RecordItem")));
        }

        this.isPlaying = tag.getBoolean("IsPlaying");
        this.recordStartedTick = tag.getLong("RecordStartTick");
        this.tickCount = tag.getLong("TickCount");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!this.getRecord().isEmpty()) {
            tag.put("RecordItem", this.getRecord().save(new CompoundTag()));
        }

        tag.putBoolean("IsPlaying", this.isPlaying);
        tag.putLong("RecordStartTick", this.recordStartedTick);
        tag.putLong("TickCount", this.tickCount);
    }

    public ItemStack getRecord() {
        return this.record;
    }

    public void setRecord(ItemStack record) {
        this.record = record;
        this.setChanged();
    }

    public void playRecord() {
        this.recordStartedTick = this.tickCount;
        this.isPlaying = true;
    }

    @Override
    public void clearContent() {
        this.setRecord(ItemStack.EMPTY);
        this.isPlaying = false;
    }

    public static void playRecordTick(Level level, BlockPos pos, BlockState state, JukeboxBlockEntity jukebox) {
        jukebox.ticksSinceLastEvent++;
        if (recordIsPlaying(state, jukebox) && jukebox.getRecord().getItem() instanceof RecordItem recordItem) {
            if (recordShouldStopPlaying(jukebox, recordItem)) {
                level.gameEvent(GameEvent.JUKEBOX_STOP_PLAY, pos, GameEvent.Context.of(state));
                jukebox.isPlaying = false;
            } else if (shouldSendJukeboxPlayingEvent(jukebox)) {
                jukebox.ticksSinceLastEvent = 0;
                level.gameEvent(GameEvent.JUKEBOX_PLAY, pos, GameEvent.Context.of(state));
            }
        }

        jukebox.tickCount++;
    }

    private static boolean recordIsPlaying(BlockState state, JukeboxBlockEntity jukebox) {
        return state.getValue(JukeboxBlock.HAS_RECORD) && jukebox.isPlaying;
    }

    private static boolean recordShouldStopPlaying(JukeboxBlockEntity jukebox, RecordItem record) {
        return jukebox.tickCount >= jukebox.recordStartedTick + record.getLengthInTicks();
    }

    private static boolean shouldSendJukeboxPlayingEvent(JukeboxBlockEntity jukebox) {
        return jukebox.ticksSinceLastEvent >= 20;
    }
}

