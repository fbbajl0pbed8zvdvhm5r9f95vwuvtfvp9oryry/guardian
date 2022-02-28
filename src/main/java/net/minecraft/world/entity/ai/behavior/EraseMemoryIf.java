package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public class EraseMemoryIf<E extends LivingEntity> extends Behavior<E> {
    private final Predicate<E> predicate;
    private final MemoryModuleType<?> memoryType;

    public EraseMemoryIf(Predicate<E> predicate, MemoryModuleType<?> memoryType) {
        super(ImmutableMap.of(memoryType, MemoryStatus.VALUE_PRESENT));
        this.predicate = predicate;
        this.memoryType = memoryType;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, E owner) {
        return this.predicate.test(owner);
    }

    @Override
    protected void start(ServerLevel level, E entity, long gameTime) {
        entity.getBrain().eraseMemory(this.memoryType);
    }
}

