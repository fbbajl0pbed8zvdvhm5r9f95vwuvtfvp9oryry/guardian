package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.ai.control.LookControl;
import net.minecraft.entity.ai.control.MovementControl;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.util.math.MathHelper;

class GuardianEntity__GuardianMovementControl extends MovementControl {
    private GuardianEntity guardianEntity;

    public GuardianEntity__GuardianMovementControl(GuardianEntity var1) {
        super(var1);
        this.guardianEntity = var1;
    }

    @Override
    public void tick() {
        if (this.moving && !this.guardianEntity.getNavigation().isDone()) {
            double var1 = this.x - this.guardianEntity.x;
            double var3 = this.y - this.guardianEntity.y;
            double var5 = this.z - this.guardianEntity.z;
            double var7 = var1 * var1 + var3 * var3 + var5 * var5;
            var7 = MathHelper.sqrt(var7);
            var3 /= var7;
            float var9 = (float)(MathHelper.fastAtan2(var5, var1) * 180.0 / (float) Math.PI) - 90.0F;
            this.guardianEntity.yaw = this.clampAndWrapAngle(this.guardianEntity.yaw, var9, 30.0F);
            this.guardianEntity.bodyYaw = this.guardianEntity.yaw;
            float var10 = (float)(this.speed * this.guardianEntity.getAttribute(EntityAttributes.MOVEMENT_SPEED).get());
            this.guardianEntity.setSpeed(this.guardianEntity.getSpeed() + (var10 - this.guardianEntity.getSpeed()) * 0.125F);
            double var11 = Math.sin((this.guardianEntity.ticks + this.guardianEntity.getNetworkId()) * 0.5) * 0.05;
            double var13 = Math.cos(this.guardianEntity.yaw * (float) Math.PI / 180.0F);
            double var15 = Math.sin(this.guardianEntity.yaw * (float) Math.PI / 180.0F);
            this.guardianEntity.velocityX += var11 * var13;
            this.guardianEntity.velocityZ += var11 * var15;
            var11 = Math.sin((this.guardianEntity.ticks + this.guardianEntity.getNetworkId()) * 0.75) * 0.05;
            this.guardianEntity.velocityY += var11 * (var15 + var13) * 0.25;
            this.guardianEntity.velocityY = this.guardianEntity.velocityY + this.guardianEntity.getSpeed() * var3 * 0.1;
            LookControl var17 = this.guardianEntity.getLookControl();
            double var18 = this.guardianEntity.x + var1 / var7 * 2.0;
            double var20 = this.guardianEntity.getEyeHeight() + this.guardianEntity.y + var3 / var7 * 1.0;
            double var22 = this.guardianEntity.z + var5 / var7 * 2.0;
            double var24 = var17.getLookX();
            double var26 = var17.getLookY();
            double var28 = var17.getLookZ();
            if (!var17.isLookingAtSpecificPosition()) {
                var24 = var18;
                var26 = var20;
                var28 = var22;
            }

            this.guardianEntity
                .getLookControl()
                .lookAt(var24 + (var18 - var24) * 0.125, var26 + (var20 - var26) * 0.125, var28 + (var22 - var28) * 0.125, 10.0F, 40.0F);
            GuardianEntity.m_76653510(this.guardianEntity, true);
        } else {
            this.guardianEntity.setSpeed(0.0F);
            GuardianEntity.m_76653510(this.guardianEntity, false);
        }
    }
}

