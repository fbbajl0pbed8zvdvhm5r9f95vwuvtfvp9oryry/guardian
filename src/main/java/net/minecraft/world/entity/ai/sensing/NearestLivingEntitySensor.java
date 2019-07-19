package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public class NearestLivingEntitySensor extends Sensor<LivingEntity> {
    private static final TargetingConditions TARGETING = (new TargetingConditions()).range(16.0).allowSameTeam().allowNonAttackable().allowUnseeable();

    protected void doTick(ServerLevel serverLevel, LivingEntity livingEntity) {
        List<LivingEntity> list = serverLevel.getEntitiesOfClass(LivingEntity.class, livingEntity.getBoundingBox().inflate(16.0, 16.0, 16.0), (livingEntity2) -> {
            return livingEntity2 != livingEntity && livingEntity2.isAlive();
        });
        livingEntity.getClass();
        list.sort(Comparator.comparingDouble(livingEntity::distanceToSqr));
        Brain<?> brain = livingEntity.getBrain();
        brain.setMemory(MemoryModuleType.LIVING_ENTITIES, (Object)list);
        MemoryModuleType var10001 = MemoryModuleType.VISIBLE_LIVING_ENTITIES;
        Stream var10002 = list.stream().filter((livingEntity2) -> {
            return TARGETING.test(livingEntity, livingEntity2);
        });
        livingEntity.getClass();
        brain.setMemory(var10001, var10002.filter(livingEntity::canSee).collect(Collectors.toList()));
    }

    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.LIVING_ENTITIES, MemoryModuleType.VISIBLE_LIVING_ENTITIES);
    }
}

