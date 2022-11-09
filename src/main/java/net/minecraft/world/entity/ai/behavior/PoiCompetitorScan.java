package net.minecraft.world.entity.ai.behavior;

import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;

public class PoiCompetitorScan {
    public static BehaviorControl<Villager> create() {
        return BehaviorBuilder.create((instance) -> {
            return instance.group(instance.present(MemoryModuleType.JOB_SITE), instance.present(MemoryModuleType.NEAREST_LIVING_ENTITIES)).apply(instance, (BiFunction)((memoryAccessor, memoryAccessor2) -> {
                return (serverLevel, villager, l) -> {
                    GlobalPos globalPos = (GlobalPos)instance.get(memoryAccessor);
                    serverLevel.getPoiManager().getType(globalPos.pos()).ifPresent((holder) -> {
                        ((List)instance.get(memoryAccessor2)).stream().filter((livingEntity) -> {
                            return livingEntity instanceof Villager && livingEntity != villager;
                        }).map((livingEntity) -> {
                            return (Villager)livingEntity;
                        }).filter(LivingEntity::isAlive).filter((villagerx) -> {
                            return competesForSameJobsite(globalPos, holder, villagerx);
                        }).reduce(villager, PoiCompetitorScan::selectWinner);
                    });
                    return true;
                };
            }));
        });
    }

    private static Villager selectWinner(Villager villager, Villager villager2) {
        Villager villager5;
        Villager villager6;
        if (villager.getVillagerXp() > villager2.getVillagerXp()) {
            villager5 = villager;
            villager6 = villager2;
        } else {
            villager5 = villager2;
            villager6 = villager;
        }

        villager6.getBrain().eraseMemory(MemoryModuleType.JOB_SITE);
        return villager5;
    }

    private static boolean competesForSameJobsite(GlobalPos globalPos, Holder<PoiType> holder, Villager villager) {
        Optional<GlobalPos> optional = villager.getBrain().getMemory(MemoryModuleType.JOB_SITE);
        return optional.isPresent() && globalPos.equals(optional.get()) && hasMatchingProfession(holder, villager.getVillagerData().getProfession());
    }

    private static boolean hasMatchingProfession(Holder<PoiType> holder, VillagerProfession villagerProfession) {
        return villagerProfession.heldJobSite().test(holder);
    }
}

