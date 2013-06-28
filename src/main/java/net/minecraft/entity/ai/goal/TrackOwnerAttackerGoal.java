package net.minecraft.entity.ai.goal;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.TameableEntity;

public class TrackOwnerAttackerGoal extends TrackTargetGoal {
    TameableEntity tameable;
    LivingEntity attacker;

    public TrackOwnerAttackerGoal(TameableEntity var1) {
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

        this.attacker = var1.getAttacker();
        return this.canTrack(this.attacker, false);
    }

    @Override
    public void start() {
        this.mob.setTarget(this.attacker);
        super.start();
    }
}

