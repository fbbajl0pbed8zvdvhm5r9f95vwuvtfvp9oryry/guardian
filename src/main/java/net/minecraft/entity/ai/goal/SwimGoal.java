package net.minecraft.entity.ai.goal;

import net.minecraft.entity.mob.MobEntity;

public class SwimGoal extends Goal {
    private MobEntity mob;

    public SwimGoal(MobEntity var1) {
        this.mob = var1;
        this.setCategoryBits(4);
        var1.getNavigation().method_2788(true);
    }

    @Override
    public boolean canStart() {
        return this.mob.isTouchingWater() || this.mob.method_2469();
    }

    @Override
    public void tick() {
        if (this.mob.method_2618().nextFloat() < 0.8F) {
            this.mob.getJumpControl().setActive();
        }
    }
}

