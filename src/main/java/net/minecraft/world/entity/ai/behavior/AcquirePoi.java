package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.pathfinder.Path;

public class AcquirePoi extends Behavior<PathfinderMob> {
    private static final int BATCH_SIZE = 5;
    private static final int RATE = 20;
    public static final int SCAN_RANGE = 48;
    private final Predicate<Holder<PoiType>> poiType;
    private final MemoryModuleType<GlobalPos> memoryToAcquire;
    private final boolean onlyIfAdult;
    private final Optional<Byte> onPoiAcquisitionEvent;
    private long nextScheduledStart;
    private final Long2ObjectMap<AcquirePoi.JitteredLinearRetry> batchCache = new Long2ObjectOpenHashMap<>();

    public AcquirePoi(
        Predicate<Holder<PoiType>> poiType,
        MemoryModuleType<GlobalPos> memoryKey,
        MemoryModuleType<GlobalPos> memoryToAcquire,
        boolean onlyIfAdult,
        Optional<Byte> onPoiAcquisitionEvent
    ) {
        super(constructEntryConditionMap(memoryKey, memoryToAcquire));
        this.poiType = poiType;
        this.memoryToAcquire = memoryToAcquire;
        this.onlyIfAdult = onlyIfAdult;
        this.onPoiAcquisitionEvent = onPoiAcquisitionEvent;
    }

    public AcquirePoi(
        Predicate<Holder<PoiType>> poiType, MemoryModuleType<GlobalPos> memoryToAcquire, boolean onlyIfAdult, Optional<Byte> onPoiAcquisitionEvent
    ) {
        this(poiType, memoryToAcquire, memoryToAcquire, onlyIfAdult, onPoiAcquisitionEvent);
    }

    private static ImmutableMap<MemoryModuleType<?>, MemoryStatus> constructEntryConditionMap(
        MemoryModuleType<GlobalPos> memoryKey, MemoryModuleType<GlobalPos> memoryToAcquire
    ) {
        Builder<MemoryModuleType<?>, MemoryStatus> builder = ImmutableMap.builder();
        builder.put(memoryKey, MemoryStatus.VALUE_ABSENT);
        if (memoryToAcquire != memoryKey) {
            builder.put(memoryToAcquire, MemoryStatus.VALUE_ABSENT);
        }

        return builder.build();
    }

    protected boolean checkExtraStartConditions(ServerLevel level, PathfinderMob owner) {
        if (this.onlyIfAdult && owner.isBaby()) {
            return false;
        } else if (this.nextScheduledStart == 0L) {
            this.nextScheduledStart = owner.level.getGameTime() + level.random.nextInt(20);
            return false;
        } else {
            return level.getGameTime() >= this.nextScheduledStart;
        }
    }

    protected void start(ServerLevel level, PathfinderMob entity, long gameTime) {
        this.nextScheduledStart = gameTime + 20L + level.getRandom().nextInt(20);
        PoiManager poiManager = level.getPoiManager();
        this.batchCache.long2ObjectEntrySet().removeIf(jitter -> !jitter.getValue().isStillValid(gameTime));
        Predicate<BlockPos> predicate = pos -> {
            AcquirePoi.JitteredLinearRetry jitteredLinearRetry = this.batchCache.get(pos.asLong());
            if (jitteredLinearRetry == null) {
                return true;
            }

            if (!jitteredLinearRetry.shouldRetry(gameTime)) {
                return false;
            }

            jitteredLinearRetry.markAttempt(gameTime);
            return true;
        };
        Set<Pair<Holder<PoiType>, BlockPos>> set = poiManager.findAllClosestFirstWithType(
                this.poiType, predicate, entity.blockPosition(), 48, PoiManager.Occupancy.HAS_SPACE
            )
            .limit(5L)
            .collect(Collectors.toSet());
        Path path = findPathToPois(entity, set);
        if (path != null && path.canReach()) {
            BlockPos blockPos = path.getTarget();
            poiManager.getType(blockPos).ifPresent(holder -> {
                poiManager.take(this.poiType, (holderx, blockPos2) -> blockPos2.equals(blockPos), blockPos, 1);
                entity.getBrain().setMemory(this.memoryToAcquire, GlobalPos.of(level.dimension(), blockPos));
                this.onPoiAcquisitionEvent.ifPresent(event -> level.broadcastEntityEvent(entity, event));
                this.batchCache.clear();
                DebugPackets.sendPoiTicketCountPacket(level, blockPos);
            });
        } else {
            for (Pair<Holder<PoiType>, BlockPos> pair : set) {
                this.batchCache.computeIfAbsent(pair.getSecond().asLong(), key -> new AcquirePoi.JitteredLinearRetry(entity.level.random, gameTime));
            }
        }
    }

    @Nullable
    public static Path findPathToPois(Mob mob, Set<Pair<Holder<PoiType>, BlockPos>> set) {
        if (set.isEmpty()) {
            return null;
        }

        Set<BlockPos> set2 = new HashSet<>();
        int i = 1;

        for (Pair<Holder<PoiType>, BlockPos> pair : set) {
            i = Math.max(i, pair.getFirst().value().validRange());
            set2.add(pair.getSecond());
        }

        return mob.getNavigation().createPath(set2, i);
    }

    static class JitteredLinearRetry {
        private static final int MIN_INTERVAL_INCREASE = 40;
        private static final int MAX_INTERVAL_INCREASE = 80;
        private static final int MAX_RETRY_PATHFINDING_INTERVAL = 400;
        private final RandomSource random;
        private long previousAttemptTimestamp;
        private long nextScheduledAttemptTimestamp;
        private int currentDelay;

        JitteredLinearRetry(RandomSource random, long timestamp) {
            this.random = random;
            this.markAttempt(timestamp);
        }

        public void markAttempt(long timestamp) {
            this.previousAttemptTimestamp = timestamp;
            int i = this.currentDelay + this.random.nextInt(40) + 40;
            this.currentDelay = Math.min(i, 400);
            this.nextScheduledAttemptTimestamp = timestamp + this.currentDelay;
        }

        public boolean isStillValid(long timestamp) {
            return timestamp - this.previousAttemptTimestamp < 400L;
        }

        public boolean shouldRetry(long timestamp) {
            return timestamp >= this.nextScheduledAttemptTimestamp;
        }

        @Override
        public String toString() {
            return "RetryMarker{, previousAttemptAt="
                + this.previousAttemptTimestamp
                + ", nextScheduledAttemptAt="
                + this.nextScheduledAttemptTimestamp
                + ", currentDelay="
                + this.currentDelay
                + "}";
        }
    }
}

