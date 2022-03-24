package net.minecraft.world.level.gameevent.vibrations;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function5;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.VibrationParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.GameEventTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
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
    protected final VibrationListenerConfig config;
    @Nullable
    protected ReceivingEvent receivingEvent;
    protected int receivingDistance;
    protected int travelTimeInTicks;

    public static Codec<VibrationListener> codec(VibrationListenerConfig vibrationListenerConfig) {
        return RecordCodecBuilder.create((instance) -> {
            return instance.group(PositionSource.CODEC.fieldOf("source").forGetter((vibrationListener) -> {
                return vibrationListener.listenerSource;
            }), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("range").forGetter((vibrationListener) -> {
                return vibrationListener.listenerRange;
            }), VibrationListener.ReceivingEvent.CODEC.optionalFieldOf("event").forGetter((vibrationListener) -> {
                return Optional.ofNullable(vibrationListener.receivingEvent);
            }), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("event_distance").orElse(0).forGetter((vibrationListener) -> {
                return vibrationListener.receivingDistance;
            }), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("event_delay").orElse(0).forGetter((vibrationListener) -> {
                return vibrationListener.travelTimeInTicks;
            })).apply(instance, (Function5)((positionSource, integer, optional, integer2, integer3) -> {
                return new VibrationListener(positionSource, integer, vibrationListenerConfig, (ReceivingEvent)optional.orElse((Object)null), integer2, integer3);
            }));
        });
    }

    public VibrationListener(PositionSource positionSource, int i, VibrationListenerConfig vibrationListenerConfig, @Nullable ReceivingEvent receivingEvent, int j, int k) {
        this.listenerSource = positionSource;
        this.listenerRange = i;
        this.config = vibrationListenerConfig;
        this.receivingEvent = receivingEvent;
        this.receivingDistance = j;
        this.travelTimeInTicks = k;
    }

    public void tick(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            if (this.receivingEvent != null) {
                --this.travelTimeInTicks;
                if (this.travelTimeInTicks <= 0) {
                    this.travelTimeInTicks = 0;
                    this.config.onSignalReceive(serverLevel, this, new BlockPos(this.receivingEvent.pos), this.receivingEvent.gameEvent, (Entity)this.receivingEvent.getEntity(serverLevel).orElse((Object)null), this.receivingDistance);
                    this.receivingEvent = null;
                }
            }
        }

    }

    public PositionSource getListenerSource() {
        return this.listenerSource;
    }

    public int getListenerRadius() {
        return this.listenerRange;
    }

    public boolean handleGameEvent(ServerLevel serverLevel, GameEvent gameEvent, @Nullable Entity entity, Vec3 vec3) {
        if (this.receivingEvent != null) {
            return false;
        } else if (!this.config.isValidVibration(gameEvent, entity)) {
            return false;
        } else {
            Optional<Vec3> optional = this.listenerSource.getPosition(serverLevel);
            if (optional.isEmpty()) {
                return false;
            } else {
                Vec3 vec32 = (Vec3)optional.get();
                if (!this.config.shouldListen(serverLevel, this, new BlockPos(vec3), gameEvent, entity)) {
                    return false;
                } else if (isOccluded(serverLevel, vec3, vec32)) {
                    return false;
                } else {
                    this.receiveSignal(serverLevel, gameEvent, entity, vec3, vec32);
                    return true;
                }
            }
        }
    }

    private void receiveSignal(ServerLevel serverLevel, GameEvent gameEvent, @Nullable Entity entity, Vec3 vec3, Vec3 vec32) {
        this.receivingDistance = Mth.floor(vec3.distanceTo(vec32));
        this.receivingEvent = new ReceivingEvent(gameEvent, this.receivingDistance, vec3, entity);
        this.travelTimeInTicks = this.receivingDistance;
        serverLevel.sendParticles(new VibrationParticleOption(this.listenerSource, this.travelTimeInTicks), vec3.x, vec3.y, vec3.z, 1, 0.0, 0.0, 0.0, 0.0);
    }

    private static boolean isOccluded(Level level, Vec3 vec3, Vec3 vec32) {
        Vec3 vec33 = new Vec3((double)Mth.floor(vec3.x) + 0.5, (double)Mth.floor(vec3.y) + 0.5, (double)Mth.floor(vec3.z) + 0.5);
        Vec3 vec34 = new Vec3((double)Mth.floor(vec32.x) + 0.5, (double)Mth.floor(vec32.y) + 0.5, (double)Mth.floor(vec32.z) + 0.5);
        return level.isBlockInLine(new ClipBlockStateContext(vec33, vec34, (blockState) -> {
            return blockState.is(BlockTags.OCCLUDES_VIBRATION_SIGNALS);
        })).getType() == HitResult.Type.BLOCK;
    }

    public interface VibrationListenerConfig {
        default TagKey<GameEvent> getListenableEvents() {
            return GameEventTags.VIBRATIONS;
        }

        default boolean isValidVibration(GameEvent gameEvent, @Nullable Entity entity) {
            if (!gameEvent.is(this.getListenableEvents())) {
                return false;
            } else {
                if (entity != null) {
                    if (entity.isSpectator()) {
                        return false;
                    }

                    if (entity.isSteppingCarefully() && gameEvent.is(GameEventTags.IGNORE_VIBRATIONS_SNEAKING)) {
                        return false;
                    }

                    if (entity.occludesVibrations()) {
                        return false;
                    }
                }

                return true;
            }
        }

        boolean shouldListen(ServerLevel var1, GameEventListener var2, BlockPos var3, GameEvent var4, @Nullable Entity var5);

        void onSignalReceive(ServerLevel var1, GameEventListener var2, BlockPos var3, GameEvent var4, @Nullable Entity var5, int var6);
    }

    public static record ReceivingEvent(GameEvent gameEvent, int distance, Vec3 pos, @Nullable UUID uuid, @Nullable Entity entity) {
        public static final Codec<ReceivingEvent> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(Registry.GAME_EVENT.byNameCodec().fieldOf("game_event").forGetter(ReceivingEvent::gameEvent), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("distance").forGetter(ReceivingEvent::distance), Vec3.CODEC.fieldOf("pos").forGetter(ReceivingEvent::pos), ExtraCodecs.UUID.fieldOf("source").orElse((Object)null).forGetter(ReceivingEvent::uuid)).apply(instance, (Function4)(ReceivingEvent::new));
        });

        public ReceivingEvent(GameEvent gameEvent, int i, Vec3 vec3, @Nullable UUID uUID) {
            this(gameEvent, i, vec3, uUID, (Entity)null);
        }

        public ReceivingEvent(GameEvent gameEvent, int i, Vec3 vec3, @Nullable Entity entity) {
            this(gameEvent, i, vec3, entity == null ? null : entity.getUUID(), entity);
        }

        public ReceivingEvent(GameEvent gameEvent, int i, Vec3 vec3, @Nullable UUID uUID, @Nullable Entity entity) {
            this.gameEvent = gameEvent;
            this.distance = i;
            this.pos = vec3;
            this.uuid = uUID;
            this.entity = entity;
        }

        public Optional<Entity> getEntity(ServerLevel serverLevel) {
            return Optional.ofNullable(this.entity).or(() -> {
                Optional var10000 = Optional.ofNullable(this.uuid);
                Objects.requireNonNull(serverLevel);
                return var10000.map(serverLevel::getEntity);
            });
        }

        public GameEvent gameEvent() {
            return this.gameEvent;
        }

        public int distance() {
            return this.distance;
        }

        public Vec3 pos() {
            return this.pos;
        }

        @Nullable
        public UUID uuid() {
            return this.uuid;
        }

        @Nullable
        public Entity entity() {
            return this.entity;
        }
    }
}

