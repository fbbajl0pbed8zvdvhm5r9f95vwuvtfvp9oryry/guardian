package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;

public class NearestItemSensor extends Sensor<Mob> {
    private static final long XZ_RANGE = 8L;
    private static final long Y_RANGE = 4L;
    public static final int MAX_DISTANCE_TO_WANTED_ITEM = 9;

    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM);
    }

    protected void doTick(ServerLevel serverLevel, Mob mob) {
        Brain<?> brain = mob.getBrain();
        List<ItemEntity> list = serverLevel.getEntitiesOfClass(ItemEntity.class, mob.getBoundingBox().inflate(8.0, 4.0, 8.0), (itemEntity) -> {
            return true;
        });
        Objects.requireNonNull(mob);
        list.sort(Comparator.comparingDouble(mob::distanceToSqr));
        Stream var10000 = list.stream().filter((itemEntity) -> {
            return mob.wantsToPickUp(itemEntity.getItem());
        }).filter((itemEntity) -> {
            return itemEntity.closerThan(mob, 9.0);
        });
        Objects.requireNonNull(mob);
        Optional<ItemEntity> optional = var10000.filter(mob::hasLineOfSight).findFirst();
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM, optional);
    }
}

