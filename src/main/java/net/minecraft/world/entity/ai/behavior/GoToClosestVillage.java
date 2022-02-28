package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.Vec3;

public class GoToClosestVillage extends Behavior<Villager> {
    private final float speedModifier;
    private final int closeEnoughDistance;

    public GoToClosestVillage(float speedModifier, int closeEnoughDistance) {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT));
        this.speedModifier = speedModifier;
        this.closeEnoughDistance = closeEnoughDistance;
    }

    protected boolean checkExtraStartConditions(ServerLevel level, Villager owner) {
        return !level.isVillage(owner.blockPosition());
    }

    protected void start(ServerLevel level, Villager entity, long gameTime) {
        PoiManager poiManager = level.getPoiManager();
        int i = poiManager.sectionsToVillage(SectionPos.of(entity.blockPosition()));
        Vec3 vec3 = null;

        for (int j = 0; j < 5; j++) {
            Vec3 vec32 = LandRandomPos.getPos(entity, 15, 7, blockPos -> -poiManager.sectionsToVillage(SectionPos.of(blockPos)));
            if (vec32 != null) {
                int k = poiManager.sectionsToVillage(SectionPos.of(new BlockPos(vec32)));
                if (k < i) {
                    vec3 = vec32;
                    break;
                }

                if (k == i) {
                    vec3 = vec32;
                }
            }
        }

        if (vec3 != null) {
            entity.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(vec3, this.speedModifier, this.closeEnoughDistance));
        }
    }
}

