package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;

public class SetLookAndInteract extends Behavior<LivingEntity> {
    private final EntityType<?> type;
    private final int interactionRangeSqr;
    private final Predicate<LivingEntity> targetFilter;
    private final Predicate<LivingEntity> selfFilter;

    public SetLookAndInteract(EntityType<?> type, int interactionRange, Predicate<LivingEntity> selfFilter, Predicate<LivingEntity> targetFilter) {
        super(
            ImmutableMap.of(
                MemoryModuleType.LOOK_TARGET,
                MemoryStatus.REGISTERED,
                MemoryModuleType.INTERACTION_TARGET,
                MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
                MemoryStatus.VALUE_PRESENT
            )
        );
        this.type = type;
        this.interactionRangeSqr = interactionRange * interactionRange;
        this.targetFilter = targetFilter;
        this.selfFilter = selfFilter;
    }

    public SetLookAndInteract(EntityType<?> type, int interactionRange) {
        this(type, interactionRange, self -> true, target -> true);
    }

    @Override
    public boolean checkExtraStartConditions(ServerLevel level, LivingEntity owner) {
        return this.selfFilter.test(owner) && this.getVisibleEntities(owner).contains(this::isMatchingTarget);
    }

    @Override
    public void start(ServerLevel level, LivingEntity entity, long gameTime) {
        super.start(level, entity, gameTime);
        Brain<?> brain = entity.getBrain();
        brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
            .flatMap(visible -> visible.findClosest(entityx -> entityx.distanceToSqr(entity) <= this.interactionRangeSqr && this.isMatchingTarget(entityx)))
            .ifPresent(matched -> {
                brain.setMemory(MemoryModuleType.INTERACTION_TARGET, matched);
                brain.setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(matched, true));
            });
    }

    private boolean isMatchingTarget(LivingEntity livingEntity) {
        return this.type.equals(livingEntity.getType()) && this.targetFilter.test(livingEntity);
    }

    private NearestVisibleLivingEntities getVisibleEntities(LivingEntity livingEntity) {
        return livingEntity.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).get();
    }
}

