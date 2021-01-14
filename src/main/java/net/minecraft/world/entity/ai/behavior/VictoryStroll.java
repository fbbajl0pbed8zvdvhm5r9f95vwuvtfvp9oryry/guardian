package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.raid.Raid;

public class VictoryStroll extends VillageBoundRandomStroll {
    public VictoryStroll(float f) {
        super(f);
    }

    protected boolean checkExtraStartConditions(ServerLevel level, PathfinderMob owner) {
        Raid raid = level.getRaidAt(owner.blockPosition());
        return raid != null && raid.isVictory() && super.checkExtraStartConditions(level, owner);
    }
}

