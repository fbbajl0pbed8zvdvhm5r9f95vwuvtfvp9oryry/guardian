package net.minecraft.entity.ai.control;

import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

public class BodyControl {
    private final MobEntity entity;
    private int activeTicks;
    private float lastHeadYaw;

    public BodyControl(MobEntity mobEntity) {
        this.entity = mobEntity;
    }

    public void tick() {
        if (this.m_06001749()) {
            this.entity.bodyYaw = this.entity.yaw;
            this.m_29345600();
            this.lastHeadYaw = this.entity.headYaw;
            this.activeTicks = 0;
        } else {
            if (this.m_11103070()) {
                if (Math.abs(this.entity.headYaw - this.lastHeadYaw) > 15.0F) {
                    this.activeTicks = 0;
                    this.lastHeadYaw = this.entity.headYaw;
                    this.m_27292327();
                } else {
                    this.activeTicks++;
                    if (this.activeTicks > 10) {
                        this.m_01557638();
                    }
                }
            }
        }
    }

    private void m_27292327() {
        this.entity.bodyYaw = MathHelper.m_82141949(this.entity.bodyYaw, this.entity.headYaw, this.entity.getMaxHeadRotation());
    }

    private void m_29345600() {
        this.entity.headYaw = MathHelper.m_82141949(this.entity.headYaw, this.entity.bodyYaw, this.entity.getMaxHeadRotation());
    }

    private void m_01557638() {
        int i = this.activeTicks - 10;
        float f = MathHelper.clamp(i / 10.0F, 0.0F, 1.0F);
        float g = this.entity.getMaxHeadRotation() * (1.0F - f);
        this.entity.bodyYaw = MathHelper.m_82141949(this.entity.bodyYaw, this.entity.headYaw, g);
    }

    private boolean m_11103070() {
        return this.entity.getPassengers().isEmpty() || !(this.entity.getPassengers().get(0) instanceof MobEntity);
    }

    private boolean m_06001749() {
        double d = this.entity.x - this.entity.lastX;
        double e = this.entity.z - this.entity.lastZ;
        return d * d + e * e > 2.5000003E-7F;
    }
}

