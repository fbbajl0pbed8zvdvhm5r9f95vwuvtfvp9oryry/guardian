package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;

public class AssignProfessionFromJobSite extends Behavior<Villager> {
    public AssignProfessionFromJobSite() {
        super(ImmutableMap.of(MemoryModuleType.POTENTIAL_JOB_SITE, MemoryStatus.VALUE_PRESENT));
    }

    protected boolean checkExtraStartConditions(ServerLevel level, Villager owner) {
        BlockPos blockPos = owner.getBrain().getMemory(MemoryModuleType.POTENTIAL_JOB_SITE).get().pos();
        return blockPos.closerToCenterThan(owner.position(), 2.0) || owner.assignProfessionWhenSpawned();
    }

    protected void start(ServerLevel level, Villager entity, long gameTime) {
        GlobalPos globalPos = entity.getBrain().getMemory(MemoryModuleType.POTENTIAL_JOB_SITE).get();
        entity.getBrain().eraseMemory(MemoryModuleType.POTENTIAL_JOB_SITE);
        entity.getBrain().setMemory(MemoryModuleType.JOB_SITE, globalPos);
        level.broadcastEntityEvent(entity, (byte)14);
        if (entity.getVillagerData().getProfession() == VillagerProfession.NONE) {
            MinecraftServer minecraftServer = level.getServer();
            Optional.ofNullable(minecraftServer.getLevel(globalPos.dimension()))
                .flatMap(levelx -> levelx.getPoiManager().getType(globalPos.pos()))
                .flatMap(
                    holder -> Registry.VILLAGER_PROFESSION
                        .stream()
                        .filter(villagerProfession -> villagerProfession.heldJobSite().test((Holder<PoiType>)holder))
                        .findFirst()
                )
                .ifPresent(prof -> {
                    entity.setVillagerData(entity.getVillagerData().setProfession(prof));
                    entity.refreshBrain(level);
                });
        }
    }
}

