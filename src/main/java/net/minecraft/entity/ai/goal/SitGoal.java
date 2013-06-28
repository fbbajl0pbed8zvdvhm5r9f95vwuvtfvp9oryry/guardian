package net.minecraft.entity.ai.goal;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.TameableEntity;

public class SitGoal extends Goal {
    private TameableEntity tameable;
    private boolean enabledWithOwner;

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
            LivingEntity var1 = this.tameable.getOwner();
            if (var1 == null) {
                return true;
            } else {
                return this.tameable.squaredDistanceTo(var1) < 144.0 && var1.getAttacker() != null ? false : this.enabledWithOwner;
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

