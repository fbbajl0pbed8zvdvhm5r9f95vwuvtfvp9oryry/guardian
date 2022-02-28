package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;

public class SetEntityLookTarget extends Behavior<LivingEntity> {
    private final Predicate<LivingEntity> predicate;
    private final float maxDistSqr;
    private Optional<LivingEntity> nearestEntityMatchingTest = Optional.empty();

    public SetEntityLookTarget(TagKey<EntityType<?>> predicateTag, float maxDist) {
        this(entity -> entity.getType().is(predicateTag), maxDist);
    }

    public SetEntityLookTarget(MobCategory predicateCategory, float maxDist) {
        this(entity -> predicateCategory.equals(entity.getType().getCategory()), maxDist);
    }

    public SetEntityLookTarget(EntityType<?> predicateType, float maxDist) {
        this(entity -> predicateType.equals(entity.getType()), maxDist);
    }

    public SetEntityLookTarget(float maxDist) {
        this(entity -> true, maxDist);
    }

    public SetEntityLookTarget(Predicate<LivingEntity> predicate, float maxDist) {
        super(
            ImmutableMap.of(
                MemoryModuleType.LOOK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT
            )
        );
        this.predicate = predicate;
        this.maxDistSqr = maxDist * maxDist;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, LivingEntity owner) {
        NearestVisibleLivingEntities nearestVisibleLivingEntities = owner.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).get();
        this.nearestEntityMatchingTest = nearestVisibleLivingEntities.findClosest(this.predicate.and(entity -> entity.distanceToSqr(owner) <= this.maxDistSqr));
        return this.nearestEntityMatchingTest.isPresent();
    }

    @Override
    protected void start(ServerLevel level, LivingEntity entity, long gameTime) {
        entity.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(this.nearestEntityMatchingTest.get(), true));
        this.nearestEntityMatchingTest = Optional.empty();
    }
}

