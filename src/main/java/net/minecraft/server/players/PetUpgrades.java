package net.minecraft.server.players;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public class PetUpgrades {
    private static final Map<EntityType<?>, List<Consumer<TamableAnimal>>> PETS = new HashMap<>();

    public static void addPet(EntityType<?> entityType) {
        PETS.put(entityType, List.of());
    }

    public static void addUpgrade(EntityType<?> entityType, Consumer<TamableAnimal> consumer) {
        List<Consumer<TamableAnimal>> list = new ArrayList<>(PETS.get(entityType));
        list.add(consumer);
        PETS.put(entityType, list);
    }

    public static void getPet(EntityType<?> entityType, ServerPlayer serverPlayer) {
        ServerLevel serverLevel = serverPlayer.serverLevel();
        BlockPos blockPos = serverPlayer.blockPosition();
        BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable().move(Direction.WEST);

        while (!serverLevel.getBlockState(mutableBlockPos).getCollisionShape(serverLevel, mutableBlockPos).isEmpty()) {
            mutableBlockPos.move(Direction.UP);
        }

        TamableAnimal tamableAnimal = (TamableAnimal)entityType.spawn(serverPlayer.serverLevel(), mutableBlockPos.immutable(), EntitySpawnReason.EVENT);
        if (tamableAnimal != null) {
            tamableAnimal.setTame(true, false);
            tamableAnimal.setInvulnerable(true);
            tamableAnimal.setOwner(serverPlayer);
            List<Consumer<TamableAnimal>> list = PETS.get(entityType);
            list.forEach(consumer -> consumer.accept(tamableAnimal));
        }
    }

    public static void upgradePet(EntityType<?> entityType, Class<? extends TamableAnimal> class_, ServerPlayer serverPlayer) {
        List<Consumer<TamableAnimal>> list = PETS.get(entityType);
        ServerLevel serverLevel = serverPlayer.serverLevel();
        BlockPos blockPos = serverPlayer.blockPosition();
        BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();

        while (!serverLevel.getBlockState(mutableBlockPos).getCollisionShape(serverLevel, mutableBlockPos).isEmpty()) {
            mutableBlockPos.move(Direction.UP);
        }

        list.forEach(
            consumer -> {
                TamableAnimal tamableAnimal = serverPlayer.serverLevel()
                    .getNearestEntity(
                        class_,
                        TargetingConditions.forNonCombat(),
                        serverPlayer,
                        serverPlayer.position().x,
                        serverPlayer.position().y,
                        serverPlayer.position().z,
                        serverPlayer.getBoundingBox().inflate(10.0, 10.0, 10.0)
                    );
                if (tamableAnimal != null) {
                    consumer.accept(tamableAnimal);
                }
            }
        );
    }
}

