package net.minecraft;

import com.google.common.collect.ImmutableMap;
import net.minecraft.entity.ai.brain.MemoryModuleState;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.task.Task;
import net.minecraft.entity.mob.HoglinEntity;
import net.minecraft.server.world.ServerWorld;

public class class_4826<E extends class_4836> extends Task<E> {
    public class_4826() {
        super(
            ImmutableMap.of(
                MemoryModuleType.NEAREST_VISIBLE_ADULT_HOGLIN,
                MemoryModuleState.VALUE_PRESENT,
                MemoryModuleType.ANGRY_AT,
                MemoryModuleState.VALUE_ABSENT,
                MemoryModuleType.HUNTED_RECENTLY,
                MemoryModuleState.VALUE_ABSENT,
                MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLINS,
                MemoryModuleState.REGISTERED
            )
        );
    }

    protected boolean shouldRun(ServerWorld serverWorld, class_4836 hostileEntity) {
        return !hostileEntity.isBaby() && !class_4838.method_24754(hostileEntity);
    }

    protected void run(ServerWorld serverWorld, E hostileEntity, long l) {
        HoglinEntity hoglinEntity = hostileEntity.getBrain().getOptionalMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT_HOGLIN).get();
        class_4838.method_24750(hostileEntity, hoglinEntity);
        class_4838.method_24762(hostileEntity);
        class_4838.method_24742(hostileEntity, hoglinEntity);
        class_4838.method_24758(hostileEntity);
    }
}

