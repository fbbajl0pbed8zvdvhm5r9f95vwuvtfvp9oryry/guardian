package net.minecraft.world.entity.ai.behavior;

import java.util.function.BiPredicate;
import java.util.function.Function;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class DismountOrSkipMounting {
    public static <E extends LivingEntity> BehaviorControl<E> create(int i, BiPredicate<E, Entity> biPredicate) {
        return BehaviorBuilder.create((instance) -> {
            return instance.group(instance.registered(MemoryModuleType.RIDE_TARGET)).apply(instance, (Function)((memoryAccessor) -> {
                return (serverLevel, livingEntity, l) -> {
                    Entity entity = livingEntity.getVehicle();
                    Entity entity2 = (Entity)instance.tryGet(memoryAccessor).orElse((Object)null);
                    if (entity == null && entity2 == null) {
                        return false;
                    } else {
                        Entity entity3 = entity == null ? entity2 : entity;
                        if (isVehicleValid(livingEntity, entity3, i) && !biPredicate.test(livingEntity, entity3)) {
                            return false;
                        } else {
                            livingEntity.stopRiding();
                            memoryAccessor.erase();
                            return true;
                        }
                    }
                };
            }));
        });
    }

    private static boolean isVehicleValid(LivingEntity livingEntity, Entity entity, int i) {
        return entity.isAlive() && entity.closerThan(livingEntity, (double)i) && entity.level() == livingEntity.level();
    }
}

