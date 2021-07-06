package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;

public class Swim extends Behavior<Mob> {
    private final float chance;

    public Swim(float chance) {
        super(ImmutableMap.of());
        this.chance = chance;
    }

    protected boolean checkExtraStartConditions(ServerLevel level, Mob owner) {
        return owner.isInWater() && owner.getFluidHeight(FluidTags.WATER) > owner.getFluidJumpThreshold() || owner.isInLava();
    }

    protected boolean canStillUse(ServerLevel level, Mob entity, long gameTime) {
        return this.checkExtraStartConditions(level, entity);
    }

    protected void tick(ServerLevel level, Mob owner, long gameTime) {
        if (owner.getRandom().nextFloat() < this.chance) {
            owner.getJumpControl().jump();
        }
    }
}

