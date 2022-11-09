package net.minecraft.entity.ai.brain.task;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.LookTarget;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.WalkTarget;

public class WalkTowardsLookTargetTask {
    public static Task<LivingEntity> create(Function<LivingEntity, Optional<LookTarget>> lookTargetFunction, int completionRange, int searchRange, float speed) {
        return TaskTriggerer.task(
            context -> context.group(context.queryMemoryOptional(MemoryModuleType.LOOK_TARGET), context.queryMemoryAbsent(MemoryModuleType.WALK_TARGET))
                .apply(context, (lookTarget, walkTarget) -> (world, entity, time) -> {
                    Optional<LookTarget> optional = lookTargetFunction.apply(entity);
                    if (optional.isEmpty()) {
                        return false;
                    }

                    LookTarget lookTargetx = optional.get();
                    if (entity.getPos().isInRange(lookTargetx.getPos(), searchRange)) {
                        return false;
                    }

                    LookTarget lookTarget2 = optional.get();
                    lookTarget.remember(lookTarget2);
                    walkTarget.remember(new WalkTarget(lookTarget2, speed, completionRange));
                    return true;
                })
        );
    }
}

