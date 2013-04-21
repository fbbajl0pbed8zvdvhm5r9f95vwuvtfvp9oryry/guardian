package net.minecraft.entity.ai.control;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.MathHelper;

public class BodyControl {
    private LivingEntity entity;
    private int activeTicks = 0;
    private float lastHeadYaw = 0.0F;

    public BodyControl(LivingEntity var1) {
        this.entity = var1;
    }

    public void tick() {
        double var1 = this.entity.x - this.entity.lastX;
        double var3 = this.entity.z - this.entity.lastZ;
        if (var1 * var1 + var3 * var3 > 2.5000003E-7F) {
            this.entity.bodyYaw = this.entity.yaw;
            this.entity.headYaw = this.clampAndWrapAngle(this.entity.bodyYaw, this.entity.headYaw, 75.0F);
            this.lastHeadYaw = this.entity.headYaw;
            this.activeTicks = 0;
        } else {
            float var5 = 75.0F;
            if (Math.abs(this.entity.headYaw - this.lastHeadYaw) > 15.0F) {
                this.activeTicks = 0;
                this.lastHeadYaw = this.entity.headYaw;
            } else {
                this.activeTicks++;
                byte var6 = 10;
                if (this.activeTicks > 10) {
                    var5 = Math.max(1.0F - (this.activeTicks - 10) / 10.0F, 0.0F) * 75.0F;
                }
            }

            this.entity.bodyYaw = this.clampAndWrapAngle(this.entity.headYaw, this.entity.bodyYaw, var5);
        }
    }

    private float clampAndWrapAngle(float var1, float var2, float var3) {
        float var4 = MathHelper.wrapDegrees(var1 - var2);
        if (var4 < -var3) {
            var4 = -var3;
        }

        if (var4 >= var3) {
            var4 = var3;
        }

        return var1 - var4;
    }
}

