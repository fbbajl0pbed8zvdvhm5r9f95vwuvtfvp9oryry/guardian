package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public class BecomePassiveIfMemoryPresent extends Behavior<LivingEntity> {
    private final int pacifyDuration;

    public BecomePassiveIfMemoryPresent(MemoryModuleType<?> moduleType, int pacifyDuration) {
        super(
            ImmutableMap.of(
                MemoryModuleType.ATTACK_TARGET,
                MemoryStatus.REGISTERED,
                MemoryModuleType.PACIFIED,
                MemoryStatus.VALUE_ABSENT,
                moduleType,
                MemoryStatus.VALUE_PRESENT
            )
        );
        this.pacifyDuration = pacifyDuration;
    }

    @Override
    protected void start(ServerLevel level, LivingEntity entity, long gameTime) {
        entity.getBrain().setMemoryWithExpiry(MemoryModuleType.PACIFIED, true, this.pacifyDuration);
        entity.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
    }
}

