package net.minecraft.entity.ai.control;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

public class MoveControl {
    private MobEntity entity;
    private double targetX;
    private double targetY;
    private double targetZ;
    private float field_3444;
    private boolean moving = false;

    public MoveControl(MobEntity var1) {
        this.entity = var1;
        this.targetX = var1.x;
        this.targetY = var1.y;
        this.targetZ = var1.z;
    }

    public boolean isMoving() {
        return this.moving;
    }

    public float method_2733() {
        return this.field_3444;
    }

    public void method_2731(double var1, double var3, double var5, float var7) {
        this.targetX = var1;
        this.targetY = var3;
        this.targetZ = var5;
        this.field_3444 = var7;
        this.moving = true;
    }

    public void updateMovement() {
        this.entity.setForwardSpeed(0.0F);
        if (this.moving) {
            this.moving = false;
            int var1 = MathHelper.floor(this.entity.boundingBox.minY + 0.5);
            double var2 = this.targetX - this.entity.x;
            double var4 = this.targetZ - this.entity.z;
            double var6 = this.targetY - var1;
            double var8 = var2 * var2 + var6 * var6 + var4 * var4;
            if (!(var8 < 2.5000003E-7F)) {
                float var10 = (float)(Math.atan2(var4, var2) * 180.0 / (float) Math.PI) - 90.0F;
                this.entity.yaw = this.wrapDegrees(this.entity.yaw, var10, 30.0F);
                this.entity.method_2656(this.field_3444 * this.entity.getSpeed());
                if (var6 > 0.0 && var2 * var2 + var4 * var4 < 1.0) {
                    this.entity.getJumpControl().setActive();
                }
            }
        }
    }

    private float wrapDegrees(float var1, float var2, float var3) {
        float var4 = MathHelper.wrapDegrees(var2 - var1);
        if (var4 > var3) {
            var4 = var3;
        }

        if (var4 < -var3) {
            var4 = -var3;
        }

        return var1 + var4;
    }
}

