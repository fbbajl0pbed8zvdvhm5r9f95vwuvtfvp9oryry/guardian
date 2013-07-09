package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;

public class OwnerHurtGoal extends TrackTargetGoal {
    TameableEntity pet;
    LivingEntity target;
    private int ownerLastAttackedTime;

    public OwnerHurtGoal(TameableEntity var1) {
        super(var1, false);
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
        int var2 = var1.getLastAttackTime();
        return var2 != this.ownerLastAttackedTime && this.canTarget(this.target, false) && this.pet.shouldAttack(this.target, var1);
    }

    @Override
    public void start() {
        this.mob.setAttackTarget(this.target);
        LivingEntity var1 = this.pet.getOwner();
        if (var1 != null) {
            this.ownerLastAttackedTime = var1.getLastAttackTime();
        }

        super.start();
    }
}

