package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;

public class SitGoal extends Goal {
    private TameableEntity pet;
    private boolean enabledWithOwner = false;

    public SitGoal(TameableEntity var1) {
        this.pet = var1;
        this.setControls(5);
    }

    @Override
    public boolean canStart() {
        if (!this.pet.isTamed()) {
            return false;
        } else if (this.pet.isInWater()) {
            return false;
        } else if (!this.pet.onGround) {
            return false;
        } else {
            LivingEntity var1 = this.pet.getOwner();
            if (var1 == null) {
                return true;
            } else {
                return this.pet.squaredDistanceTo(var1) < 144.0 && var1.getAttacker() != null ? false : this.enabledWithOwner;
            }
        }
    }

    @Override
    public void start() {
        this.pet.getNavigation().stop();
        this.pet.setSitting(true);
    }

    @Override
    public void stop() {
        this.pet.setSitting(false);
    }

    public void setEnabledWithOwner(boolean var1) {
        this.enabledWithOwner = var1;
    }
}

