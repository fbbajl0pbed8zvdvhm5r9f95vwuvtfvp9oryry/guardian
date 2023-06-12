package net.minecraft.world.level.gameevent.vibrations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Optional;
import java.util.function.ToIntFunction;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.VibrationParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.GameEventTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipBlockStateContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public interface VibrationSystem {
    GameEvent[] RESONANCE_EVENTS = new GameEvent[]{
        GameEvent.RESONATE_1,
        GameEvent.RESONATE_2,
        GameEvent.RESONATE_3,
        GameEvent.RESONATE_4,
        GameEvent.RESONATE_5,
        GameEvent.RESONATE_6,
        GameEvent.RESONATE_7,
        GameEvent.RESONATE_8,
        GameEvent.RESONATE_9,
        GameEvent.RESONATE_10,
        GameEvent.RESONATE_11,
        GameEvent.RESONATE_12,
        GameEvent.RESONATE_13,
        GameEvent.RESONATE_14,
        GameEvent.RESONATE_15
    };
    ToIntFunction<GameEvent> VIBRATION_FREQUENCY_FOR_EVENT = Util.make(new Object2IntOpenHashMap<>(), map -> {
        map.defaultReturnValue(0);
        map.put(GameEvent.STEP, 1);
        map.put(GameEvent.SWIM, 1);
        map.put(GameEvent.FLAP, 1);
        map.put(GameEvent.PROJECTILE_LAND, 2);
        map.put(GameEvent.HIT_GROUND, 2);
        map.put(GameEvent.SPLASH, 2);
        map.put(GameEvent.ITEM_INTERACT_FINISH, 3);
        map.put(GameEvent.PROJECTILE_SHOOT, 3);
        map.put(GameEvent.INSTRUMENT_PLAY, 3);
        map.put(GameEvent.ENTITY_ROAR, 4);
        map.put(GameEvent.ENTITY_SHAKE, 4);
        map.put(GameEvent.ELYTRA_GLIDE, 4);
        map.put(GameEvent.ENTITY_DISMOUNT, 5);
        map.put(GameEvent.EQUIP, 5);
        map.put(GameEvent.ENTITY_INTERACT, 6);
        map.put(GameEvent.SHEAR, 6);
        map.put(GameEvent.ENTITY_MOUNT, 6);
        map.put(GameEvent.ENTITY_DAMAGE, 7);
        map.put(GameEvent.DRINK, 8);
        map.put(GameEvent.EAT, 8);
        map.put(GameEvent.CONTAINER_CLOSE, 9);
        map.put(GameEvent.BLOCK_CLOSE, 9);
        map.put(GameEvent.BLOCK_DEACTIVATE, 9);
        map.put(GameEvent.BLOCK_DETACH, 9);
        map.put(GameEvent.CONTAINER_OPEN, 10);
        map.put(GameEvent.BLOCK_OPEN, 10);
        map.put(GameEvent.BLOCK_ACTIVATE, 10);
        map.put(GameEvent.BLOCK_ATTACH, 10);
        map.put(GameEvent.PRIME_FUSE, 10);
        map.put(GameEvent.NOTE_BLOCK_PLAY, 10);
        map.put(GameEvent.BLOCK_CHANGE, 11);
        map.put(GameEvent.BLOCK_DESTROY, 12);
        map.put(GameEvent.FLUID_PICKUP, 12);
        map.put(GameEvent.BLOCK_PLACE, 13);
        map.put(GameEvent.FLUID_PLACE, 13);
        map.put(GameEvent.ENTITY_PLACE, 14);
        map.put(GameEvent.LIGHTNING_STRIKE, 14);
        map.put(GameEvent.TELEPORT, 14);
        map.put(GameEvent.ENTITY_DIE, 15);
        map.put(GameEvent.EXPLODE, 15);

        for (int i = 1; i <= 15; i++) {
            map.put(getResonanceEventByFrequency(i), i);
        }
    });

    VibrationSystem.Data getVibrationData();

    VibrationSystem.User getVibrationUser();

    static int getGameEventFrequency(GameEvent gameEvent) {
        return VIBRATION_FREQUENCY_FOR_EVENT.applyAsInt(gameEvent);
    }

    static GameEvent getResonanceEventByFrequency(int frequency) {
        return RESONANCE_EVENTS[frequency - 1];
    }

    static int getRedstoneStrengthForDistance(float distance, int maxDistance) {
        double d = 15.0 / maxDistance;
        return Math.max(1, 15 - Mth.floor(d * distance));
    }

    final class Data {
        public static Codec<VibrationSystem.Data> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    VibrationInfo.CODEC.optionalFieldOf("event").forGetter(data -> Optional.ofNullable(data.currentVibration)),
                    VibrationSelector.CODEC.fieldOf("selector").forGetter(VibrationSystem.Data::getSelectionStrategy),
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("event_delay").orElse(0).forGetter(VibrationSystem.Data::getTravelTimeInTicks)
                )
                .apply(
                    instance,
                    (vibrationInfo, vibrationSelector, eventDelay) -> new VibrationSystem.Data(vibrationInfo.orElse(null), vibrationSelector, eventDelay, true)
                )
        );
        public static final String NBT_TAG_KEY = "listener";
        @Nullable
        VibrationInfo currentVibration;
        private int travelTimeInTicks;
        final VibrationSelector selectionStrategy;
        private boolean reloadVibrationParticle;

        private Data(@Nullable VibrationInfo currentVibration, VibrationSelector selectionStrategy, int travelTimeInTicks, boolean reloadVibrationParticle) {
            this.currentVibration = currentVibration;
            this.travelTimeInTicks = travelTimeInTicks;
            this.selectionStrategy = selectionStrategy;
            this.reloadVibrationParticle = reloadVibrationParticle;
        }

        public Data() {
            this(null, new VibrationSelector(), 0, false);
        }

        public VibrationSelector getSelectionStrategy() {
            return this.selectionStrategy;
        }

        @Nullable
        public VibrationInfo getCurrentVibration() {
            return this.currentVibration;
        }

        public void setCurrentVibration(@Nullable VibrationInfo currentVibration) {
            this.currentVibration = currentVibration;
        }

        public int getTravelTimeInTicks() {
            return this.travelTimeInTicks;
        }

        public void setTravelTimeInTicks(int travelTimeInTicks) {
            this.travelTimeInTicks = travelTimeInTicks;
        }

        public void decrementTravelTime() {
            this.travelTimeInTicks = Math.max(0, this.travelTimeInTicks - 1);
        }

        public boolean shouldReloadVibrationParticle() {
            return this.reloadVibrationParticle;
        }

        public void setReloadVibrationParticle(boolean reloadVibrationParticle) {
            this.reloadVibrationParticle = reloadVibrationParticle;
        }
    }

    class Listener implements GameEventListener {
        private final VibrationSystem system;

        public Listener(VibrationSystem system) {
            this.system = system;
        }

        /**
         * Gets the position of the listener itself.
         */
        @Override
        public PositionSource getListenerSource() {
            return this.system.getVibrationUser().getPositionSource();
        }

        /**
         * Gets the listening radius of the listener. Events within this radius will notify the listener when broadcasted.
         */
        @Override
        public int getListenerRadius() {
            return this.system.getVibrationUser().getListenerRadius();
        }

        @Override
        public boolean handleGameEvent(ServerLevel level, GameEvent gameEvent, GameEvent.Context context, Vec3 pos) {
            VibrationSystem.Data data = this.system.getVibrationData();
            VibrationSystem.User user = this.system.getVibrationUser();
            if (data.getCurrentVibration() != null) {
                return false;
            }

            if (!user.isValidVibration(gameEvent, context)) {
                return false;
            }

            Optional<Vec3> optional = user.getPositionSource().getPosition(level);
            if (optional.isEmpty()) {
                return false;
            }

            Vec3 vec3 = optional.get();
            if (!user.canReceiveVibration(level, BlockPos.containing(pos), gameEvent, context)) {
                return false;
            }

            if (isOccluded(level, pos, vec3)) {
                return false;
            }

            this.scheduleVibration(level, data, gameEvent, context, pos, vec3);
            return true;
        }

        public void forceScheduleVibration(ServerLevel level, GameEvent gameEvent, GameEvent.Context context, Vec3 eventPos) {
            this.system
                .getVibrationUser()
                .getPositionSource()
                .getPosition(level)
                .ifPresent(vibrationUserPos -> this.scheduleVibration(level, this.system.getVibrationData(), gameEvent, context, eventPos, vibrationUserPos));
        }

        private void scheduleVibration(
            ServerLevel level, VibrationSystem.Data data, GameEvent gameEvent, GameEvent.Context context, Vec3 pos, Vec3 vibrationUserPos
        ) {
            data.selectionStrategy
                .addCandidate(new VibrationInfo(gameEvent, (float)pos.distanceTo(vibrationUserPos), pos, context.sourceEntity()), level.getGameTime());
        }

        public static float distanceBetweenInBlocks(BlockPos pos1, BlockPos pos2) {
            return (float)Math.sqrt(pos1.distSqr(pos2));
        }

        private static boolean isOccluded(Level level, Vec3 eventPos, Vec3 vibrationUserPos) {
            Vec3 vec3 = new Vec3(Mth.floor(eventPos.x) + 0.5, Mth.floor(eventPos.y) + 0.5, Mth.floor(eventPos.z) + 0.5);
            Vec3 vec32 = new Vec3(Mth.floor(vibrationUserPos.x) + 0.5, Mth.floor(vibrationUserPos.y) + 0.5, Mth.floor(vibrationUserPos.z) + 0.5);

            for (Direction direction : Direction.values()) {
                Vec3 vec33 = vec3.relative(direction, 1.0E-5F);
                if (level.isBlockInLine(new ClipBlockStateContext(vec33, vec32, state -> state.is(BlockTags.OCCLUDES_VIBRATION_SIGNALS))).getType()
                    != HitResult.Type.BLOCK) {
                    return false;
                }
            }

            return true;
        }
    }

    interface Ticker {
        static void tick(Level level, VibrationSystem.Data data, VibrationSystem.User user) {
            if (level instanceof ServerLevel serverLevel) {
                if (data.currentVibration == null) {
                    trySelectAndScheduleVibration(serverLevel, data, user);
                }

                if (data.currentVibration != null) {
                    boolean bl = data.getTravelTimeInTicks() > 0;
                    tryReloadVibrationParticle(serverLevel, data, user);
                    data.decrementTravelTime();
                    if (data.getTravelTimeInTicks() <= 0) {
                        bl = receiveVibration(serverLevel, data, user, data.currentVibration);
                    }

                    if (bl) {
                        user.onDataChanged();
                    }
                }
            }
        }

        private static void trySelectAndScheduleVibration(ServerLevel level, VibrationSystem.Data data, VibrationSystem.User user) {
            data.getSelectionStrategy()
                .chosenCandidate(level.getGameTime())
                .ifPresent(
                    vibrationInfo -> {
                        data.setCurrentVibration(vibrationInfo);
                        Vec3 vec3 = vibrationInfo.pos();
                        data.setTravelTimeInTicks(user.calculateTravelTimeInTicks(vibrationInfo.distance()));
                        level.sendParticles(
                            new VibrationParticleOption(user.getPositionSource(), data.getTravelTimeInTicks()), vec3.x, vec3.y, vec3.z, 1, 0.0, 0.0, 0.0, 0.0
                        );
                        user.onDataChanged();
                        data.getSelectionStrategy().startOver();
                    }
                );
        }

        private static void tryReloadVibrationParticle(ServerLevel level, VibrationSystem.Data data, VibrationSystem.User user) {
            if (data.shouldReloadVibrationParticle()) {
                if (data.currentVibration == null) {
                    data.setReloadVibrationParticle(false);
                } else {
                    Vec3 vec3 = data.currentVibration.pos();
                    PositionSource positionSource = user.getPositionSource();
                    Vec3 vec32 = positionSource.getPosition(level).orElse(vec3);
                    int i = data.getTravelTimeInTicks();
                    int j = user.calculateTravelTimeInTicks(data.currentVibration.distance());
                    double d = 1.0 - (double)i / j;
                    double e = Mth.lerp(d, vec3.x, vec32.x);
                    double f = Mth.lerp(d, vec3.y, vec32.y);
                    double g = Mth.lerp(d, vec3.z, vec32.z);
                    boolean bl = level.sendParticles(new VibrationParticleOption(positionSource, i), e, f, g, 1, 0.0, 0.0, 0.0, 0.0) > 0;
                    if (bl) {
                        data.setReloadVibrationParticle(false);
                    }
                }
            }
        }

        private static boolean receiveVibration(ServerLevel level, VibrationSystem.Data data, VibrationSystem.User user, VibrationInfo vibrationInfo) {
            BlockPos blockPos = BlockPos.containing(vibrationInfo.pos());
            BlockPos blockPos2 = user.getPositionSource().getPosition(level).map(BlockPos::containing).orElse(blockPos);
            if (user.requiresAdjacentChunksToBeTicking() && !areAdjacentChunksTicking(level, blockPos2)) {
                return false;
            }

            user.onReceiveVibration(
                level,
                blockPos,
                vibrationInfo.gameEvent(),
                vibrationInfo.getEntity(level).orElse(null),
                vibrationInfo.getProjectileOwner(level).orElse(null),
                VibrationSystem.Listener.distanceBetweenInBlocks(blockPos, blockPos2)
            );
            data.setCurrentVibration(null);
            return true;
        }

        private static boolean areAdjacentChunksTicking(Level level, BlockPos pos) {
            ChunkPos chunkPos = new ChunkPos(pos);

            for (int i = chunkPos.x - 1; i < chunkPos.x + 1; i++) {
                for (int j = chunkPos.z - 1; j < chunkPos.z + 1; j++) {
                    ChunkAccess chunkAccess = level.getChunkSource().getChunkNow(i, j);
                    if (chunkAccess == null || !level.shouldTickBlocksAt(chunkAccess.getPos().toLong())) {
                        return false;
                    }
                }
            }

            return true;
        }
    }

    interface User {
        int getListenerRadius();

        PositionSource getPositionSource();

        boolean canReceiveVibration(ServerLevel level, BlockPos pos, GameEvent gameEvent, GameEvent.Context context);

        void onReceiveVibration(ServerLevel level, BlockPos pos, GameEvent gameEvent, @Nullable Entity entity, @Nullable Entity playerEntity, float distance);

        default TagKey<GameEvent> getListenableEvents() {
            return GameEventTags.VIBRATIONS;
        }

        default boolean canTriggerAvoidVibration() {
            return false;
        }

        default boolean requiresAdjacentChunksToBeTicking() {
            return false;
        }

        default int calculateTravelTimeInTicks(float distance) {
            return Mth.floor(distance);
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

        default void onDataChanged() {
        }
    }
}

