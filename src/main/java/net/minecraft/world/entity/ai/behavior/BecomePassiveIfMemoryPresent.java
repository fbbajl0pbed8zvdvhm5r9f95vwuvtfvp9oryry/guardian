package net.minecraft.world.entity.ai.behavior;

import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class BecomePassiveIfMemoryPresent {
    public static BehaviorControl<LivingEntity> create(MemoryModuleType<?> memoryModuleType, int i) {
        return BehaviorBuilder.create((instance) -> {
            return instance.group(instance.registered(MemoryModuleType.ATTACK_TARGET), instance.absent(MemoryModuleType.PACIFIED), instance.present(memoryModuleType)).apply(instance, (App)instance.point(() -> {
                return "[BecomePassive if " + memoryModuleType + " present]";
            }, (memoryAccessor, memoryAccessor2, memoryAccessor3) -> {
                return (serverLevel, livingEntity, l) -> {
                    memoryAccessor2.setWithExpiry(true, (long)i);
                    memoryAccessor.erase();
                    return true;
                };
            }));
        });
    }
}

