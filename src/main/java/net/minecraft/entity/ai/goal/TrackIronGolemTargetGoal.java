package net.minecraft.entity.ai.goal;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.village.Village;

public class TrackIronGolemTargetGoal extends TrackTargetGoal {
    IronGolemEntity field_3622;
    LivingEntity field_6866;

    public TrackIronGolemTargetGoal(IronGolemEntity var1) {
        super(var1, false, true);
        this.field_3622 = var1;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        Village var1 = this.field_3622.method_2870();
        if (var1 == null) {
            return false;
        }

        this.field_6866 = var1.getClosestAttacker(this.field_3622);
        if (this.field_6866 instanceof CreeperEntity) {
            return false;
        }

        if (!this.canTrack(this.field_6866, false)) {
            if (this.mob.getRandom().nextInt(20) == 0) {
                this.field_6866 = var1.method_6229(this.field_3622);
                return this.canTrack(this.field_6866, false);
            } else {
                return false;
            }
        } else {
            return true;
        }
    }

    @Override
    public void start() {
        this.field_3622.setTarget(this.field_6866);
        super.start();
    }
}

