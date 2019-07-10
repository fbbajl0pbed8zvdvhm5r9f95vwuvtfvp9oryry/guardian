package net.minecraft.entity.ai.control;

import net.minecraft.block.Block;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ai.pathing.NodeEvaluator;
import net.minecraft.entity.ai.pathing.PathBlockingType;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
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
        if (this.operation != MovementControl.Operation.JUMPING) {
            this.operation = MovementControl.Operation.MOVE_TO;
        }
    }

    public void strafe(float f, float g) {
        this.operation = MovementControl.Operation.STRAFE;
        this.strafeForward = f;
        this.strafeRight = g;
        this.speed = 0.25;
    }

    public void tick() {
        if (this.operation == MovementControl.Operation.STRAFE) {
            float f = (float)this.mob.getAttribute(EntityAttributes.MOVEMENT_SPEED).get();
            float g = (float)this.speed * f;
            float h = this.strafeForward;
            float i = this.strafeRight;
            float j = MathHelper.sqrt(h * h + i * i);
            if (j < 1.0F) {
                j = 1.0F;
            }

            j = g / j;
            h *= j;
            i *= j;
            float k = MathHelper.sin(this.mob.yaw * (float) (Math.PI / 180.0));
            float l = MathHelper.cos(this.mob.yaw * (float) (Math.PI / 180.0));
            float m = h * l - i * k;
            float n = i * l + h * k;
            PathNavigation pathNavigation = this.mob.getNavigation();
            if (pathNavigation != null) {
                NodeEvaluator nodeEvaluator = pathNavigation.getNodeEvaluator();
                if (nodeEvaluator != null
                    && nodeEvaluator.getBlockingType(
                            this.mob.world, MathHelper.floor(this.mob.x + m), MathHelper.floor(this.mob.y), MathHelper.floor(this.mob.z + n)
                        )
                        != PathBlockingType.WALKABLE) {
                    this.strafeForward = 1.0F;
                    this.strafeRight = 0.0F;
                    g = f;
                }
            }

            this.mob.setSpeed(g);
            this.mob.setForwardsSpeed(this.strafeForward);
            this.mob.setSidewaysSpeed(this.strafeRight);
            this.operation = MovementControl.Operation.WAIT;
        } else if (this.operation == MovementControl.Operation.MOVE_TO) {
            this.operation = MovementControl.Operation.WAIT;
            double d = this.x - this.mob.x;
            double e = this.z - this.mob.z;
            double o = this.y - this.mob.y;
            double p = d * d + o * o + e * e;
            if (p < 2.5000003E-7F) {
                this.mob.setForwardsSpeed(0.0F);
                return;
            }

            float q = (float)(MathHelper.fastAtan2(e, d) * 180.0F / (float)Math.PI) - 90.0F;
            this.mob.yaw = this.clampAndWrapAngle(this.mob.yaw, q, 90.0F);
            this.mob.setSpeed((float)(this.speed * this.mob.getAttribute(EntityAttributes.MOVEMENT_SPEED).get()));
            BlockPos blockPos = new BlockPos(this.mob);
            BlockState blockState = this.mob.world.getBlockState(blockPos);
            Block block = blockState.getBlock();
            VoxelShape voxelShape = blockState.getCollisionShape(this.mob.world, blockPos);
            if (o > this.mob.stepHeight && d * d + e * e < Math.max(1.0F, this.mob.m_2698934())
                || !voxelShape.isEmpty()
                    && this.mob.y < voxelShape.max(Direction.Axis.Y) + blockPos.getY()
                    && !block.is(BlockTags.DOORS)
                    && !block.is(BlockTags.f_1995398)) {
                this.mob.getJumpControl().setActive();
                this.operation = MovementControl.Operation.JUMPING;
            }
        } else if (this.operation == MovementControl.Operation.JUMPING) {
            this.mob.setSpeed((float)(this.speed * this.mob.getAttribute(EntityAttributes.MOVEMENT_SPEED).get()));
            if (this.mob.onGround) {
                this.operation = MovementControl.Operation.WAIT;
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
        STRAFE,
        JUMPING;
    }
}

