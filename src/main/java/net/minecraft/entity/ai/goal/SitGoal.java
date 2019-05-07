package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;

public class SitGoal extends Goal {
    private final TameableEntity pet;
    private boolean enabledWithOwner;

    public SitGoal(TameableEntity tameableEntity) {
        this.pet = tameableEntity;
        this.setControls(EnumSet.of(Goal.C_6614172.f_8551593, Goal.C_6614172.f_0740888));
    }

    @Override
    public boolean shouldContinue() {
        return this.enabledWithOwner;
    }

    @Override
    public boolean canStart() {
        if (!this.pet.isTamed()) {
            return false;
        } else if (this.pet.isInWaterOrInBubbleColumn()) {
            return false;
        } else if (!this.pet.onGround) {
            return false;
        } else {
            LivingEntity livingEntity = this.pet.getOwner();
            if (livingEntity == null) {
                return true;
            } else {
                return this.pet.squaredDistanceTo(livingEntity) < 144.0 && livingEntity.getAttacker() != null ? false : this.enabledWithOwner;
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

    public void setEnabledWithOwner(boolean bl) {
        this.enabledWithOwner = bl;
    }
}

