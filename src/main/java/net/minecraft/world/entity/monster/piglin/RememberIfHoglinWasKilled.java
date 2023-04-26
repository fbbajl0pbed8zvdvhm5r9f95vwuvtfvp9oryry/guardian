package net.minecraft.world.entity.monster.piglin;

import java.util.function.BiFunction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class RememberIfHoglinWasKilled {
    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create((instance) -> {
            return instance.group(instance.present(MemoryModuleType.ATTACK_TARGET), instance.registered(MemoryModuleType.HUNTED_RECENTLY)).apply(instance, (BiFunction)((memoryAccessor, memoryAccessor2) -> {
                return (serverLevel, livingEntity, l) -> {
                    LivingEntity livingEntity2 = (LivingEntity)instance.get(memoryAccessor);
                    if (livingEntity2.getType() == EntityType.HOGLIN && livingEntity2.isDeadOrDying()) {
                        memoryAccessor2.setWithExpiry(true, (long)PiglinAi.TIME_BETWEEN_HUNTS.sample(livingEntity.level().random));
                    }

                    return true;
                };
            }));
        });
    }
}

