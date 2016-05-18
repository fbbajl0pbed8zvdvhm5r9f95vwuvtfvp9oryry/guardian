package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.living.mob.MobEntity;

public class SwimGoal extends Goal {
    private final MobEntity entity;

    public SwimGoal(MobEntity mobEntity) {
        this.entity = mobEntity;
        this.setControls(4);
        ((GroundPathNavigation)mobEntity.getNavigation()).setCanFloat(true);
    }

    @Override
    public boolean canStart() {
        return this.entity.isInWater() || this.entity.isInLava();
    }

    @Override
    public void tick() {
        if (this.entity.getRandom().nextFloat() < 0.8F) {
            this.entity.getJumpControl().setActive();
        }
    }
}

