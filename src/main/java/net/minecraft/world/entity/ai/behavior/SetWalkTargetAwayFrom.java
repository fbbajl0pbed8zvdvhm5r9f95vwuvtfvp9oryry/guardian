package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

public class SetWalkTargetAwayFrom<T> extends Behavior<PathfinderMob> {
    private final MemoryModuleType<T> walkAwayFromMemory;
    private final float speedModifier;
    private final int desiredDistance;
    private final Function<T, Vec3> toPosition;

    public SetWalkTargetAwayFrom(
        MemoryModuleType<T> walkTargetAwayFromMemory, float speedModifier, int desiredDistance, boolean hasTarget, Function<T, Vec3> toPosition
    ) {
        super(
            ImmutableMap.of(
                MemoryModuleType.WALK_TARGET,
                hasTarget ? MemoryStatus.REGISTERED : MemoryStatus.VALUE_ABSENT,
                walkTargetAwayFromMemory,
                MemoryStatus.VALUE_PRESENT
            )
        );
        this.walkAwayFromMemory = walkTargetAwayFromMemory;
        this.speedModifier = speedModifier;
        this.desiredDistance = desiredDistance;
        this.toPosition = toPosition;
    }

    public static SetWalkTargetAwayFrom<BlockPos> pos(
        MemoryModuleType<BlockPos> walkTargetAwayFromMemory, float speedModifier, int desiredDistance, boolean hasTarget
    ) {
        return new SetWalkTargetAwayFrom<>(walkTargetAwayFromMemory, speedModifier, desiredDistance, hasTarget, Vec3::atBottomCenterOf);
    }

    public static SetWalkTargetAwayFrom<? extends Entity> entity(
        MemoryModuleType<? extends Entity> walkTargetAwayFromMemory, float speedModifier, int desiredDistance, boolean hasTarget
    ) {
        return new SetWalkTargetAwayFrom<>(walkTargetAwayFromMemory, speedModifier, desiredDistance, hasTarget, Entity::position);
    }

    protected boolean checkExtraStartConditions(ServerLevel level, PathfinderMob owner) {
        return this.alreadyWalkingAwayFromPosWithSameSpeed(owner) ? false : owner.position().closerThan(this.getPosToAvoid(owner), this.desiredDistance);
    }

    private Vec3 getPosToAvoid(PathfinderMob pathfinder) {
        return this.toPosition.apply(pathfinder.getBrain().getMemory(this.walkAwayFromMemory).get());
    }

    private boolean alreadyWalkingAwayFromPosWithSameSpeed(PathfinderMob pathfinder) {
        if (!pathfinder.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)) {
            return false;
        }

        WalkTarget walkTarget = pathfinder.getBrain().getMemory(MemoryModuleType.WALK_TARGET).get();
        if (walkTarget.getSpeedModifier() != this.speedModifier) {
            return false;
        }

        Vec3 vec3 = walkTarget.getTarget().currentPosition().subtract(pathfinder.position());
        Vec3 vec32 = this.getPosToAvoid(pathfinder).subtract(pathfinder.position());
        return vec3.dot(vec32) < 0.0;
    }

    protected void start(ServerLevel level, PathfinderMob entity, long gameTime) {
        moveAwayFrom(entity, this.getPosToAvoid(entity), this.speedModifier);
    }

    private static void moveAwayFrom(PathfinderMob pathfinder, Vec3 pos, float speedModifier) {
        for (int i = 0; i < 10; i++) {
            Vec3 vec3 = LandRandomPos.getPosAway(pathfinder, 16, 7, pos);
            if (vec3 != null) {
                pathfinder.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(vec3, speedModifier, 0));
                return;
            }
        }
    }
}

