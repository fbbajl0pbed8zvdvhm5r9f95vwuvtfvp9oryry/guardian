package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;

public class StayCloseToTarget {
    public static BehaviorControl<LivingEntity> create(
        Function<LivingEntity, Optional<PositionTracker>> targetPositionGetter, int closeEnoughDist, int tooClose, float speedModifier
    ) {
        return BehaviorBuilder.create(
            instance -> instance.group(instance.registered(MemoryModuleType.LOOK_TARGET), instance.absent(MemoryModuleType.WALK_TARGET))
                .apply(instance, (lookTarget, walkTarget) -> (level, entity, gameTime) -> {
                    Optional<PositionTracker> optional = targetPositionGetter.apply(entity);
                    if (optional.isEmpty()) {
                        return false;
                    }

                    PositionTracker positionTracker = optional.get();
                    if (entity.position().closerThan(positionTracker.currentPosition(), tooClose)) {
                        return false;
                    }

                    PositionTracker positionTracker2 = optional.get();
                    lookTarget.set(positionTracker2);
                    walkTarget.set(new WalkTarget(positionTracker2, speedModifier, closeEnoughDist));
                    return true;
                })
        );
    }
}

