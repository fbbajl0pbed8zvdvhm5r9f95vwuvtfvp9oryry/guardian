package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.schedule.Activity;

public class WakeUp extends Behavior<LivingEntity> {
    public WakeUp() {
        super(ImmutableMap.of());
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, LivingEntity owner) {
        return !owner.getBrain().isActive(Activity.REST) && owner.isSleeping();
    }

    @Override
    protected void start(ServerLevel level, LivingEntity entity, long gameTime) {
        entity.stopSleeping();
    }
}

