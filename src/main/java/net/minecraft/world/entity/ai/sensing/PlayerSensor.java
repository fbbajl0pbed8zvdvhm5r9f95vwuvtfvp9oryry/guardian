package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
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
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.NEAREST_PLAYERS, MemoryModuleType.NEAREST_VISIBLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER);
    }

    protected void doTick(ServerLevel serverLevel, LivingEntity livingEntity) {
        Stream var10000 = serverLevel.players().stream().filter(EntitySelector.NO_SPECTATORS).filter((serverPlayer) -> {
            return livingEntity.closerThan(serverPlayer, 16.0);
        });
        Objects.requireNonNull(livingEntity);
        List<Player> list = (List)var10000.sorted(Comparator.comparingDouble(livingEntity::distanceToSqr)).collect(Collectors.toList());
        Brain<?> brain = livingEntity.getBrain();
        brain.setMemory(MemoryModuleType.NEAREST_PLAYERS, (Object)list);
        List<Player> list2 = (List)list.stream().filter((player) -> {
            return isEntityTargetable(livingEntity, player);
        }).collect(Collectors.toList());
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER, (Object)(list2.isEmpty() ? null : (Player)list2.get(0)));
        Optional<Player> optional = list2.stream().filter((player) -> {
            return isEntityAttackable(livingEntity, player);
        }).findFirst();
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, optional);
    }
}

