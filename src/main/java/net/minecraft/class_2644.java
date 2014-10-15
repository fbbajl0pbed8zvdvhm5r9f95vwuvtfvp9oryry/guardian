package net.minecraft;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.GhastEntity;
import net.minecraft.util.math.MathHelper;

class class_2644 extends Goal {
    private GhastEntity field_12066;

    public class_2644(GhastEntity var1) {
        this.field_12066 = var1;
        this.setCategoryBits(2);
    }

    @Override
    public boolean canStart() {
        return true;
    }

    @Override
    public void tick() {
        if (this.field_12066.getTarget() == null) {
            this.field_12066.bodyYaw = this.field_12066.yaw = -((float)MathHelper.atan2(this.field_12066.velocityX, this.field_12066.velocityZ))
                * 180.0F
                / (float) Math.PI;
        } else {
            LivingEntity var1 = this.field_12066.getTarget();
            double var2 = 64.0;
            if (var1.squaredDistanceTo(this.field_12066) < var2 * var2) {
                double var4 = var1.x - this.field_12066.x;
                double var6 = var1.z - this.field_12066.z;
                this.field_12066.bodyYaw = this.field_12066.yaw = -((float)MathHelper.atan2(var4, var6)) * 180.0F / (float) Math.PI;
            }
        }
    }
}

