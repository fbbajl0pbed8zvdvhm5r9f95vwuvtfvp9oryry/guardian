package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;

public class StayCloseToTarget {
    public static BehaviorControl<LivingEntity> create(Function<LivingEntity, Optional<PositionTracker>> function, Predicate<LivingEntity> predicate, int i, int j, float f) {
        return BehaviorBuilder.create((instance) -> {
            return instance.group(instance.registered(MemoryModuleType.LOOK_TARGET), instance.registered(MemoryModuleType.WALK_TARGET)).apply(instance, (BiFunction)((memoryAccessor, memoryAccessor2) -> {
                return (serverLevel, livingEntity, l) -> {
                    Optional<PositionTracker> optional = (Optional)function.apply(livingEntity);
                    if (!optional.isEmpty() && predicate.test(livingEntity)) {
                        PositionTracker positionTracker = (PositionTracker)optional.get();
                        if (livingEntity.position().closerThan(positionTracker.currentPosition(), (double)j)) {
                            return false;
                        } else {
                            PositionTracker positionTracker2 = (PositionTracker)optional.get();
                            memoryAccessor.set(positionTracker2);
                            memoryAccessor2.set(new WalkTarget(positionTracker2, f, i));
                            return true;
                        }
                    } else {
                        return false;
                    }
                };
            }));
        });
    }
}

