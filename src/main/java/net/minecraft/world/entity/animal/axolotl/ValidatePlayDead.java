package net.minecraft.world.entity.animal.axolotl;

import java.util.function.BiFunction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class ValidatePlayDead {
    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create((instance) -> {
            return instance.group(instance.present(MemoryModuleType.PLAY_DEAD_TICKS), instance.registered(MemoryModuleType.HURT_BY_ENTITY)).apply(instance, (BiFunction)((memoryAccessor, memoryAccessor2) -> {
                return (serverLevel, livingEntity, l) -> {
                    int i = (Integer)instance.get(memoryAccessor);
                    if (i <= 0) {
                        memoryAccessor.erase();
                        memoryAccessor2.erase();
                        livingEntity.getBrain().useDefaultActivity();
                    } else {
                        memoryAccessor.set(i - 1);
                    }

                    return true;
                };
            }));
        });
    }
}

