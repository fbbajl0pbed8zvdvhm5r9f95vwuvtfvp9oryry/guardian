package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class AdultSensor extends Sensor<AgeableMob> {
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.NEAREST_VISIBLE_ADULT, MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
    }

    protected void doTick(ServerLevel level, AgeableMob attacker) {
        attacker.getBrain()
            .getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
            .ifPresent(nearbyEntities -> this.setNearestVisibleAdult(attacker, (List<LivingEntity>)nearbyEntities));
    }

    private void setNearestVisibleAdult(AgeableMob mob, List<LivingEntity> nearbyEntities) {
        Optional<AgeableMob> optional = nearbyEntities.stream()
            .filter(entity -> entity.getType() == mob.getType())
            .map(entity -> (AgeableMob)entity)
            .filter(ageableMob -> !ageableMob.isBaby())
            .findFirst();
        mob.getBrain().setMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT, optional);
    }
}

