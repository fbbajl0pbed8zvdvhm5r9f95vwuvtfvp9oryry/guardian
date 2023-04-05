package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.vibrations.VibrationListener;
import org.slf4j.Logger;

public class SculkSensorBlockEntity extends BlockEntity {
    private static final Logger LOGGER = LogUtils.getLogger();
    private VibrationListener listener;
    private final VibrationListener.Config vibrationConfig;
    private int lastVibrationFrequency;

    protected SculkSensorBlockEntity(BlockEntityType<?> blockEntityType, BlockPos blockPos, BlockState blockState) {
        super(blockEntityType, blockPos, blockState);
        this.vibrationConfig = this.createVibrationConfig();
        this.listener = new VibrationListener(new BlockPositionSource(this.worldPosition), this.vibrationConfig);
    }

    public SculkSensorBlockEntity(BlockPos blockPos, BlockState blockState) {
        this(BlockEntityType.SCULK_SENSOR, blockPos, blockState);
    }

    public VibrationListener.Config createVibrationConfig() {
        return new VibrationConfig(this);
    }

    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        this.lastVibrationFrequency = compoundTag.getInt("last_vibration_frequency");
        if (compoundTag.contains("listener", 10)) {
            DataResult var10000 = VibrationListener.codec(this.vibrationConfig).parse(new Dynamic(NbtOps.INSTANCE, compoundTag.getCompound("listener")));
            Logger var10001 = LOGGER;
            Objects.requireNonNull(var10001);
            var10000.resultOrPartial(var10001::error).ifPresent((vibrationListener) -> {
                this.listener = vibrationListener;
            });
        }

    }

    protected void saveAdditional(CompoundTag compoundTag) {
        super.saveAdditional(compoundTag);
        compoundTag.putInt("last_vibration_frequency", this.lastVibrationFrequency);
        DataResult var10000 = VibrationListener.codec(this.vibrationConfig).encodeStart(NbtOps.INSTANCE, this.listener);
        Logger var10001 = LOGGER;
        Objects.requireNonNull(var10001);
        var10000.resultOrPartial(var10001::error).ifPresent((tag) -> {
            compoundTag.put("listener", tag);
        });
    }

    public VibrationListener getListener() {
        return this.listener;
    }

    public int getLastVibrationFrequency() {
        return this.lastVibrationFrequency;
    }

    public void setLastVibrationFrequency(int i) {
        this.lastVibrationFrequency = i;
    }

    public static class VibrationConfig implements VibrationListener.Config {
        public static final int LISTENER_RANGE = 8;
        protected final SculkSensorBlockEntity sculkSensor;

        public VibrationConfig(SculkSensorBlockEntity sculkSensorBlockEntity) {
            this.sculkSensor = sculkSensorBlockEntity;
        }

        public boolean canTriggerAvoidVibration() {
            return true;
        }

        public boolean shouldListen(ServerLevel serverLevel, GameEventListener gameEventListener, BlockPos blockPos, GameEvent gameEvent, @Nullable GameEvent.Context context) {
            return !blockPos.equals(this.sculkSensor.getBlockPos()) || gameEvent != GameEvent.BLOCK_DESTROY && gameEvent != GameEvent.BLOCK_PLACE ? SculkSensorBlock.canActivate(this.sculkSensor.getBlockState()) : false;
        }

        public void onSignalReceive(ServerLevel serverLevel, GameEventListener gameEventListener, BlockPos blockPos, GameEvent gameEvent, @Nullable Entity entity, @Nullable Entity entity2, float f) {
            BlockState blockState = this.sculkSensor.getBlockState();
            BlockPos blockPos2 = this.sculkSensor.getBlockPos();
            if (SculkSensorBlock.canActivate(blockState)) {
                this.sculkSensor.setLastVibrationFrequency(VibrationListener.getGameEventFrequency(gameEvent));
                int i = getRedstoneStrengthForDistance(f, gameEventListener.getListenerRadius());
                Block var12 = blockState.getBlock();
                if (var12 instanceof SculkSensorBlock) {
                    SculkSensorBlock sculkSensorBlock = (SculkSensorBlock)var12;
                    sculkSensorBlock.activate(entity, serverLevel, blockPos2, blockState, i, this.sculkSensor.getLastVibrationFrequency());
                }
            }

        }

        public void onSignalSchedule() {
            this.sculkSensor.setChanged();
        }

        public int getListenerRadius() {
            return 8;
        }

        public static int getRedstoneStrengthForDistance(float f, int i) {
            double d = 15.0 / (double)i;
            return Math.max(1, 15 - Mth.floor(d * (double)f));
        }
    }
}

