package net.minecraft.entity.ai.goal;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.TameableEntity;

public class TrackOwnerAttackerGoal extends TrackTargetGoal {
    TameableEntity tameable;
    MobEntity field_3634;

    public TrackOwnerAttackerGoal(TameableEntity var1) {
        super(var1, 32.0F, false);
        this.tameable = var1;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        if (!this.tameable.isTamed()) {
            return false;
        }

        MobEntity var1 = this.tameable.method_2720();
        if (var1 == null) {
            return false;
        }

        this.field_3634 = var1.method_2619();
        return this.method_2770(this.field_3634, false);
    }

    @Override
    public void start() {
        this.field_3640.method_2629(this.field_3634);
        super.start();
    }
}

