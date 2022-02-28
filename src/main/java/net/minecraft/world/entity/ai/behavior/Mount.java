package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public class Mount<E extends LivingEntity> extends Behavior<E> {
    private static final int CLOSE_ENOUGH_TO_START_RIDING_DIST = 1;
    private final float speedModifier;

    public Mount(float speedModifier) {
        super(
            ImmutableMap.of(
                MemoryModuleType.LOOK_TARGET,
                MemoryStatus.REGISTERED,
                MemoryModuleType.WALK_TARGET,
                MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.RIDE_TARGET,
                MemoryStatus.VALUE_PRESENT
            )
        );
        this.speedModifier = speedModifier;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, E owner) {
        return !owner.isPassenger();
    }

    @Override
    protected void start(ServerLevel level, E entity, long gameTime) {
        if (this.isCloseEnoughToStartRiding(entity)) {
            entity.startRiding(this.getRidableEntity(entity));
        } else {
            BehaviorUtils.setWalkAndLookTargetMemories(entity, this.getRidableEntity(entity), this.speedModifier, 1);
        }
    }

    private boolean isCloseEnoughToStartRiding(E livingEntity) {
        return this.getRidableEntity(livingEntity).closerThan(livingEntity, 1.0);
    }

    private Entity getRidableEntity(E livingEntity) {
        return livingEntity.getBrain().getMemory(MemoryModuleType.RIDE_TARGET).get();
    }
}

