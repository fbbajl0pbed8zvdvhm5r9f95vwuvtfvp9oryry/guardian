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
            double d = this.lookX - this.mob.x;
            double e = this.lookY - (this.mob.y + this.mob.getEyeHeight());
            double f = this.lookZ - this.mob.z;
            double g = MathHelper.sqrt(d * d + f * f);
            float h = (float)(MathHelper.fastAtan2(f, d) * 180.0F / (float)Math.PI) - 90.0F + 20.0F;
            float i = (float)(-(MathHelper.fastAtan2(e, g) * 180.0F / (float)Math.PI)) + 10.0F;
            this.mob.pitch = this.clampAndWrapAngle(this.mob.pitch, i, this.pitch);
            this.mob.headYaw = this.clampAndWrapAngle(this.mob.headYaw, h, this.yaw);
        } else {
            if (this.mob.getNavigation().isDone()) {
                this.mob.pitch = this.clampAndWrapAngle(this.mob.pitch, 0.0F, 5.0F);
            }

            this.mob.headYaw = this.clampAndWrapAngle(this.mob.headYaw, this.mob.bodyYaw, this.yaw);
        }

        float j = MathHelper.wrapDegrees(this.mob.headYaw - this.mob.bodyYaw);
        if (j < -this.f_01451584) {
            this.mob.bodyYaw -= 4.0F;
        } else if (j > this.f_01451584) {
            this.mob.bodyYaw += 4.0F;
        }
    }
}

