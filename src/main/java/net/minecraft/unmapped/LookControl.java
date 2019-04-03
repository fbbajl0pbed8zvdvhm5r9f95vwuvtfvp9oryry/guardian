package net.minecraft.unmapped;

import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

public class LookControl extends net.minecraft.entity.ai.control.LookControl {
    private final int f_01451584;

    public LookControl(MobEntity mobEntity, int i) {
        super(mobEntity);
        this.f_01451584 = i;
    }

    @Override
    public void tick() {
        if (this.active) {
            this.active = false;
            this.mob.headYaw = this.clampAndWrapAngle(this.mob.headYaw, this.m_76376820() + 20.0F, this.yaw);
            this.mob.pitch = this.clampAndWrapAngle(this.mob.pitch, this.m_75798711() + 10.0F, this.pitch);
        } else {
            if (this.mob.getNavigation().isDone()) {
                this.mob.pitch = this.clampAndWrapAngle(this.mob.pitch, 0.0F, 5.0F);
            }

            this.mob.headYaw = this.clampAndWrapAngle(this.mob.headYaw, this.mob.bodyYaw, this.yaw);
        }

        float f = MathHelper.wrapDegrees(this.mob.headYaw - this.mob.bodyYaw);
        if (f < -this.f_01451584) {
            this.mob.bodyYaw -= 4.0F;
        } else if (f > this.f_01451584) {
            this.mob.bodyYaw += 4.0F;
        }
    }
}

