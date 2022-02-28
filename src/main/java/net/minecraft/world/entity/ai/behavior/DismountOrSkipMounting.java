package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.function.BiPredicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public class DismountOrSkipMounting<E extends LivingEntity, T extends Entity> extends Behavior<E> {
    private final int maxWalkDistToRideTarget;
    private final BiPredicate<E, Entity> dontRideIf;

    public DismountOrSkipMounting(int maxWalkDistToRideTarget, BiPredicate<E, Entity> dontRideIf) {
        super(ImmutableMap.of(MemoryModuleType.RIDE_TARGET, MemoryStatus.REGISTERED));
        this.maxWalkDistToRideTarget = maxWalkDistToRideTarget;
        this.dontRideIf = dontRideIf;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, E owner) {
        Entity entity = owner.getVehicle();
        Entity entity2 = owner.getBrain().getMemory(MemoryModuleType.RIDE_TARGET).orElse(null);
        if (entity == null && entity2 == null) {
            return false;
        }

        Entity entity3 = entity == null ? entity2 : entity;
        return !this.isVehicleValid(owner, entity3) || this.dontRideIf.test(owner, entity3);
    }

    private boolean isVehicleValid(E entity, Entity vehicle) {
        return vehicle.isAlive() && vehicle.closerThan(entity, this.maxWalkDistToRideTarget) && vehicle.level == entity.level;
    }

    @Override
    protected void start(ServerLevel level, E entity, long gameTime) {
        entity.stopRiding();
        entity.getBrain().eraseMemory(MemoryModuleType.RIDE_TARGET);
    }
}

