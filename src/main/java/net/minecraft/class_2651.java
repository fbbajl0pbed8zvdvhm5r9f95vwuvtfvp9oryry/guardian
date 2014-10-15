package net.minecraft;

import net.minecraft.entity.ai.control.LookControl;
import net.minecraft.entity.ai.control.MoveControl;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.util.math.MathHelper;

class class_2651 extends MoveControl {
    private GuardianEntity field_12085;

    public class_2651(GuardianEntity var1) {
        super(var1);
        this.field_12085 = var1;
    }

    @Override
    public void updateMovement() {
        if (this.moving && !this.field_12085.getNavigation().isIdle()) {
            double var1 = this.targetX - this.field_12085.x;
            double var3 = this.targetY - this.field_12085.y;
            double var5 = this.targetZ - this.field_12085.z;
            double var7 = var1 * var1 + var3 * var3 + var5 * var5;
            var7 = MathHelper.sqrt(var7);
            var3 /= var7;
            float var9 = (float)(MathHelper.atan2(var5, var1) * 180.0 / (float) Math.PI) - 90.0F;
            this.field_12085.yaw = this.wrapDegrees(this.field_12085.yaw, var9, 30.0F);
            this.field_12085.bodyYaw = this.field_12085.yaw;
            float var10 = (float)(this.speed * this.field_12085.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).getValue());
            this.field_12085.setMovementSpeed(this.field_12085.getMovementSpeed() + (var10 - this.field_12085.getMovementSpeed()) * 0.125F);
            double var11 = Math.sin((this.field_12085.ticksAlive + this.field_12085.getEntityId()) * 0.5) * 0.05;
            double var13 = Math.cos(this.field_12085.yaw * (float) Math.PI / 180.0F);
            double var15 = Math.sin(this.field_12085.yaw * (float) Math.PI / 180.0F);
            this.field_12085.velocityX += var11 * var13;
            this.field_12085.velocityZ += var11 * var15;
            var11 = Math.sin((this.field_12085.ticksAlive + this.field_12085.getEntityId()) * 0.75) * 0.05;
            this.field_12085.velocityY += var11 * (var15 + var13) * 0.25;
            this.field_12085.velocityY = this.field_12085.velocityY + this.field_12085.getMovementSpeed() * var3 * 0.1;
            LookControl var17 = this.field_12085.getLookControl();
            double var18 = this.field_12085.x + var1 / var7 * 2.0;
            double var20 = this.field_12085.getEyeHeight() + this.field_12085.y + var3 / var7 * 1.0;
            double var22 = this.field_12085.z + var5 / var7 * 2.0;
            double var24 = var17.getLookX();
            double var26 = var17.getLookY();
            double var28 = var17.getLookZ();
            if (!var17.isActive()) {
                var24 = var18;
                var26 = var20;
                var28 = var22;
            }

            this.field_12085
                .getLookControl()
                .lookAt(var24 + (var18 - var24) * 0.125, var26 + (var20 - var26) * 0.125, var28 + (var22 - var28) * 0.125, 10.0F, 40.0F);
            GuardianEntity.method_11196(this.field_12085, true);
        } else {
            this.field_12085.setMovementSpeed(0.0F);
            GuardianEntity.method_11196(this.field_12085, false);
        }
    }
}

