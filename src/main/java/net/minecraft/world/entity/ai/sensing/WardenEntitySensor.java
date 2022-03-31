package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.warden.Warden;

public class WardenEntitySensor extends Sensor<LivingEntity> {
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryModuleType.NEAREST_ATTACKABLE);
    }

    protected void doTick(ServerLevel serverLevel, LivingEntity livingEntity) {
        livingEntity.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).flatMap((nearestVisibleLivingEntities) -> {
            return nearestVisibleLivingEntities.findClosest((livingEntity) -> {
                return Warden.canTargetEntity(livingEntity) && livingEntity.getType() == EntityType.PLAYER;
            }, (livingEntity) -> {
                return Warden.canTargetEntity(livingEntity) && livingEntity.getType() != EntityType.PLAYER;
            });
        }).ifPresentOrElse((livingEntity2) -> {
            livingEntity.getBrain().setMemory(MemoryModuleType.NEAREST_ATTACKABLE, (Object)livingEntity2);
        }, () -> {
            livingEntity.getBrain().eraseMemory(MemoryModuleType.NEAREST_ATTACKABLE);
        });
    }
}

