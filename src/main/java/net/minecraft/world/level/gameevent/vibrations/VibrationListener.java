package net.minecraft.world.level.gameevent.vibrations;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.GameEventTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipBlockStateContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class VibrationListener implements GameEventListener {
    protected final PositionSource listenerSource;
    protected final int listenerRange;
    protected final VibrationListener.VibrationListenerConfig config;
    protected Optional<GameEvent> receivingEvent = Optional.empty();
    protected int receivingDistance;
    protected int travelTimeInTicks = 0;

    public VibrationListener(PositionSource listenerSource, int listenerRange, VibrationListener.VibrationListenerConfig config) {
        this.listenerSource = listenerSource;
        this.listenerRange = listenerRange;
        this.config = config;
    }

    public void tick(Level level) {
        if (this.receivingEvent.isPresent()) {
            this.travelTimeInTicks--;
            if (this.travelTimeInTicks <= 0) {
                this.travelTimeInTicks = 0;
                this.config.onSignalReceive(level, this, this.receivingEvent.get(), this.receivingDistance);
                this.receivingEvent = Optional.empty();
            }
        }
    }

    /**
     * Gets the position of the listener itself.
     */
    @Override
    public PositionSource getListenerSource() {
        return this.listenerSource;
    }

    /**
     * Gets the listening radius of the listener. Events within this radius will notify the listener when broadcasted.
     */
    @Override
    public int getListenerRadius() {
        return this.listenerRange;
    }

    /**
     * Called when a game event within range of the listener has been broadcasted.
     * 
     * @param level The level where the event was broadcasted.
     * @param event The event being detected.
     * @param entity The entity that caused the event to happen.
     * @param pos The originating position of the event.
     */
    @Override
    public boolean handleGameEvent(Level level, GameEvent event, @Nullable Entity entity, BlockPos pos) {
        if (!this.isValidVibration(event, entity)) {
            return false;
        }

        Optional<BlockPos> optional = this.listenerSource.getPosition(level);
        if (!optional.isPresent()) {
            return false;
        }

        BlockPos blockPos = optional.get();
        if (!this.config.shouldListen(level, this, pos, event, entity)) {
            return false;
        }

        if (this.isOccluded(level, pos, blockPos)) {
            return false;
        }

        this.sendSignal(level, event, pos, blockPos);
        return true;
    }

    private boolean isValidVibration(GameEvent event, @Nullable Entity entity) {
        if (this.receivingEvent.isPresent()) {
            return false;
        }

        if (!event.is(GameEventTags.VIBRATIONS)) {
            return false;
        }

        if (entity != null) {
            if (event.is(GameEventTags.IGNORE_VIBRATIONS_SNEAKING) && entity.isSteppingCarefully()) {
                return false;
            }

            if (entity.occludesVibrations()) {
                return false;
            }
        }

        return entity == null || !entity.isSpectator();
    }

    private void sendSignal(Level level, GameEvent event, BlockPos origin, BlockPos destination) {
        this.receivingEvent = Optional.of(event);
        if (level instanceof ServerLevel) {
            this.receivingDistance = Mth.floor(Math.sqrt(origin.distSqr(destination)));
            this.travelTimeInTicks = this.receivingDistance;
            ((ServerLevel)level).sendVibrationParticle(new VibrationPath(origin, this.listenerSource, this.travelTimeInTicks));
        }
    }

    private boolean isOccluded(Level level, BlockPos from, BlockPos to) {
        return level.isBlockInLine(
                    new ClipBlockStateContext(Vec3.atCenterOf(from), Vec3.atCenterOf(to), block -> block.is(BlockTags.OCCLUDES_VIBRATION_SIGNALS))
                )
                .getType()
            == HitResult.Type.BLOCK;
    }

    public interface VibrationListenerConfig {
        boolean shouldListen(Level level, GameEventListener listener, BlockPos pos, GameEvent gameEvent, @Nullable Entity entity);

        void onSignalReceive(Level level, GameEventListener listener, GameEvent gameEvent, int distance);
    }
}

