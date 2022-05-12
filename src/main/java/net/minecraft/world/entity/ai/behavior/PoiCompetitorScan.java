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

    public PoiCompetitorScan(VillagerProfession villagerProfession) {
        super(ImmutableMap.of(MemoryModuleType.JOB_SITE, MemoryStatus.VALUE_PRESENT, MemoryModuleType.NEAREST_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT));
        this.profession = villagerProfession;
    }

    protected void start(ServerLevel serverLevel, Villager villager, long l) {
        GlobalPos globalPos = (GlobalPos)villager.getBrain().getMemory(MemoryModuleType.JOB_SITE).get();
        serverLevel.getPoiManager().getType(globalPos.pos()).ifPresent((holder) -> {
            BehaviorUtils.getNearbyVillagersWithCondition(villager, (villagerx) -> {
                return this.competesForSameJobsite(globalPos, holder, villagerx);
            }).reduce(villager, PoiCompetitorScan::selectWinner);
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

    private boolean competesForSameJobsite(GlobalPos globalPos, Holder<PoiType> holder, Villager villager) {
        return this.hasJobSite(villager) && globalPos.equals(villager.getBrain().getMemory(MemoryModuleType.JOB_SITE).get()) && this.hasMatchingProfession(holder, villager.getVillagerData().getProfession());
    }

    private boolean hasMatchingProfession(Holder<PoiType> holder, VillagerProfession villagerProfession) {
        return villagerProfession.heldJobSite().test(holder);
    }

    private boolean hasJobSite(Villager villager) {
        return villager.getBrain().getMemory(MemoryModuleType.JOB_SITE).isPresent();
    }
}

