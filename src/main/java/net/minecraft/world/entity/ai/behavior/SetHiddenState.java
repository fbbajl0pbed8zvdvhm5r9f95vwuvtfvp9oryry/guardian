package net.minecraft.world.entity.ai.behavior;

import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.apache.commons.lang3.mutable.MutableInt;

public class SetHiddenState {
    private static final int HIDE_TIMEOUT = 300;

    public static BehaviorControl<LivingEntity> create(int i, int j) {
        int k = i * 20;
        MutableInt mutableInt = new MutableInt(0);
        return BehaviorBuilder.create((instance) -> {
            return instance.group(instance.present(MemoryModuleType.HIDING_PLACE), instance.present(MemoryModuleType.HEARD_BELL_TIME)).apply(instance, (BiFunction)((memoryAccessor, memoryAccessor2) -> {
                return (serverLevel, livingEntity, l) -> {
                    long m = (Long)instance.get(memoryAccessor2);
                    boolean bl = m + 300L <= l;
                    if (mutableInt.getValue() <= k && !bl) {
                        BlockPos blockPos = ((GlobalPos)instance.get(memoryAccessor)).pos();
                        if (blockPos.closerThan(livingEntity.blockPosition(), (double)j)) {
                            mutableInt.increment();
                        }

                        return true;
                    } else {
                        memoryAccessor2.erase();
                        memoryAccessor.erase();
                        livingEntity.getBrain().updateActivityFromSchedule(serverLevel.getDayTime(), serverLevel.getGameTime());
                        mutableInt.setValue(0);
                        return true;
                    }
                };
            }));
        });
    }
}

