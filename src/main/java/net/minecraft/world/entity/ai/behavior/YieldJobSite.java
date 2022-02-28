package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.pathfinder.Path;

public class YieldJobSite extends Behavior<Villager> {
    private final float speedModifier;

    public YieldJobSite(float speedModifier) {
        super(
            ImmutableMap.of(
                MemoryModuleType.POTENTIAL_JOB_SITE,
                MemoryStatus.VALUE_PRESENT,
                MemoryModuleType.JOB_SITE,
                MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.NEAREST_LIVING_ENTITIES,
                MemoryStatus.VALUE_PRESENT
            )
        );
        this.speedModifier = speedModifier;
    }

    protected boolean checkExtraStartConditions(ServerLevel level, Villager owner) {
        return owner.isBaby() ? false : owner.getVillagerData().getProfession() == VillagerProfession.NONE;
    }

    protected void start(ServerLevel level, Villager entity, long gameTime) {
        BlockPos blockPos = entity.getBrain().getMemory(MemoryModuleType.POTENTIAL_JOB_SITE).get().pos();
        Optional<PoiType> optional = level.getPoiManager().getType(blockPos);
        if (optional.isPresent()) {
            BehaviorUtils.getNearbyVillagersWithCondition(entity, villager -> this.nearbyWantsJobsite(optional.get(), villager, blockPos))
                .findFirst()
                .ifPresent(
                    villager -> this.yieldJobSite(level, entity, villager, blockPos, villager.getBrain().getMemory(MemoryModuleType.JOB_SITE).isPresent())
                );
        }
    }

    private boolean nearbyWantsJobsite(PoiType poiType, Villager villager, BlockPos potentialJobSitePos) {
        boolean bl = villager.getBrain().getMemory(MemoryModuleType.POTENTIAL_JOB_SITE).isPresent();
        if (bl) {
            return false;
        } else {
            Optional<GlobalPos> optional = villager.getBrain().getMemory(MemoryModuleType.JOB_SITE);
            VillagerProfession villagerProfession = villager.getVillagerData().getProfession();
            if (villager.getVillagerData().getProfession() == VillagerProfession.NONE || !villagerProfession.getJobPoiType().getPredicate().test(poiType)) {
                return false;
            } else {
                return !optional.isPresent() ? this.canReachPos(villager, potentialJobSitePos, poiType) : optional.get().pos().equals(potentialJobSitePos);
            }
        }
    }

    private void yieldJobSite(ServerLevel level, Villager jobSiteLoser, Villager jobSiteWinner, BlockPos potentialJobSitePos, boolean hasJobSite) {
        this.eraseMemories(jobSiteLoser);
        if (!hasJobSite) {
            BehaviorUtils.setWalkAndLookTargetMemories(jobSiteWinner, potentialJobSitePos, this.speedModifier, 1);
            jobSiteWinner.getBrain().setMemory(MemoryModuleType.POTENTIAL_JOB_SITE, GlobalPos.of(level.dimension(), potentialJobSitePos));
            DebugPackets.sendPoiTicketCountPacket(level, potentialJobSitePos);
        }
    }

    private boolean canReachPos(Villager villager, BlockPos pos, PoiType poiType) {
        Path path = villager.getNavigation().createPath(pos, poiType.getValidRange());
        return path != null && path.canReach();
    }

    private void eraseMemories(Villager villager) {
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        villager.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
        villager.getBrain().eraseMemory(MemoryModuleType.POTENTIAL_JOB_SITE);
    }
}

