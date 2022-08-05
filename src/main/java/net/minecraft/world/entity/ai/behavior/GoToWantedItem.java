package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.item.ItemEntity;

public class GoToWantedItem<E extends LivingEntity> extends Behavior<E> {
    private final Predicate<E> predicate;
    private final int maxDistToWalk;
    private final float speedModifier;

    public GoToWantedItem(float speedModifier, boolean hasTarget, int maxDistToWalk) {
        this(livingEntity -> true, speedModifier, hasTarget, maxDistToWalk);
    }

    public GoToWantedItem(Predicate<E> predicate, float speedModifier, boolean hasTarget, int maxDistToWalk) {
        super(
            ImmutableMap.of(
                MemoryModuleType.LOOK_TARGET,
                MemoryStatus.REGISTERED,
                MemoryModuleType.WALK_TARGET,
                hasTarget ? MemoryStatus.REGISTERED : MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM,
                MemoryStatus.VALUE_PRESENT
            )
        );
        this.predicate = predicate;
        this.maxDistToWalk = maxDistToWalk;
        this.speedModifier = speedModifier;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, E owner) {
        return !this.isOnPickupCooldown(owner) && this.predicate.test(owner) && this.getClosestLovedItem(owner).closerThan(owner, this.maxDistToWalk);
    }

    @Override
    protected void start(ServerLevel level, E entity, long gameTime) {
        BehaviorUtils.setWalkAndLookTargetMemories(entity, this.getClosestLovedItem(entity), this.speedModifier, 0);
    }

    private boolean isOnPickupCooldown(E entity) {
        return entity.getBrain().checkMemory(MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS, MemoryStatus.VALUE_PRESENT);
    }

    private ItemEntity getClosestLovedItem(E entity) {
        return entity.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM).get();
    }
}

