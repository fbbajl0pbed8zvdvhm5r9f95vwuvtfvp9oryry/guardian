package net.minecraft.world.level.gameevent.vibrations;

import com.mojang.datafixers.util.Function5;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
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
    protected final VibrationListenerConfig config;
    @Nullable
    protected ReceivingEvent receivingEvent;
    protected float receivingDistance;
    protected int travelTimeInTicks;

    public static Codec<VibrationListener> codec(VibrationListenerConfig vibrationListenerConfig) {
        return RecordCodecBuilder.create((instance) -> {
            return instance.group(PositionSource.CODEC.fieldOf("source").forGetter((vibrationListener) -> {
                return vibrationListener.listenerSource;
            }), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("range").forGetter((vibrationListener) -> {
                return vibrationListener.listenerRange;
            }), VibrationListener.ReceivingEvent.CODEC.optionalFieldOf("event").forGetter((vibrationListener) -> {
                return Optional.ofNullable(vibrationListener.receivingEvent);
            }), Codec.floatRange(0.0F, Float.MAX_VALUE).fieldOf("event_distance").orElse(0.0F).forGetter((vibrationListener) -> {
                return vibrationListener.receivingDistance;
            }), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("event_delay").orElse(0).forGetter((vibrationListener) -> {
                return vibrationListener.travelTimeInTicks;
            })).apply(instance, (Function5)((positionSource, integer, optional, float_, integer2) -> {
                return new VibrationListener(positionSource, integer, vibrationListenerConfig, (ReceivingEvent)optional.orElse((Object)null), float_, integer2);
            }));
        });
    }

    public VibrationListener(PositionSource positionSource, int i, VibrationListenerConfig vibrationListenerConfig, @Nullable ReceivingEvent receivingEvent, float f, int j) {
        this.listenerSource = positionSource;
        this.listenerRange = i;
        this.config = vibrationListenerConfig;
        this.receivingEvent = receivingEvent;
        this.receivingDistance = f;
        this.travelTimeInTicks = j;
    }

    public void tick(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            if (this.receivingEvent != null) {
                --this.travelTimeInTicks;
                if (this.travelTimeInTicks <= 0) {
                    this.travelTimeInTicks = 0;
                    this.config.onSignalReceive(serverLevel, this, new BlockPos(this.receivingEvent.pos), this.receivingEvent.gameEvent, (Entity)this.receivingEvent.getEntity(serverLevel).orElse((Object)null), (Entity)this.receivingEvent.getProjectileOwner(serverLevel).orElse((Object)null), this.receivingDistance);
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

    public boolean handleGameEvent(ServerLevel serverLevel, GameEvent.Message message) {
        if (this.receivingEvent != null) {
            return false;
        } else {
            GameEvent gameEvent = message.gameEvent();
            GameEvent.Context context = message.context();
            if (!this.config.isValidVibration(gameEvent, context)) {
                return false;
            } else {
                Optional<Vec3> optional = this.listenerSource.getPosition(serverLevel);
                if (optional.isEmpty()) {
                    return false;
                } else {
                    Vec3 vec3 = message.source();
                    Vec3 vec32 = (Vec3)optional.get();
                    if (!this.config.shouldListen(serverLevel, this, new BlockPos(vec3), gameEvent, context)) {
                        return false;
                    } else if (isOccluded(serverLevel, vec3, vec32)) {
                        return false;
                    } else {
                        this.scheduleSignal(serverLevel, gameEvent, context, vec3, vec32);
                        return true;
                    }
                }
            }
        }
    }

    private void scheduleSignal(ServerLevel serverLevel, GameEvent gameEvent, GameEvent.Context context, Vec3 vec3, Vec3 vec32) {
        this.receivingDistance = (float)vec3.distanceTo(vec32);
        this.receivingEvent = new ReceivingEvent(gameEvent, this.receivingDistance, vec3, context.sourceEntity());
        this.travelTimeInTicks = Mth.floor(this.receivingDistance);
        serverLevel.sendParticles(new VibrationParticleOption(this.listenerSource, this.travelTimeInTicks), vec3.x, vec3.y, vec3.z, 1, 0.0, 0.0, 0.0, 0.0);
        this.config.onSignalSchedule();
    }

    private static boolean isOccluded(Level level, Vec3 vec3, Vec3 vec32) {
        Vec3 vec33 = new Vec3((double)Mth.floor(vec3.x) + 0.5, (double)Mth.floor(vec3.y) + 0.5, (double)Mth.floor(vec3.z) + 0.5);
        Vec3 vec34 = new Vec3((double)Mth.floor(vec32.x) + 0.5, (double)Mth.floor(vec32.y) + 0.5, (double)Mth.floor(vec32.z) + 0.5);
        Direction[] var5 = Direction.values();
        int var6 = var5.length;

        for(int var7 = 0; var7 < var6; ++var7) {
            Direction direction = var5[var7];
            Vec3 vec35 = vec33.relative(direction, 9.999999747378752E-6);
            if (level.isBlockInLine(new ClipBlockStateContext(vec35, vec34, (blockState) -> {
                return blockState.is(BlockTags.OCCLUDES_VIBRATION_SIGNALS);
            })).getType() != HitResult.Type.BLOCK) {
                return false;
            }
        }

        return true;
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
            } else {
                Entity entity = context.sourceEntity();
                if (entity != null) {
                    if (entity.isSpectator()) {
                        return false;
                    }

                    if (entity.isSteppingCarefully() && gameEvent.is(GameEventTags.IGNORE_VIBRATIONS_SNEAKING)) {
                        if (this.canTriggerAvoidVibration() && entity instanceof ServerPlayer) {
                            ServerPlayer serverPlayer = (ServerPlayer)entity;
                            CriteriaTriggers.AVOID_VIBRATION.trigger(serverPlayer);
                        }

                        return false;
                    }

                    if (entity.dampensVibrations()) {
                        return false;
                    }
                }

                if (context.affectedState() != null) {
                    return !context.affectedState().is(BlockTags.DAMPENS_VIBRATIONS);
                } else {
                    return true;
                }
            }
        }

        boolean shouldListen(ServerLevel var1, GameEventListener var2, BlockPos var3, GameEvent var4, GameEvent.Context var5);

        void onSignalReceive(ServerLevel var1, GameEventListener var2, BlockPos var3, GameEvent var4, @Nullable Entity var5, @Nullable Entity var6, float var7);

        default void onSignalSchedule() {
        }
    }

    public static record ReceivingEvent(GameEvent gameEvent, float distance, Vec3 pos, @Nullable UUID uuid, @Nullable UUID projectileOwnerUuid, @Nullable Entity entity) {
        public static final Codec<ReceivingEvent> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(Registry.GAME_EVENT.byNameCodec().fieldOf("game_event").forGetter(ReceivingEvent::gameEvent), Codec.floatRange(0.0F, Float.MAX_VALUE).fieldOf("distance").forGetter(ReceivingEvent::distance), Vec3.CODEC.fieldOf("pos").forGetter(ReceivingEvent::pos), ExtraCodecs.UUID.optionalFieldOf("source").forGetter((receivingEvent) -> {
                return Optional.ofNullable(receivingEvent.uuid());
            }), ExtraCodecs.UUID.optionalFieldOf("projectile_owner").forGetter((receivingEvent) -> {
                return Optional.ofNullable(receivingEvent.projectileOwnerUuid());
            })).apply(instance, (Function5)((gameEvent, float_, vec3, optional, optional2) -> {
                return new ReceivingEvent(gameEvent, float_, vec3, (UUID)optional.orElse((Object)null), (UUID)optional2.orElse((Object)null));
            }));
        });

        public ReceivingEvent(GameEvent gameEvent, float f, Vec3 vec3, @Nullable UUID uUID, @Nullable UUID uUID2) {
            this(gameEvent, f, vec3, uUID, uUID2, (Entity)null);
        }

        public ReceivingEvent(GameEvent gameEvent, float f, Vec3 vec3, @Nullable Entity entity) {
            this(gameEvent, f, vec3, entity == null ? null : entity.getUUID(), getProjectileOwner(entity), entity);
        }

        public ReceivingEvent(GameEvent gameEvent, float f, Vec3 vec3, @Nullable UUID uUID, @Nullable UUID uUID2, @Nullable Entity entity) {
            this.gameEvent = gameEvent;
            this.distance = f;
            this.pos = vec3;
            this.uuid = uUID;
            this.projectileOwnerUuid = uUID2;
            this.entity = entity;
        }

        @Nullable
        private static UUID getProjectileOwner(@Nullable Entity entity) {
            if (entity instanceof Projectile projectile) {
                if (projectile.getOwner() != null) {
                    return projectile.getOwner().getUUID();
                }
            }

            return null;
        }

        public Optional<Entity> getEntity(ServerLevel serverLevel) {
            return Optional.ofNullable(this.entity).or(() -> {
                Optional var10000 = Optional.ofNullable(this.uuid);
                Objects.requireNonNull(serverLevel);
                return var10000.map(serverLevel::getEntity);
            });
        }

        public Optional<Entity> getProjectileOwner(ServerLevel serverLevel) {
            return this.getEntity(serverLevel).filter((entity) -> {
                return entity instanceof Projectile;
            }).map((entity) -> {
                return (Projectile)entity;
            }).map(Projectile::getOwner).or(() -> {
                Optional var10000 = Optional.ofNullable(this.projectileOwnerUuid);
                Objects.requireNonNull(serverLevel);
                return var10000.map(serverLevel::getEntity);
            });
        }

        public GameEvent gameEvent() {
            return this.gameEvent;
        }

        public float distance() {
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
        public UUID projectileOwnerUuid() {
            return this.projectileOwnerUuid;
        }

        @Nullable
        public Entity entity() {
            return this.entity;
        }
    }
}

