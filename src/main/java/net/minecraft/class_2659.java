package net.minecraft;

import net.minecraft.entity.ai.control.MoveControl;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.SlimeEntity;

class class_2659 extends MoveControl {
    private float field_12098;
    private int field_12099;
    private SlimeEntity field_12100;
    private boolean field_12101;

    public class_2659(SlimeEntity var1) {
        super(var1);
        this.field_12100 = var1;
    }

    public void method_11216(float var1, boolean var2) {
        this.field_12098 = var1;
        this.field_12101 = var2;
    }

    public void method_11215(double var1) {
        this.speed = var1;
        this.moving = true;
    }

    @Override
    public void updateMovement() {
        this.entity.yaw = this.wrapDegrees(this.entity.yaw, this.field_12098, 30.0F);
        this.entity.headYaw = this.entity.yaw;
        this.entity.bodyYaw = this.entity.yaw;
        if (!this.moving) {
            this.entity.setForwardSpeed(0.0F);
        } else {
            this.moving = false;
            if (this.entity.onGround) {
                this.entity.setMovementSpeed((float)(this.speed * this.entity.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).getValue()));
                if (this.field_12099-- <= 0) {
                    this.field_12099 = this.field_12100.getTicksUntilNextJump();
                    if (this.field_12101) {
                        this.field_12099 /= 3;
                    }

                    this.field_12100.getJumpControl().setActive();
                    if (this.field_12100.makesJumpSound()) {
                        this.field_12100
                            .playSound(
                                this.field_12100.getSound(),
                                this.field_12100.getSoundVolume(),
                                ((this.field_12100.getRandom().nextFloat() - this.field_12100.getRandom().nextFloat()) * 0.2F + 1.0F) * 0.8F
                            );
                    }
                } else {
                    this.field_12100.sidewaysSpeed = this.field_12100.forwardSpeed = 0.0F;
                    this.entity.setMovementSpeed(0.0F);
                }
            } else {
                this.entity.setMovementSpeed((float)(this.speed * this.entity.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).getValue()));
            }
        }
    }
}

