package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.raid.Raid;

public class VictoryStroll extends VillageBoundRandomStroll {
    public VictoryStroll(float speedModifier) {
        super(speedModifier);
    }

    protected boolean checkExtraStartConditions(ServerLevel level, PathfinderMob owner) {
        Raid raid = level.getRaidAt(owner.blockPosition());
        return raid != null && raid.isVictory() && super.checkExtraStartConditions(level, owner);
    }
}

