package net.minecraft.entity.ai.goal;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.TameableEntity;

public class SitGoal extends Goal {
    private TameableEntity tameable;
    private boolean enabledWithOwner = false;

    public SitGoal(TameableEntity var1) {
        this.tameable = var1;
        this.setCategoryBits(5);
    }

    @Override
    public boolean canStart() {
        if (!this.tameable.isTamed()) {
            return false;
        } else if (this.tameable.isTouchingWater()) {
            return false;
        } else if (!this.tameable.onGround) {
            return false;
        } else {
            MobEntity var1 = this.tameable.method_2720();
            if (var1 == null) {
                return true;
            } else {
                return this.tameable.squaredDistanceTo(var1) < 144.0 && var1.method_2619() != null ? false : this.enabledWithOwner;
            }
        }
    }

    @Override
    public void start() {
        this.tameable.getNavigation().stop();
        this.tameable.setSitting(true);
    }

    @Override
    public void stop() {
        this.tameable.setSitting(false);
    }

    public void setEnabledWithOwner(boolean var1) {
        this.enabledWithOwner = var1;
    }
}

