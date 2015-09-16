package net.minecraft.entity.ai.control;

import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

public class MovementControl {
    protected final MobEntity mob;
    protected double x;
    protected double y;
    protected double z;
    protected double speed;
    protected float strafeForward;
    protected float strafeRight;
    protected MovementControl.Operation operation = MovementControl.Operation.WAIT;

    public MovementControl(MobEntity mobEntity) {
        this.mob = mobEntity;
    }

    public boolean isMoving() {
        return this.operation == MovementControl.Operation.MOVE_TO;
    }

    public double getSpeed() {
        return this.speed;
    }

    public void update(double d, double e, double f, double g) {
        this.x = d;
        this.y = e;
        this.z = f;
        this.speed = g;
        this.operation = MovementControl.Operation.MOVE_TO;
    }

    public void strafe(float f, float g) {
        this.operation = MovementControl.Operation.STRAFE;
        this.strafeForward = f;
        this.strafeRight = g;
        this.speed = 0.25;
    }

    public void set(MovementControl movementControl) {
        this.operation = movementControl.operation;
        this.x = movementControl.x;
        this.y = movementControl.y;
        this.z = movementControl.z;
        this.speed = Math.max(movementControl.speed, 1.0);
        this.strafeForward = movementControl.strafeForward;
        this.strafeRight = movementControl.strafeRight;
    }

    public void tick() {
        if (this.operation == MovementControl.Operation.STRAFE) {
            this.mob.setSpeed((float)(this.speed * this.mob.getAttribute(EntityAttributes.MOVEMENT_SPEED).get()));
            this.mob.setForwardsSpeed(this.strafeForward);
            this.mob.setSidewaysSpeed(this.strafeRight);
            this.operation = MovementControl.Operation.WAIT;
        } else if (this.operation == MovementControl.Operation.MOVE_TO) {
            this.operation = MovementControl.Operation.WAIT;
            int i = MathHelper.floor(this.mob.getShape().minY + 0.5);
            double d = this.x - this.mob.x;
            double e = this.z - this.mob.z;
            double f = this.y - i;
            double g = d * d + f * f + e * e;
            if (g < 2.5000003E-7F) {
                this.mob.setForwardsSpeed(0.0F);
                return;
            }

            float h = (float)(MathHelper.fastAtan2(e, d) * 180.0 / (float) Math.PI) - 90.0F;
            this.mob.yaw = this.clampAndWrapAngle(this.mob.yaw, h, 30.0F);
            this.mob.setSpeed((float)(this.speed * this.mob.getAttribute(EntityAttributes.MOVEMENT_SPEED).get()));
            if (f > 0.0 && d * d + e * e < 1.0) {
                this.mob.getJumpControl().setActive();
            }
        } else {
            this.mob.setForwardsSpeed(0.0F);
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

        float j = f + i;
        if (j < 0.0F) {
            j += 360.0F;
        } else if (j > 360.0F) {
            j -= 360.0F;
        }

        return j;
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

    public enum Operation {
        WAIT,
        MOVE_TO,
        STRAFE;
    }
}

