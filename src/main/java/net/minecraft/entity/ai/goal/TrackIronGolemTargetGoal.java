package net.minecraft.entity.ai.goal;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.village.Village;

public class TrackIronGolemTargetGoal extends TrackTargetGoal {
    IronGolemEntity field_3622;
    MobEntity field_3623;

    public TrackIronGolemTargetGoal(IronGolemEntity var1) {
        super(var1, 16.0F, false, true);
        this.field_3622 = var1;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        Village var1 = this.field_3622.method_2870();
        if (var1 == null) {
            return false;
        }

        this.field_3623 = var1.method_2821(this.field_3622);
        if (!this.method_2770(this.field_3623, false)) {
            if (this.field_3640.method_2618().nextInt(20) == 0) {
                this.field_3623 = var1.method_4509(this.field_3622);
                return this.method_2770(this.field_3623, false);
            } else {
                return false;
            }
        } else {
            return true;
        }
    }

    @Override
    public void start() {
        this.field_3622.method_2629(this.field_3623);
        super.start();
    }
}

