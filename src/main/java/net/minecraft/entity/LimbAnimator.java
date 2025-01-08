package net.minecraft.entity;

import net.minecraft.util.math.MathHelper;

public class LimbAnimator {
    private float lastSpeed;
    private float speed;
    private float pos;
    private float scale = 1.0F;

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public void updateLimbs(float speed, float multiplier, float scale) {
        this.lastSpeed = this.speed;
        this.speed = this.speed + (speed - this.speed) * multiplier;
        this.pos = this.pos + this.speed;
        this.scale = scale;
    }

    public void reset() {
        this.lastSpeed = 0.0F;
        this.speed = 0.0F;
        this.pos = 0.0F;
    }

    public float getSpeed() {
        return this.speed;
    }

    public float getSpeed(float tickDelta) {
        return Math.min(MathHelper.lerp(tickDelta, this.lastSpeed, this.speed), 1.0F);
    }

    public float getPos() {
        return this.pos * this.scale;
    }

    public float getPos(float tickDelta) {
        return (this.pos - this.speed * (1.0F - tickDelta)) * this.scale;
    }

    public boolean isLimbMoving() {
        return this.speed > 1.0E-5F;
    }
}

