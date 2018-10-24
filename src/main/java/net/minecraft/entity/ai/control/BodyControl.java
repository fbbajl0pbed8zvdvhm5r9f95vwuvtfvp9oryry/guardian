package net.minecraft.entity.ai.control;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

public class BodyControl {
    private final LivingEntity entity;
    private int activeTicks;
    private float lastHeadYaw;

    public BodyControl(LivingEntity livingEntity) {
        this.entity = livingEntity;
    }

    public void tick() {
        double d = this.entity.x - this.entity.lastX;
        double e = this.entity.z - this.entity.lastZ;
        if (d * d + e * e > 2.5000003E-7F) {
            this.entity.bodyYaw = this.entity.yaw;
            this.entity.headYaw = this.clampAndWrapAngle(this.entity.bodyYaw, this.entity.headYaw, ((MobEntity)this.entity).getMaxHeadRotation());
            this.lastHeadYaw = this.entity.headYaw;
            this.activeTicks = 0;
        } else {
            if (this.entity.getPassengers().isEmpty() || !(this.entity.getPassengers().get(0) instanceof MobEntity)) {
                float f = 75.0F;
                if (Math.abs(this.entity.headYaw - this.lastHeadYaw) > 15.0F) {
                    this.activeTicks = 0;
                    this.lastHeadYaw = this.entity.headYaw;
                } else {
                    this.activeTicks++;
                    int i = 10;
                    if (this.activeTicks > 10) {
                        f = Math.max(1.0F - (this.activeTicks - 10) / 10.0F, 0.0F) * ((MobEntity)this.entity).getMaxHeadRotation();
                    }
                }

                this.entity.bodyYaw = this.clampAndWrapAngle(this.entity.headYaw, this.entity.bodyYaw, f);
            }
        }
    }

    private float clampAndWrapAngle(float f, float g, float h) {
        float i = MathHelper.wrapDegrees(f - g);
        if (i < -h) {
            i = -h;
        }

        if (i >= h) {
            i = h;
        }

        return f - i;
    }
}

