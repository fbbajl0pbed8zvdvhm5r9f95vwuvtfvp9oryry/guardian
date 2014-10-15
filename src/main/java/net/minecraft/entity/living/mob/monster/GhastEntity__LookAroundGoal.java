package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.MathHelper;

class GhastEntity__LookAroundGoal extends Goal {
    private GhastEntity ghast;

    public GhastEntity__LookAroundGoal(GhastEntity var1) {
        this.ghast = var1;
        this.setControls(2);
    }

    @Override
    public boolean canStart() {
        return true;
    }

    @Override
    public void tick() {
        if (this.ghast.getAttackTarget() == null) {
            this.ghast.bodyYaw = this.ghast.yaw = -((float)MathHelper.fastAtan2(this.ghast.velocityX, this.ghast.velocityZ)) * 180.0F / (float) Math.PI;
        } else {
            LivingEntity var1 = this.ghast.getAttackTarget();
            double var2 = 64.0;
            if (var1.squaredDistanceTo(this.ghast) < var2 * var2) {
                double var4 = var1.x - this.ghast.x;
                double var6 = var1.z - this.ghast.z;
                this.ghast.bodyYaw = this.ghast.yaw = -((float)MathHelper.fastAtan2(var4, var6)) * 180.0F / (float) Math.PI;
            }
        }
    }
}

