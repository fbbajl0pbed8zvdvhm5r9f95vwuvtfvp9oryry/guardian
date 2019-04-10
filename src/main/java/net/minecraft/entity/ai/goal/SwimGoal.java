package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.living.mob.MobEntity;

public class SwimGoal extends Goal {
    private final MobEntity entity;

    public SwimGoal(MobEntity mobEntity) {
        this.entity = mobEntity;
        this.setControls(EnumSet.of(Goal.C_6614172.f_8551593));
        mobEntity.getNavigation().setCanFloat(true);
    }

    @Override
    public boolean canStart() {
        return this.entity.isSubmergedInWater() || this.entity.isInLava();
    }

    @Override
    public void tick() {
        if (this.entity.getRandom().nextFloat() < 0.8F) {
            this.entity.getJumpControl().setActive();
        }
    }
}

