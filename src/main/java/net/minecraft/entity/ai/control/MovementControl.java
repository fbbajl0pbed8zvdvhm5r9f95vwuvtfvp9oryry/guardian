package net.minecraft.entity.ai.control;

import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

public class MovementControl {
    protected MobEntity mob;
    protected double x;
    protected double y;
    protected double z;
    protected double speed;
    protected boolean moving;

    public MovementControl(MobEntity var1) {
        this.mob = var1;
        this.x = var1.x;
        this.y = var1.y;
        this.z = var1.z;
    }

    public boolean isMoving() {
        return this.moving;
    }

    public double getSpeed() {
        return this.speed;
    }

    public void update(double var1, double var3, double var5, double var7) {
        this.x = var1;
        this.y = var3;
        this.z = var5;
        this.speed = var7;
        this.moving = true;
    }

    public void tick() {
        this.mob.setForwardsSpeed(0.0F);
        if (this.moving) {
            this.moving = false;
            int var1 = MathHelper.floor(this.mob.getShape().minY + 0.5);
            double var2 = this.x - this.mob.x;
            double var4 = this.z - this.mob.z;
            double var6 = this.y - var1;
            double var8 = var2 * var2 + var6 * var6 + var4 * var4;
            if (!(var8 < 2.5000003E-7F)) {
                float var10 = (float)(MathHelper.fastAtan2(var4, var2) * 180.0 / (float) Math.PI) - 90.0F;
                this.mob.yaw = this.clampAndWrapAngle(this.mob.yaw, var10, 30.0F);
                this.mob.setSpeed((float)(this.speed * this.mob.getAttribute(EntityAttributes.MOVEMENT_SPEED).get()));
                if (var6 > 0.0 && var2 * var2 + var4 * var4 < 1.0) {
                    this.mob.getJumpControl().setActive();
                }
            }
        }
    }

    protected float clampAndWrapAngle(float var1, float var2, float var3) {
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

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public double getZ() {
        return this.z;
    }
}

