package net.minecraft.world.level.block.entity;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.vibrations.VibrationListener;

public class SculkSensorBlockEntity extends BlockEntity implements VibrationListener.VibrationListenerConfig {
    private final VibrationListener listener;
    private int lastVibrationFrequency;

    public SculkSensorBlockEntity(BlockPos pos, BlockState blockState) {
        super(BlockEntityType.SCULK_SENSOR, pos, blockState);
        this.listener = new VibrationListener(new BlockPositionSource(this.worldPosition), ((SculkSensorBlock)blockState.getBlock()).getListenerRange(), this);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.lastVibrationFrequency = tag.getInt("last_vibration_frequency");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("last_vibration_frequency", this.lastVibrationFrequency);
    }

    public VibrationListener getListener() {
        return this.listener;
    }

    public int getLastVibrationFrequency() {
        return this.lastVibrationFrequency;
    }

    @Override
    public boolean shouldListen(Level level, GameEventListener listener, BlockPos pos, GameEvent gameEvent, @Nullable Entity entity) {
        boolean bl = gameEvent == GameEvent.BLOCK_DESTROY && pos.equals(this.getBlockPos());
        boolean bl2 = gameEvent == GameEvent.BLOCK_PLACE && pos.equals(this.getBlockPos());
        return !bl && !bl2 && SculkSensorBlock.canActivate(this.getBlockState());
    }

    @Override
    public void onSignalReceive(Level level, GameEventListener listener, GameEvent gameEvent, int distance) {
        BlockState blockState = this.getBlockState();
        if (!level.isClientSide() && SculkSensorBlock.canActivate(blockState)) {
            this.lastVibrationFrequency = SculkSensorBlock.VIBRATION_STRENGTH_FOR_EVENT.getInt(gameEvent);
            SculkSensorBlock.activate(level, this.worldPosition, blockState, getRedstoneStrengthForDistance(distance, listener.getListenerRadius()));
        }
    }

    public static int getRedstoneStrengthForDistance(int distance, int radius) {
        double d = (double)distance / radius;
        return Math.max(1, 15 - Mth.floor(d * 15.0));
    }
}

