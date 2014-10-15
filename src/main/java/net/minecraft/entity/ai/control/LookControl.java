package net.minecraft.entity.ai.control;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

public class LookControl {
    private MobEntity entity;
    private float yaw;
    private float pitch;
    private boolean active;
    private double lookX;
    private double lookY;
    private double lookZ;

    public LookControl(MobEntity var1) {
        this.entity = var1;
    }

    public void lookAt(Entity var1, float var2, float var3) {
        this.lookX = var1.x;
        if (var1 instanceof LivingEntity) {
            this.lookY = var1.y + var1.getEyeHeight();
        } else {
            this.lookY = (var1.getBoundingBox().minY + var1.getBoundingBox().maxY) / 2.0;
        }

        this.lookZ = var1.z;
        this.yaw = var2;
        this.pitch = var3;
        this.active = true;
    }

    public void lookAt(double var1, double var3, double var5, float var7, float var8) {
        this.lookX = var1;
        this.lookY = var3;
        this.lookZ = var5;
        this.yaw = var7;
        this.pitch = var8;
        this.active = true;
    }

    public void tick() {
        this.entity.pitch = 0.0F;
        if (this.active) {
            this.active = false;
            double var1 = this.lookX - this.entity.x;
            double var3 = this.lookY - (this.entity.y + this.entity.getEyeHeight());
            double var5 = this.lookZ - this.entity.z;
            double var7 = MathHelper.sqrt(var1 * var1 + var5 * var5);
            float var9 = (float)(MathHelper.atan2(var5, var1) * 180.0 / (float) Math.PI) - 90.0F;
            float var10 = (float)(-(MathHelper.atan2(var3, var7) * 180.0 / (float) Math.PI));
            this.entity.pitch = this.clampAndWrapAngle(this.entity.pitch, var10, this.pitch);
            this.entity.headYaw = this.clampAndWrapAngle(this.entity.headYaw, var9, this.yaw);
        } else {
            this.entity.headYaw = this.clampAndWrapAngle(this.entity.headYaw, this.entity.bodyYaw, 10.0F);
        }

        float var11 = MathHelper.wrapDegrees(this.entity.headYaw - this.entity.bodyYaw);
        if (!this.entity.getNavigation().isIdle()) {
            if (var11 < -75.0F) {
                this.entity.headYaw = this.entity.bodyYaw - 75.0F;
            }

            if (var11 > 75.0F) {
                this.entity.headYaw = this.entity.bodyYaw + 75.0F;
            }
        }
    }

    private float clampAndWrapAngle(float var1, float var2, float var3) {
        float var4 = MathHelper.wrapDegrees(var2 - var1);
        if (var4 > var3) {
            var4 = var3;
        }

        if (var4 < -var3) {
            var4 = -var3;
        }

        return var1 + var4;
    }

    public boolean isActive() {
        return this.active;
    }

    public double getLookX() {
        return this.lookX;
    }

    public double getLookY() {
        return this.lookY;
    }

    public double getLookZ() {
        return this.lookZ;
    }
}

