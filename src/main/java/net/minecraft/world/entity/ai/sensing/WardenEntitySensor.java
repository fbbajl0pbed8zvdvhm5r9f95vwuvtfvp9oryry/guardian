package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Iterables;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.warden.Warden;

public class WardenEntitySensor extends NearestLivingEntitySensor<Warden> {
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.copyOf(Iterables.concat(super.requires(), List.of(MemoryModuleType.NEAREST_ATTACKABLE)));
    }

    protected void doTick(ServerLevel serverLevel, Warden warden) {
        super.doTick(serverLevel, warden);
        getClosest(warden, (livingEntity) -> {
            return livingEntity.getType() == EntityType.PLAYER;
        }).or(() -> {
            return getClosest(warden, (livingEntity) -> {
                return livingEntity.getType() != EntityType.PLAYER;
            });
        }).ifPresentOrElse((livingEntity) -> {
            warden.getBrain().setMemory(MemoryModuleType.NEAREST_ATTACKABLE, (Object)livingEntity);
        }, () -> {
            warden.getBrain().eraseMemory(MemoryModuleType.NEAREST_ATTACKABLE);
        });
    }

    private static Optional<LivingEntity> getClosest(Warden warden, Predicate<LivingEntity> predicate) {
        Stream var10000 = warden.getBrain().getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES).stream().flatMap(Collection::stream);
        Objects.requireNonNull(warden);
        return var10000.filter(warden::canTargetEntity).filter(predicate).findFirst();
    }

    protected int radiusXZ() {
        return 24;
    }

    protected int radiusY() {
        return 24;
    }
}

