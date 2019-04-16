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
        this.m_78064313(vec3d.x, vec3d.y, vec3d.z);
    }

    public void setLookatValues(Entity entity, float f, float g) {
        this.lookAt(entity.x, m_11518832(entity), entity.z, f, g);
    }

    public void m_78064313(double d, double e, double f) {
        this.lookAt(d, e, f, this.mob.m_57072788(), this.mob.getLookPitchSpeed());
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
        if (this.m_65006910()) {
            this.mob.pitch = 0.0F;
        }

        if (this.active) {
            this.active = false;
            this.mob.headYaw = this.clampAndWrapAngle(this.mob.headYaw, this.m_76376820(), this.yaw);
            this.mob.pitch = this.clampAndWrapAngle(this.mob.pitch, this.m_75798711(), this.pitch);
        } else {
            this.mob.headYaw = this.clampAndWrapAngle(this.mob.headYaw, this.mob.bodyYaw, 10.0F);
        }

        if (!this.mob.getNavigation().isDone()) {
            this.mob.headYaw = MathHelper.m_82141949(this.mob.headYaw, this.mob.bodyYaw, this.mob.getMaxHeadRotation());
        }
    }

    protected boolean m_65006910() {
        return true;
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

    protected float m_75798711() {
        double d = this.lookX - this.mob.x;
        double e = this.lookY - (this.mob.y + this.mob.getEyeHeight());
        double f = this.lookZ - this.mob.z;
        double g = MathHelper.sqrt(d * d + f * f);
        return (float)(-(MathHelper.fastAtan2(e, g) * 180.0F / (float)Math.PI));
    }

    protected float m_76376820() {
        double d = this.lookX - this.mob.x;
        double e = this.lookZ - this.mob.z;
        return (float)(MathHelper.fastAtan2(e, d) * 180.0F / (float)Math.PI) - 90.0F;
    }

    protected float clampAndWrapAngle(float f, float g, float h) {
        float i = MathHelper.subtractAngles(f, g);
        float j = MathHelper.clamp(i, -h, h);
        return f + j;
    }

    private static double m_11518832(Entity entity) {
        return entity instanceof LivingEntity ? entity.y + entity.getEyeHeight() : (entity.getShape().minY + entity.getShape().maxY) / 2.0;
    }
}

