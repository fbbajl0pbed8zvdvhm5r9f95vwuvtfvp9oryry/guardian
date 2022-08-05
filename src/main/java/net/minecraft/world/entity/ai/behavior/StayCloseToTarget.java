package net.minecraft.world.entity.ai.behavior;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public class StayCloseToTarget<E extends LivingEntity> extends Behavior<E> {
    private final Function<LivingEntity, Optional<PositionTracker>> targetPositionGetter;
    private final int closeEnough;
    private final int tooFar;
    private final float speedModifier;

    public StayCloseToTarget(Function<LivingEntity, Optional<PositionTracker>> targetPositionGetter, int closeEnough, int tooFar, float speedModifier) {
        super(Map.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT));
        this.targetPositionGetter = targetPositionGetter;
        this.closeEnough = closeEnough;
        this.tooFar = tooFar;
        this.speedModifier = speedModifier;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, E owner) {
        Optional<PositionTracker> optional = this.targetPositionGetter.apply(owner);
        if (optional.isEmpty()) {
            return false;
        }

        PositionTracker positionTracker = optional.get();
        return !owner.position().closerThan(positionTracker.currentPosition(), this.tooFar);
    }

    @Override
    protected void start(ServerLevel level, E entity, long gameTime) {
        BehaviorUtils.setWalkAndLookTargetMemories(entity, this.targetPositionGetter.apply(entity).get(), this.speedModifier, this.closeEnough);
    }
}

