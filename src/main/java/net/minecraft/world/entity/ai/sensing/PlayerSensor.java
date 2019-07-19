package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;

public class PlayerSensor extends Sensor<LivingEntity> {
    protected void doTick(ServerLevel serverLevel, LivingEntity livingEntity) {
        Stream var10000 = serverLevel.players().stream().filter(EntitySelector.NO_SPECTATORS).filter((serverPlayer) -> {
            return livingEntity.distanceToSqr(serverPlayer) < 256.0;
        });
        livingEntity.getClass();
        List<Player> list = (List)var10000.sorted(Comparator.comparingDouble(livingEntity::distanceToSqr)).collect(Collectors.toList());
        Brain<?> brain = livingEntity.getBrain();
        brain.setMemory(MemoryModuleType.NEAREST_PLAYERS, (Object)list);
        MemoryModuleType var10001 = MemoryModuleType.NEAREST_VISIBLE_PLAYER;
        Stream var10002 = list.stream();
        livingEntity.getClass();
        brain.setMemory(var10001, var10002.filter(livingEntity::canSee).findFirst());
    }

    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.NEAREST_PLAYERS, MemoryModuleType.NEAREST_VISIBLE_PLAYER);
    }
}

