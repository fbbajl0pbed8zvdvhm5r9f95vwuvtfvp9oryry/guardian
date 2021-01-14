package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.RandomPos;
import net.minecraft.world.phys.Vec3;

public class StrollAroundPoi extends Behavior<PathfinderMob> {
    private final MemoryModuleType<GlobalPos> memoryType;
    private long nextOkStartTime;
    private final int maxDistanceFromPoi;
    private float speedModifier;

    public StrollAroundPoi(MemoryModuleType<GlobalPos> memoryModuleType, float f, int i) {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED, memoryModuleType, MemoryStatus.VALUE_PRESENT));
        this.memoryType = memoryModuleType;
        this.speedModifier = f;
        this.maxDistanceFromPoi = i;
    }

    protected boolean checkExtraStartConditions(ServerLevel level, PathfinderMob owner) {
        Optional<GlobalPos> optional = owner.getBrain().getMemory(this.memoryType);
        return optional.isPresent()
            && level.dimension() == optional.get().dimension()
            && optional.get().pos().closerThan(owner.position(), this.maxDistanceFromPoi);
    }

    protected void start(ServerLevel level, PathfinderMob entity, long gameTime) {
        if (gameTime > this.nextOkStartTime) {
            Optional<Vec3> optional = Optional.ofNullable(RandomPos.getLandPos(entity, 8, 6));
            entity.getBrain().setMemory(MemoryModuleType.WALK_TARGET, optional.map(vec3 -> new WalkTarget(vec3, this.speedModifier, 1)));
            this.nextOkStartTime = gameTime + 180L;
        }
    }
}

