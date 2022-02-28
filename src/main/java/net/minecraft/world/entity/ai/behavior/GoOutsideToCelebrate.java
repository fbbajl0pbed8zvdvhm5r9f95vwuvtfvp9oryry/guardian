package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.raid.Raid;

public class GoOutsideToCelebrate extends MoveToSkySeeingSpot {
    public GoOutsideToCelebrate(float speedModifier) {
        super(speedModifier);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, LivingEntity owner) {
        Raid raid = level.getRaidAt(owner.blockPosition());
        return raid != null && raid.isVictory() && super.checkExtraStartConditions(level, owner);
    }
}

