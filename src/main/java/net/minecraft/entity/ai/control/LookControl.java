package net.minecraft.entity.ai.control;

import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class LookControl {
    protected final MobEntity mob;
    protected float yaw;
    protected float pitch;
    protected boolean active;
    protected double lookX;
    protected double lookY;
    protected double lookZ;

    public LookControl(MobEntity mobEntity) {
        this.mob = mobEntity;
    }

    public void m_65497880(Vec3d vec3d) {
        this.lookAt(vec3d.x, vec3d.y, vec3d.z, this.mob.getMaxHeadRotation(), this.mob.getLookPitchSpeed());
    }

    public void setLookatValues(Entity entity, float f, float g) {
        this.lookX = entity.x;
        if (entity instanceof LivingEntity) {
            this.lookY = entity.y + entity.getEyeHeight();
        } else {
            this.lookY = (entity.getShape().minY + entity.getShape().maxY) / 2.0;
        }

        this.lookZ = entity.z;
        this.yaw = f;
        this.pitch = g;
        this.active = true;
    }

    public void lookAt(double d, double e, double f, float g, float h) {
        this.lookX = d;
        this.lookY = e;
        this.lookZ = f;
        this.yaw = g;
        this.pitch = h;
        this.active = true;
    }

    public void tick() {
        this.mob.pitch = 0.0F;
        if (this.active) {
            this.active = false;
            double d = this.lookX - this.mob.x;
            double e = this.lookY - (this.mob.y + this.mob.getEyeHeight());
            double f = this.lookZ - this.mob.z;
            double g = MathHelper.sqrt(d * d + f * f);
            float h = (float)(MathHelper.fastAtan2(f, d) * 180.0F / (float)Math.PI) - 90.0F;
            float i = (float)(-(MathHelper.fastAtan2(e, g) * 180.0F / (float)Math.PI));
            this.mob.pitch = this.clampAndWrapAngle(this.mob.pitch, i, this.pitch);
            this.mob.headYaw = this.clampAndWrapAngle(this.mob.headYaw, h, this.yaw);
        } else {
            this.mob.headYaw = this.clampAndWrapAngle(this.mob.headYaw, this.mob.bodyYaw, 10.0F);
        }

        float j = MathHelper.wrapDegrees(this.mob.headYaw - this.mob.bodyYaw);
        if (!this.mob.getNavigation().isDone()) {
            if (j < -75.0F) {
                this.mob.headYaw = this.mob.bodyYaw - 75.0F;
            }

            if (j > 75.0F) {
                this.mob.headYaw = this.mob.bodyYaw + 75.0F;
            }
        }
    }

    protected float clampAndWrapAngle(float f, float g, float h) {
        float i = MathHelper.wrapDegrees(g - f);
        if (i > h) {
            i = h;
        }

        if (i < -h) {
            i = -h;
        }

        return f + i;
    }

    public boolean isLookingAtSpecificPosition() {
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

