package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;

public class AdultSensor extends Sensor<AgeableMob> {
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.NEAREST_VISIBLE_ADULT, MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
    }

    protected void doTick(ServerLevel serverLevel, AgeableMob ageableMob) {
        ageableMob.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).ifPresent((nearestVisibleLivingEntities) -> {
            this.setNearestVisibleAdult(ageableMob, nearestVisibleLivingEntities);
        });
    }

    private void setNearestVisibleAdult(AgeableMob ageableMob, NearestVisibleLivingEntities nearestVisibleLivingEntities) {
        Optional var10000 = nearestVisibleLivingEntities.findClosest((livingEntity) -> {
            return livingEntity.getType() == ageableMob.getType() && !livingEntity.isBaby();
        });
        Objects.requireNonNull(AgeableMob.class);
        Optional<AgeableMob> optional = var10000.map(AgeableMob.class::cast);
        ageableMob.getBrain().setMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT, optional);
    }
}

