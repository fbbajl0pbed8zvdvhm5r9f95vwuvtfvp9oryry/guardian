package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public abstract class NearestVisibleLivingEntitySensor extends Sensor<LivingEntity> {
    protected abstract boolean isMatchingEntity(LivingEntity var1, LivingEntity var2);

    protected abstract MemoryModuleType<LivingEntity> getMemory();

    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(this.getMemory());
    }

    protected void doTick(ServerLevel serverLevel, LivingEntity livingEntity) {
        livingEntity.getBrain().setMemory(this.getMemory(), this.getNearestEntity(livingEntity));
    }

    private Optional<LivingEntity> getNearestEntity(LivingEntity livingEntity) {
        return this.getVisibleEntities(livingEntity).flatMap((list) -> {
            Stream var10000 = list.stream().filter((livingEntity2) -> {
                return this.isMatchingEntity(livingEntity, livingEntity2);
            });
            Objects.requireNonNull(livingEntity);
            return var10000.min(Comparator.comparingDouble(livingEntity::distanceToSqr));
        });
    }

    protected Optional<List<LivingEntity>> getVisibleEntities(LivingEntity livingEntity) {
        return livingEntity.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
    }
}

