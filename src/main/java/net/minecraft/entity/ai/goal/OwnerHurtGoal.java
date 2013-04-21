package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;

public class OwnerHurtGoal extends TrackTargetGoal {
    TameableEntity pet;
    LivingEntity target;

    public OwnerHurtGoal(TameableEntity var1) {
        super(var1, 32.0F, false);
        this.pet = var1;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        if (!this.pet.isTamed()) {
            return false;
        }

        LivingEntity var1 = this.pet.getOwner();
        if (var1 == null) {
            return false;
        }

        this.target = var1.getLastAttackedMob();
        return this.canTarget(this.target, false);
    }

    @Override
    public void start() {
        this.mob.setAttackTarget(this.target);
        super.start();
    }
}

