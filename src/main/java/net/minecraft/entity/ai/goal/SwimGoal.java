package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ai.pathing.AirPathNavigation;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.living.mob.MobEntity;

public class SwimGoal extends Goal {
    private final MobEntity entity;

    public SwimGoal(MobEntity mobEntity) {
        this.entity = mobEntity;
        this.setControls(4);
        if (mobEntity.getNavigation() instanceof GroundPathNavigation) {
            ((GroundPathNavigation)mobEntity.getNavigation()).setCanFloat(true);
        } else if (mobEntity.getNavigation() instanceof AirPathNavigation) {
            ((AirPathNavigation)mobEntity.getNavigation()).setCanSwim(true);
        }
    }

    @Override
    public boolean canStart() {
        return this.entity.isInWater() && this.entity.m_02485546() > 0.4 || this.entity.isInLava();
    }

    @Override
    public void tick() {
        if (this.entity.getRandom().nextFloat() < 0.8F) {
            this.entity.getJumpControl().setActive();
        }
    }
}

