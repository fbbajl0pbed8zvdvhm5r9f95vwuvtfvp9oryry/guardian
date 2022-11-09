package net.minecraft.world.entity.monster.piglin;

import java.util.function.Function;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.item.Items;

public class StopHoldingItemIfNoLongerAdmiring {
    public static BehaviorControl<Piglin> create() {
        return BehaviorBuilder.create((instance) -> {
            return instance.group(instance.absent(MemoryModuleType.ADMIRING_ITEM)).apply(instance, (Function)((memoryAccessor) -> {
                return (serverLevel, piglin, l) -> {
                    if (!piglin.getOffhandItem().isEmpty() && !piglin.getOffhandItem().is(Items.SHIELD)) {
                        PiglinAi.stopHoldingOffHandItem(piglin, true);
                        return true;
                    } else {
                        return false;
                    }
                };
            }));
        });
    }
}

