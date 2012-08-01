package net.minecraft.entity.ai.goal;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.monster.CreeperEntity;

public class CreeperIgniteGoal extends Goal {
    CreeperEntity creeper;
    MobEntity target;

    public CreeperIgniteGoal(CreeperEntity var1) {
        this.creeper = var1;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        MobEntity var1 = this.creeper.getAttackTarget();
        return this.creeper.getFuseDirection() > 0 || var1 != null && this.creeper.squaredDistanceTo(var1) < 9.0;
    }

    @Override
    public void start() {
        this.creeper.getPathNavigation().stop();
        this.target = this.creeper.getAttackTarget();
    }

    @Override
    public void stop() {
        this.target = null;
    }

    @Override
    public void tick() {
        if (this.target == null) {
            this.creeper.setFuseDirection(-1);
        } else if (this.creeper.squaredDistanceTo(this.target) > 49.0) {
            this.creeper.setFuseDirection(-1);
        } else if (!this.creeper.getVisibilityCache().canSee(this.target)) {
            this.creeper.setFuseDirection(-1);
        } else {
            this.creeper.setFuseDirection(1);
        }
    }
}

