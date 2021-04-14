package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;

public class InteractWith<E extends LivingEntity, T extends LivingEntity> extends Behavior<E> {
    private final int maxDist;
    private final float speedModifier;
    private final EntityType<? extends T> type;
    private final int interactionRangeSqr;
    private final Predicate<T> targetFilter;
    private final Predicate<E> selfFilter;
    private final MemoryModuleType<T> memory;

    public InteractWith(EntityType<? extends T> entityType, int i, Predicate<E> predicate, Predicate<T> predicate2, MemoryModuleType<T> memoryModuleType, float f, int j) {
        super(ImmutableMap.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED, MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT));
        this.type = entityType;
        this.speedModifier = f;
        this.interactionRangeSqr = i * i;
        this.maxDist = j;
        this.targetFilter = predicate2;
        this.selfFilter = predicate;
        this.memory = memoryModuleType;
    }

    public static <T extends LivingEntity> InteractWith<LivingEntity, T> of(EntityType<? extends T> entityType, int i, MemoryModuleType<T> memoryModuleType, float f, int j) {
        return new InteractWith(entityType, i, (livingEntity) -> {
            return true;
        }, (livingEntity) -> {
            return true;
        }, memoryModuleType, f, j);
    }

    public static <T extends LivingEntity> InteractWith<LivingEntity, T> of(EntityType<? extends T> entityType, int i, Predicate<T> predicate, MemoryModuleType<T> memoryModuleType, float f, int j) {
        return new InteractWith(entityType, i, (livingEntity) -> {
            return true;
        }, predicate, memoryModuleType, f, j);
    }

    protected boolean checkExtraStartConditions(ServerLevel serverLevel, E livingEntity) {
        return this.selfFilter.test(livingEntity) && this.seesAtLeastOneValidTarget(livingEntity);
    }

    private boolean seesAtLeastOneValidTarget(E livingEntity) {
        List<LivingEntity> list = (List)livingEntity.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).get();
        return list.stream().anyMatch(this::isTargetValid);
    }

    private boolean isTargetValid(LivingEntity livingEntity) {
        return this.type.equals(livingEntity.getType()) && this.targetFilter.test(livingEntity);
    }

    protected void start(ServerLevel serverLevel, E livingEntity, long l) {
        Brain<?> brain = livingEntity.getBrain();
        brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).ifPresent((list) -> {
            list.stream().filter((livingEntityx) -> {
                return this.type.equals(livingEntityx.getType());
            }).map((livingEntityx) -> {
                return livingEntityx;
            }).filter((livingEntity2) -> {
                return livingEntity2.distanceToSqr(livingEntity) <= (double)this.interactionRangeSqr;
            }).filter(this.targetFilter).findFirst().ifPresent((livingEntityx) -> {
                brain.setMemory(this.memory, (Object)livingEntityx);
                brain.setMemory(MemoryModuleType.LOOK_TARGET, (Object)(new EntityTracker(livingEntityx, true)));
                brain.setMemory(MemoryModuleType.WALK_TARGET, (Object)(new WalkTarget(new EntityTracker(livingEntityx, false), this.speedModifier, this.maxDist)));
            });
        });
    }
}

