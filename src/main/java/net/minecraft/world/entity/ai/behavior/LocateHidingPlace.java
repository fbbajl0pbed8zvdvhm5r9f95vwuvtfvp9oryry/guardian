package net.minecraft.world.entity.ai.behavior;

import com.mojang.datafixers.util.Function7;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;

public class LocateHidingPlace {
    public static OneShot<LivingEntity> create(int i, float f, int j) {
        return BehaviorBuilder.create((instance) -> {
            return instance.group(instance.absent(MemoryModuleType.WALK_TARGET), instance.registered(MemoryModuleType.HOME), instance.registered(MemoryModuleType.HIDING_PLACE), instance.registered(MemoryModuleType.PATH), instance.registered(MemoryModuleType.LOOK_TARGET), instance.registered(MemoryModuleType.BREED_TARGET), instance.registered(MemoryModuleType.INTERACTION_TARGET)).apply(instance, (Function7)((memoryAccessor, memoryAccessor2, memoryAccessor3, memoryAccessor4, memoryAccessor5, memoryAccessor6, memoryAccessor7) -> {
                return (serverLevel, livingEntity, l) -> {
                    serverLevel.getPoiManager().find((holder) -> {
                        return holder.is(PoiTypes.HOME);
                    }, (blockPos) -> {
                        return true;
                    }, livingEntity.blockPosition(), j + 1, PoiManager.Occupancy.ANY).filter((blockPos) -> {
                        return blockPos.closerToCenterThan(livingEntity.position(), (double)j);
                    }).or(() -> {
                        return serverLevel.getPoiManager().getRandom((holder) -> {
                            return holder.is(PoiTypes.HOME);
                        }, (blockPos) -> {
                            return true;
                        }, PoiManager.Occupancy.ANY, livingEntity.blockPosition(), i, livingEntity.getRandom());
                    }).or(() -> {
                        return instance.tryGet(memoryAccessor2).map(GlobalPos::pos);
                    }).ifPresent((blockPos) -> {
                        memoryAccessor4.erase();
                        memoryAccessor5.erase();
                        memoryAccessor6.erase();
                        memoryAccessor7.erase();
                        memoryAccessor3.set(GlobalPos.of(serverLevel.dimension(), blockPos));
                        if (!blockPos.closerToCenterThan(livingEntity.position(), (double)j)) {
                            memoryAccessor.set(new WalkTarget(blockPos, f, j));
                        }

                    });
                    return true;
                };
            }));
        });
    }
}

