package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.raid.Raid;

public class LocateHidingPlaceDuringRaid extends LocateHidingPlace {
    public LocateHidingPlaceDuringRaid(int radius, float speedModifier) {
        super(radius, speedModifier, 1);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, LivingEntity owner) {
        Raid raid = level.getRaidAt(owner.blockPosition());
        return super.checkExtraStartConditions(level, owner) && raid != null && raid.isActive() && !raid.isVictory() && !raid.isLoss();
    }
}

