package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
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
    private final PoiType poiType;
    private final MemoryModuleType<GlobalPos> memoryToAcquire;
    private final boolean onlyIfAdult;
    private final Optional<Byte> onPoiAcquisitionEvent;
    private long nextScheduledStart;
    private final Long2ObjectMap<AcquirePoi.JitteredLinearRetry> batchCache = new Long2ObjectOpenHashMap<>();

    public AcquirePoi(
        PoiType poiType, MemoryModuleType<GlobalPos> memoryModuleType, MemoryModuleType<GlobalPos> memoryModuleType2, boolean bl, Optional<Byte> optional
    ) {
        super(constructEntryConditionMap(memoryModuleType, memoryModuleType2));
        this.poiType = poiType;
        this.memoryToAcquire = memoryModuleType2;
        this.onlyIfAdult = bl;
        this.onPoiAcquisitionEvent = optional;
    }

    public AcquirePoi(PoiType poiType, MemoryModuleType<GlobalPos> memoryModuleType, boolean bl, Optional<Byte> optional) {
        this(poiType, memoryModuleType, memoryModuleType, bl, optional);
    }

    private static ImmutableMap<MemoryModuleType<?>, MemoryStatus> constructEntryConditionMap(
        MemoryModuleType<GlobalPos> memoryModuleType, MemoryModuleType<GlobalPos> memoryModuleType2
    ) {
        Builder<MemoryModuleType<?>, MemoryStatus> builder = ImmutableMap.builder();
        builder.put(memoryModuleType, MemoryStatus.VALUE_ABSENT);
        if (memoryModuleType2 != memoryModuleType) {
            builder.put(memoryModuleType2, MemoryStatus.VALUE_ABSENT);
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
        this.batchCache.long2ObjectEntrySet().removeIf(entry -> !entry.getValue().isStillValid(gameTime));
        Predicate<BlockPos> predicate = blockPos -> {
            AcquirePoi.JitteredLinearRetry jitteredLinearRetry = this.batchCache.get(blockPos.asLong());
            if (jitteredLinearRetry == null) {
                return true;
            }

            if (!jitteredLinearRetry.shouldRetry(gameTime)) {
                return false;
            }

            jitteredLinearRetry.markAttempt(gameTime);
            return true;
        };
        Set<BlockPos> set = poiManager.findAllClosestFirst(this.poiType.getPredicate(), predicate, entity.blockPosition(), 48, PoiManager.Occupancy.HAS_SPACE)
            .limit(5L)
            .collect(Collectors.toSet());
        Path path = entity.getNavigation().createPath(set, this.poiType.getValidRange());
        if (path != null && path.canReach()) {
            BlockPos blockPos = path.getTarget();
            poiManager.getType(blockPos).ifPresent(poiType -> {
                poiManager.take(this.poiType.getPredicate(), blockPos2x -> blockPos2x.equals(blockPos), blockPos, 1);
                entity.getBrain().setMemory(this.memoryToAcquire, GlobalPos.of(level.dimension(), blockPos));
                this.onPoiAcquisitionEvent.ifPresent(byte_ -> level.broadcastEntityEvent(entity, byte_));
                this.batchCache.clear();
                DebugPackets.sendPoiTicketCountPacket(level, blockPos);
            });
        } else {
            for (BlockPos blockPos2 : set) {
                this.batchCache.computeIfAbsent(blockPos2.asLong(), m -> new AcquirePoi.JitteredLinearRetry(entity.level.random, gameTime));
            }
        }
    }

    static class JitteredLinearRetry {
        private static final int MIN_INTERVAL_INCREASE = 40;
        private static final int MAX_INTERVAL_INCREASE = 80;
        private static final int MAX_RETRY_PATHFINDING_INTERVAL = 400;
        private final Random random;
        private long previousAttemptTimestamp;
        private long nextScheduledAttemptTimestamp;
        private int currentDelay;

        JitteredLinearRetry(Random random, long l) {
            this.random = random;
            this.markAttempt(l);
        }

        public void markAttempt(long l) {
            this.previousAttemptTimestamp = l;
            int i = this.currentDelay + this.random.nextInt(40) + 40;
            this.currentDelay = Math.min(i, 400);
            this.nextScheduledAttemptTimestamp = l + this.currentDelay;
        }

        public boolean isStillValid(long l) {
            return l - this.previousAttemptTimestamp < 400L;
        }

        public boolean shouldRetry(long l) {
            return l >= this.nextScheduledAttemptTimestamp;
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

