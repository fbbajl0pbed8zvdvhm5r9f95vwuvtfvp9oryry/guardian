package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.memory.WalkTarget;

public class InteractWith<E extends LivingEntity, T extends LivingEntity> extends Behavior<E> {
    private final int maxDist;
    private final float speedModifier;
    private final EntityType<? extends T> type;
    private final int interactionRangeSqr;
    private final Predicate<T> targetFilter;
    private final Predicate<E> selfFilter;
    private final MemoryModuleType<T> memory;

    public InteractWith(
        EntityType<? extends T> type,
        int interactionRange,
        Predicate<E> selfFilter,
        Predicate<T> targetFilter,
        MemoryModuleType<T> memory,
        float speedModifier,
        int maxDist
    ) {
        super(
            ImmutableMap.of(
                MemoryModuleType.LOOK_TARGET,
                MemoryStatus.REGISTERED,
                MemoryModuleType.WALK_TARGET,
                MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
                MemoryStatus.VALUE_PRESENT
            )
        );
        this.type = type;
        this.speedModifier = speedModifier;
        this.interactionRangeSqr = interactionRange * interactionRange;
        this.maxDist = maxDist;
        this.targetFilter = targetFilter;
        this.selfFilter = selfFilter;
        this.memory = memory;
    }

    public static <T extends LivingEntity> InteractWith<LivingEntity, T> of(
        EntityType<? extends T> type, int interactionRange, MemoryModuleType<T> memory, float speedModifier, int maxDist
    ) {
        return new InteractWith<>(type, interactionRange, livingEntity -> true, livingEntity -> true, memory, speedModifier, maxDist);
    }

    public static <T extends LivingEntity> InteractWith<LivingEntity, T> of(
        EntityType<? extends T> type, int interactionRange, Predicate<T> targerFilter, MemoryModuleType<T> memory, float speedModifier, int maxDist
    ) {
        return new InteractWith<>(type, interactionRange, livingEntity -> true, targerFilter, memory, speedModifier, maxDist);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, E owner) {
        return this.selfFilter.test(owner) && this.seesAtLeastOneValidTarget(owner);
    }

    private boolean seesAtLeastOneValidTarget(E livingEntity) {
        NearestVisibleLivingEntities nearestVisibleLivingEntities = livingEntity.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).get();
        return nearestVisibleLivingEntities.contains(this::isTargetValid);
    }

    private boolean isTargetValid(LivingEntity livingEntity) {
        return this.type.equals(livingEntity.getType()) && this.targetFilter.test((T)livingEntity);
    }

    @Override
    protected void start(ServerLevel level, E entity, long gameTime) {
        Brain<?> brain = entity.getBrain();
        Optional<NearestVisibleLivingEntities> optional = brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
        if (!optional.isEmpty()) {
            NearestVisibleLivingEntities nearestVisibleLivingEntities = optional.get();
            nearestVisibleLivingEntities.findClosest(livingEntity2 -> this.canInteract(entity, livingEntity2)).ifPresent(livingEntity -> {
                brain.setMemory(this.memory, (T)livingEntity);
                brain.setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(livingEntity, true));
                brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(new EntityTracker(livingEntity, false), this.speedModifier, this.maxDist));
            });
        }
    }

    private boolean canInteract(E livingEntity, LivingEntity livingEntity2) {
        return this.type.equals(livingEntity2.getType())
            && livingEntity2.distanceToSqr(livingEntity) <= this.interactionRangeSqr
            && this.targetFilter.test((T)livingEntity2);
    }
}

