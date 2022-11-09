package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.GameRules;

public class StopBeingAngryIfTargetDead {
    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create((instance) -> {
            return instance.group(instance.present(MemoryModuleType.ANGRY_AT)).apply(instance, (Function)((memoryAccessor) -> {
                return (serverLevel, livingEntity, l) -> {
                    Optional.ofNullable(serverLevel.getEntity((UUID)instance.get(memoryAccessor))).map((entity) -> {
                        LivingEntity var10000;
                        if (entity instanceof LivingEntity livingEntity) {
                            var10000 = livingEntity;
                        } else {
                            var10000 = null;
                        }

                        return var10000;
                    }).filter(LivingEntity::isDeadOrDying).filter((livingEntityx) -> {
                        return livingEntityx.getType() != EntityType.PLAYER || serverLevel.getGameRules().getBoolean(GameRules.RULE_FORGIVE_DEAD_PLAYERS);
                    }).ifPresent((livingEntityx) -> {
                        memoryAccessor.erase();
                    });
                    return true;
                };
            }));
        });
    }
}

