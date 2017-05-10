package net.minecraft.entity.ai.control;

import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

public class FlyingMovementControl extends MovementControl {
    public FlyingMovementControl(MobEntity mobEntity) {
        super(mobEntity);
    }

    @Override
    public void tick() {
        if (this.operation == MovementControl.Operation.MOVE_TO) {
            this.operation = MovementControl.Operation.WAIT;
            this.mob.setNoGravity(true);
            double d = this.x - this.mob.x;
            double e = this.y - this.mob.y;
            double f = this.z - this.mob.z;
            double g = d * d + e * e + f * f;
            if (g < 2.5000003E-7F) {
                this.mob.setVerticalSpeed(0.0F);
                this.mob.setForwardsSpeed(0.0F);
                return;
            }

            float h = (float)(MathHelper.fastAtan2(f, d) * 180.0F / (float)Math.PI) - 90.0F;
            this.mob.yaw = this.clampAndWrapAngle(this.mob.yaw, h, 10.0F);
            float i;
            if (this.mob.onGround) {
                i = (float)(this.speed * this.mob.getAttribute(EntityAttributes.MOVEMENT_SPEED).get());
            } else {
                i = (float)(this.speed * this.mob.getAttribute(EntityAttributes.FLYING_SPEED).get());
            }

            this.mob.setSpeed(i);
            double k = MathHelper.sqrt(d * d + f * f);
            float l = (float)(-(MathHelper.fastAtan2(e, k) * 180.0F / (float)Math.PI));
            this.mob.pitch = this.clampAndWrapAngle(this.mob.pitch, l, 10.0F);
            this.mob.setVerticalSpeed(e > 0.0 ? i : -i);
        } else {
            this.mob.setNoGravity(false);
            this.mob.setVerticalSpeed(0.0F);
            this.mob.setForwardsSpeed(0.0F);
        }
    }
}

