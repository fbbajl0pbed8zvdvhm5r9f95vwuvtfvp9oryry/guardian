package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;

public class AttackWithOwnerGoal extends TrackTargetGoal {
    TameableEntity pet;
    LivingEntity targetEntity;
    private int lasAttackTime;

    public AttackWithOwnerGoal(TameableEntity var1) {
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

        this.targetEntity = var1.getAttacker();
        int var2 = var1.getLastAttackedTime();
        return var2 != this.lasAttackTime && this.canTarget(this.targetEntity, false) && this.pet.shouldAttack(this.targetEntity, var1);
    }

    @Override
    public void start() {
        this.mob.setAttackTarget(this.targetEntity);
        LivingEntity var1 = this.pet.getOwner();
        if (var1 != null) {
            this.lasAttackTime = var1.getLastAttackedTime();
        }

        super.start();
    }
}

