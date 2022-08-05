package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;

public class PoiCompetitorScan extends Behavior<Villager> {
    final VillagerProfession profession;

    public PoiCompetitorScan(VillagerProfession profession) {
        super(ImmutableMap.of(MemoryModuleType.JOB_SITE, MemoryStatus.VALUE_PRESENT, MemoryModuleType.NEAREST_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT));
        this.profession = profession;
    }

    protected void start(ServerLevel level, Villager entity, long gameTime) {
        GlobalPos globalPos = entity.getBrain().getMemory(MemoryModuleType.JOB_SITE).get();
        level.getPoiManager()
            .getType(globalPos.pos())
            .ifPresent(
                holder -> BehaviorUtils.getNearbyVillagersWithCondition(entity, villager -> this.competesForSameJobsite(globalPos, holder, villager))
                    .reduce(entity, PoiCompetitorScan::selectWinner)
            );
    }

    private static Villager selectWinner(Villager villagerA, Villager villagerB) {
        Villager villager;
        Villager villager2;
        if (villagerA.getVillagerXp() > villagerB.getVillagerXp()) {
            villager = villagerA;
            villager2 = villagerB;
        } else {
            villager = villagerB;
            villager2 = villagerA;
        }

        villager2.getBrain().eraseMemory(MemoryModuleType.JOB_SITE);
        return villager;
    }

    private boolean competesForSameJobsite(GlobalPos jobSitePos, Holder<PoiType> poiType, Villager villager) {
        return this.hasJobSite(villager)
            && jobSitePos.equals(villager.getBrain().getMemory(MemoryModuleType.JOB_SITE).get())
            && this.hasMatchingProfession(poiType, villager.getVillagerData().getProfession());
    }

    private boolean hasMatchingProfession(Holder<PoiType> poiType, VillagerProfession profession) {
        return profession.heldJobSite().test(poiType);
    }

    private boolean hasJobSite(Villager villager) {
        return villager.getBrain().getMemory(MemoryModuleType.JOB_SITE).isPresent();
    }
}

