package net.minecraft.entity.ai.goal;

import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.MobEntity;

public class CreeperIgniteGoal extends Goal {
    CreeperEntity creeper;
    MobEntity field_3603;

    public CreeperIgniteGoal(CreeperEntity var1) {
        this.creeper = var1;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        MobEntity var1 = this.creeper.method_2623();
        return this.creeper.getFuseSpeed() > 0 || var1 != null && this.creeper.squaredDistanceTo(var1) < 9.0;
    }

    @Override
    public void start() {
        this.creeper.getNavigation().stop();
        this.field_3603 = this.creeper.method_2623();
    }

    @Override
    public void stop() {
        this.field_3603 = null;
    }

    @Override
    public void tick() {
        if (this.field_3603 == null) {
            this.creeper.setFuseSpeed(-1);
        } else if (this.creeper.squaredDistanceTo(this.field_3603) > 49.0) {
            this.creeper.setFuseSpeed(-1);
        } else if (!this.creeper.getVisibilityCache().canSee(this.field_3603)) {
            this.creeper.setFuseSpeed(-1);
        } else {
            this.creeper.setFuseSpeed(1);
        }
    }
}

