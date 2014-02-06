package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.ai.control.MovementControl;
import net.minecraft.entity.living.attribute.EntityAttributes;

class SlimeEntity__MovementControl extends MovementControl {
    private float yaw;
    private int jumpCooldownTicks;
    private SlimeEntity entity;
    private boolean aggressive;

    public SlimeEntity__MovementControl(SlimeEntity var1) {
        super(var1);
        this.entity = var1;
    }

    public void setDirection(float var1, boolean var2) {
        this.yaw = var1;
        this.aggressive = var2;
    }

    public void setSpeed(double var1) {
        this.speed = var1;
        this.moving = true;
    }

    @Override
    public void tick() {
        this.mob.yaw = this.clampAndWrapAngle(this.mob.yaw, this.yaw, 30.0F);
        this.mob.headYaw = this.mob.yaw;
        this.mob.bodyYaw = this.mob.yaw;
        if (!this.moving) {
            this.mob.setForwardsSpeed(0.0F);
        } else {
            this.moving = false;
            if (this.mob.onGround) {
                this.mob.setSpeed((float)(this.speed * this.mob.getAttribute(EntityAttributes.MOVEMENT_SPEED).get()));
                if (this.jumpCooldownTicks-- <= 0) {
                    this.jumpCooldownTicks = this.entity.getTicksUntilNextJump();
                    if (this.aggressive) {
                        this.jumpCooldownTicks /= 3;
                    }

                    this.entity.getJumpControl().setActive();
                    if (this.entity.makesJumpSound()) {
                        this.entity
                            .playSound(
                                this.entity.getSoundName(),
                                this.entity.getSoundVolume(),
                                ((this.entity.getRandom().nextFloat() - this.entity.getRandom().nextFloat()) * 0.2F + 1.0F) * 0.8F
                            );
                    }
                } else {
                    this.entity.sidewaysSpeed = this.entity.forwardSpeed = 0.0F;
                    this.mob.setSpeed(0.0F);
                }
            } else {
                this.mob.setSpeed((float)(this.speed * this.mob.getAttribute(EntityAttributes.MOVEMENT_SPEED).get()));
            }
        }
    }
}

