package net.minecraft.entity.ai.goal;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.TameableEntity;

public class AttackWithOwnerGoal extends TrackTargetGoal {
    TameableEntity tameable;
    LivingEntity attacking;
    private int lastAttackTime;

    public AttackWithOwnerGoal(TameableEntity var1) {
        super(var1, false);
        this.tameable = var1;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        if (!this.tameable.isTamed()) {
            return false;
        }

        LivingEntity var1 = this.tameable.getOwner();
        if (var1 == null) {
            return false;
        }

        this.attacking = var1.getAttacking();
        int var2 = var1.getLastAttackTime();
        return var2 != this.lastAttackTime && this.canTrack(this.attacking, false) && this.tameable.canAttackWithOwner(this.attacking, var1);
    }

    @Override
    public void start() {
        this.mob.setTarget(this.attacking);
        LivingEntity var1 = this.tameable.getOwner();
        if (var1 != null) {
            this.lastAttackTime = var1.getLastAttackTime();
        }

        super.start();
    }
}

