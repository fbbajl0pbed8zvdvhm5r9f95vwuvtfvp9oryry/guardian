package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

public class StrollAroundPoi extends Behavior<PathfinderMob> {
    private static final int MIN_TIME_BETWEEN_STROLLS = 180;
    private static final int STROLL_MAX_XZ_DIST = 8;
    private static final int STROLL_MAX_Y_DIST = 6;
    private final MemoryModuleType<GlobalPos> memoryType;
    private long nextOkStartTime;
    private final int maxDistanceFromPoi;
    private final float speedModifier;

    public StrollAroundPoi(MemoryModuleType<GlobalPos> memoryType, float speedModifier, int maxDistanceFromPoi) {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED, memoryType, MemoryStatus.VALUE_PRESENT));
        this.memoryType = memoryType;
        this.speedModifier = speedModifier;
        this.maxDistanceFromPoi = maxDistanceFromPoi;
    }

    protected boolean checkExtraStartConditions(ServerLevel level, PathfinderMob owner) {
        Optional<GlobalPos> optional = owner.getBrain().getMemory(this.memoryType);
        return optional.isPresent()
            && level.dimension() == optional.get().dimension()
            && optional.get().pos().closerToCenterThan(owner.position(), this.maxDistanceFromPoi);
    }

    protected void start(ServerLevel level, PathfinderMob entity, long gameTime) {
        if (gameTime > this.nextOkStartTime) {
            Optional<Vec3> optional = Optional.ofNullable(LandRandomPos.getPos(entity, 8, 6));
            entity.getBrain().setMemory(MemoryModuleType.WALK_TARGET, optional.map(pos -> new WalkTarget(pos, this.speedModifier, 1)));
            this.nextOkStartTime = gameTime + 180L;
        }
    }
}

