package net.minecraft.world.level.gameevent.vibrations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.VibrationParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.GameEventTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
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
    @Nullable
    protected VibrationListener.ReceivingEvent receivingEvent;
    protected float receivingDistance;
    protected int travelTimeInTicks;

    public static Codec<VibrationListener> codec(VibrationListener.VibrationListenerConfig vibrationListenerConfig) {
        return RecordCodecBuilder.create(
            instance -> instance.group(
                    PositionSource.CODEC.fieldOf("source").forGetter(vibrationListener -> vibrationListener.listenerSource),
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("range").forGetter(vibrationListener -> vibrationListener.listenerRange),
                    VibrationListener.ReceivingEvent.CODEC
                        .optionalFieldOf("event")
                        .forGetter(vibrationListener -> Optional.ofNullable(vibrationListener.receivingEvent)),
                    Codec.floatRange(0.0F, Float.MAX_VALUE)
                        .fieldOf("event_distance")
                        .orElse(0.0F)
                        .forGetter(vibrationListener -> vibrationListener.receivingDistance),
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("event_delay").orElse(0).forGetter(vibrationListener -> vibrationListener.travelTimeInTicks)
                )
                .apply(
                    instance,
                    (positionSource, integer, optional, float_, integer2) -> new VibrationListener(
                        positionSource, integer, vibrationListenerConfig, optional.orElse(null), float_, integer2
                    )
                )
        );
    }

    public VibrationListener(
        PositionSource listenerSource,
        int listenerRange,
        VibrationListener.VibrationListenerConfig config,
        @Nullable VibrationListener.ReceivingEvent receivingEvent,
        float receivingDistance,
        int travelTimeInTicks
    ) {
        this.listenerSource = listenerSource;
        this.listenerRange = listenerRange;
        this.config = config;
        this.receivingEvent = receivingEvent;
        this.receivingDistance = receivingDistance;
        this.travelTimeInTicks = travelTimeInTicks;
    }

    public void tick(Level level) {
        if (level instanceof ServerLevel serverLevel && this.receivingEvent != null) {
            this.travelTimeInTicks--;
            if (this.travelTimeInTicks <= 0) {
                this.travelTimeInTicks = 0;
                this.config
                    .onSignalReceive(
                        serverLevel,
                        this,
                        new BlockPos(this.receivingEvent.pos),
                        this.receivingEvent.gameEvent,
                        this.receivingEvent.getEntity(serverLevel).orElse(null),
                        this.receivingEvent.getProjectileOwner(serverLevel).orElse(null),
                        this.receivingDistance
                    );
                this.receivingEvent = null;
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

    @Override
    public boolean handleGameEvent(ServerLevel level, GameEvent.Message eventMessage) {
        if (this.receivingEvent != null) {
            return false;
        }

        GameEvent gameEvent = eventMessage.gameEvent();
        GameEvent.Context context = eventMessage.context();
        if (!this.config.isValidVibration(gameEvent, context)) {
            return false;
        }

        Optional<Vec3> optional = this.listenerSource.getPosition(level);
        if (optional.isEmpty()) {
            return false;
        }

        Vec3 vec3 = eventMessage.source();
        Vec3 vec32 = optional.get();
        if (!this.config.shouldListen(level, this, new BlockPos(vec3), gameEvent, context)) {
            return false;
        }

        if (isOccluded(level, vec3, vec32)) {
            return false;
        }

        this.scheduleSignal(level, gameEvent, context, vec3, vec32);
        return true;
    }

    private void scheduleSignal(ServerLevel level, GameEvent event, GameEvent.Context context, Vec3 origin, Vec3 destination) {
        this.receivingDistance = (float)origin.distanceTo(destination);
        this.receivingEvent = new VibrationListener.ReceivingEvent(event, this.receivingDistance, origin, context.sourceEntity());
        this.travelTimeInTicks = Mth.floor(this.receivingDistance);
        level.sendParticles(new VibrationParticleOption(this.listenerSource, this.travelTimeInTicks), origin.x, origin.y, origin.z, 1, 0.0, 0.0, 0.0, 0.0);
        this.config.onSignalSchedule();
    }

    private static boolean isOccluded(Level level, Vec3 from, Vec3 to) {
        Vec3 vec3 = new Vec3(Mth.floor(from.x) + 0.5, Mth.floor(from.y) + 0.5, Mth.floor(from.z) + 0.5);
        Vec3 vec32 = new Vec3(Mth.floor(to.x) + 0.5, Mth.floor(to.y) + 0.5, Mth.floor(to.z) + 0.5);

        for (Direction direction : Direction.values()) {
            Vec3 vec33 = vec3.relative(direction, 1.0E-5F);
            if (level.isBlockInLine(new ClipBlockStateContext(vec33, vec32, blockState -> blockState.is(BlockTags.OCCLUDES_VIBRATION_SIGNALS))).getType()
                != HitResult.Type.BLOCK) {
                return false;
            }
        }

        return true;
    }

    public record ReceivingEvent(
        GameEvent gameEvent, float distance, Vec3 pos, @Nullable UUID uuid, @Nullable UUID projectileOwnerUuid, @Nullable Entity entity
    ) {
        public static final Codec<VibrationListener.ReceivingEvent> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Registry.GAME_EVENT.byNameCodec().fieldOf("game_event").forGetter(VibrationListener.ReceivingEvent::gameEvent),
                    Codec.floatRange(0.0F, Float.MAX_VALUE).fieldOf("distance").forGetter(VibrationListener.ReceivingEvent::distance),
                    Vec3.CODEC.fieldOf("pos").forGetter(VibrationListener.ReceivingEvent::pos),
                    ExtraCodecs.UUID.optionalFieldOf("source").forGetter(receivingEvent -> Optional.ofNullable(receivingEvent.uuid())),
                    ExtraCodecs.UUID.optionalFieldOf("projectile_owner").forGetter(receivingEvent -> Optional.ofNullable(receivingEvent.projectileOwnerUuid()))
                )
                .apply(
                    instance,
                    (gameEvent, float_, vec3, optional, optional2) -> new VibrationListener.ReceivingEvent(
                        gameEvent, float_, vec3, optional.orElse(null), optional2.orElse(null)
                    )
                )
        );

        public ReceivingEvent(GameEvent gameEvent, float distance, Vec3 pos, @Nullable UUID uuid, @Nullable UUID projectileOwnerUuid) {
            this(gameEvent, distance, pos, uuid, projectileOwnerUuid, null);
        }

        public ReceivingEvent(GameEvent gameEvent, float distance, Vec3 pos, @Nullable Entity entity) {
            this(gameEvent, distance, pos, entity == null ? null : entity.getUUID(), getProjectileOwner(entity), entity);
        }

        @Nullable
        private static UUID getProjectileOwner(@Nullable Entity projectile) {
            return projectile instanceof Projectile projectile2 && projectile2.getOwner() != null ? projectile2.getOwner().getUUID() : null;
        }

        public Optional<Entity> getEntity(ServerLevel level) {
            return Optional.ofNullable(this.entity).or(() -> Optional.ofNullable(this.uuid).map(level::getEntity));
        }

        public Optional<Entity> getProjectileOwner(ServerLevel level) {
            return this.getEntity(level)
                .filter(entity -> entity instanceof Projectile)
                .map(entity -> (Projectile)entity)
                .map(Projectile::getOwner)
                .or(() -> Optional.ofNullable(this.projectileOwnerUuid).map(level::getEntity));
        }
    }

    public interface VibrationListenerConfig {
        default TagKey<GameEvent> getListenableEvents() {
            return GameEventTags.VIBRATIONS;
        }

        default boolean canTriggerAvoidVibration() {
            return false;
        }

        default boolean isValidVibration(GameEvent gameEvent, GameEvent.Context context) {
            if (!gameEvent.is(this.getListenableEvents())) {
                return false;
            }

            Entity entity = context.sourceEntity();
            if (entity != null) {
                if (entity.isSpectator()) {
                    return false;
                }

                if (entity.isSteppingCarefully() && gameEvent.is(GameEventTags.IGNORE_VIBRATIONS_SNEAKING)) {
                    if (this.canTriggerAvoidVibration() && entity instanceof ServerPlayer serverPlayer) {
                        CriteriaTriggers.AVOID_VIBRATION.trigger(serverPlayer);
                    }

                    return false;
                }

                if (entity.dampensVibrations()) {
                    return false;
                }
            }

            return context.affectedState() != null ? !context.affectedState().is(BlockTags.DAMPENS_VIBRATIONS) : true;
        }

        boolean shouldListen(ServerLevel level, GameEventListener listener, BlockPos pos, GameEvent gameEvent, GameEvent.Context context);

        void onSignalReceive(
            ServerLevel level,
            GameEventListener listener,
            BlockPos sourcePos,
            GameEvent gameEvent,
            @Nullable Entity sourceEntity,
            @Nullable Entity projectileOwner,
            float distance
        );

        default void onSignalSchedule() {
        }
    }
}

