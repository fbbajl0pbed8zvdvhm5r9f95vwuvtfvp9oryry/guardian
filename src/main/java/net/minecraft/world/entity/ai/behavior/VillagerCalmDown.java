package net.minecraft.world.entity.ai.behavior;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class VillagerCalmDown {
    private static final int SAFE_DISTANCE_FROM_DANGER = 36;

    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create((instance) -> {
            return instance.group(instance.registered(MemoryModuleType.HURT_BY), instance.registered(MemoryModuleType.HURT_BY_ENTITY), instance.registered(MemoryModuleType.NEAREST_HOSTILE)).apply(instance, (Function3)((memoryAccessor, memoryAccessor2, memoryAccessor3) -> {
                return (serverLevel, livingEntity, l) -> {
                    boolean bl = instance.tryGet(memoryAccessor).isPresent() || instance.tryGet(memoryAccessor3).isPresent() || instance.tryGet(memoryAccessor2).filter((livingEntity2) -> {
                        return livingEntity2.distanceToSqr(livingEntity) <= 36.0;
                    }).isPresent();
                    if (!bl) {
                        memoryAccessor.erase();
                        memoryAccessor2.erase();
                        livingEntity.getBrain().updateActivityFromSchedule(serverLevel.getDayTime(), serverLevel.getGameTime());
                    }

                    return true;
                };
            }));
        });
    }
}

