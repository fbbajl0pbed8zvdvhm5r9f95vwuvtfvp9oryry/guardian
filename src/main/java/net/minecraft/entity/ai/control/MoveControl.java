package net.minecraft.entity.ai.control;

import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

public class MoveControl {
    protected MobEntity entity;
    protected double targetX;
    protected double targetY;
    protected double targetZ;
    protected double speed;
    protected boolean moving;

    public MoveControl(MobEntity var1) {
        this.entity = var1;
        this.targetX = var1.x;
        this.targetY = var1.y;
        this.targetZ = var1.z;
    }

    public boolean isMoving() {
        return this.moving;
    }

    public double getSpeed() {
        return this.speed;
    }

    public void moveTo(double var1, double var3, double var5, double var7) {
        this.targetX = var1;
        this.targetY = var3;
        this.targetZ = var5;
        this.speed = var7;
        this.moving = true;
    }

    public void updateMovement() {
        this.entity.setForwardSpeed(0.0F);
        if (this.moving) {
            this.moving = false;
            int var1 = MathHelper.floor(this.entity.getBoundingBox().minY + 0.5);
            double var2 = this.targetX - this.entity.x;
            double var4 = this.targetZ - this.entity.z;
            double var6 = this.targetY - var1;
            double var8 = var2 * var2 + var6 * var6 + var4 * var4;
            if (!(var8 < 2.5000003E-7F)) {
                float var10 = (float)(MathHelper.atan2(var4, var2) * 180.0 / (float) Math.PI) - 90.0F;
                this.entity.yaw = this.wrapDegrees(this.entity.yaw, var10, 30.0F);
                this.entity.setMovementSpeed((float)(this.speed * this.entity.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).getValue()));
                if (var6 > 0.0 && var2 * var2 + var4 * var4 < 1.0) {
                    this.entity.getJumpControl().setActive();
                }
            }
        }
    }

    protected float wrapDegrees(float var1, float var2, float var3) {
        float var4 = MathHelper.wrapDegrees(var2 - var1);
        if (var4 > var3) {
            var4 = var3;
        }

        if (var4 < -var3) {
            var4 = -var3;
        }

        float var5 = var1 + var4;
        if (var5 < 0.0F) {
            var5 += 360.0F;
        } else if (var5 > 360.0F) {
            var5 -= 360.0F;
        }

        return var5;
    }

    public double getTargetX() {
        return this.targetX;
    }

    public double getTargetY() {
        return this.targetY;
    }

    public double getTargetZ() {
        return this.targetZ;
    }
}

