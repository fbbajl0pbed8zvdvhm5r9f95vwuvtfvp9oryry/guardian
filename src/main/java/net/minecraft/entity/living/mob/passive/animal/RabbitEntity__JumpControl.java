package net.minecraft.entity.living.mob.passive.animal;

import net.minecraft.entity.ai.control.JumpControl;

public class RabbitEntity__JumpControl extends JumpControl {
    private RabbitEntity rabbit;
    private boolean canJump;

    public RabbitEntity__JumpControl(RabbitEntity var1, RabbitEntity var2) {
        super(var2);
        this.f_74024762 = var1;
        this.canJump = false;
        this.rabbit = var2;
    }

    public boolean isActive() {
        return this.active;
    }

    public boolean canJump() {
        return this.canJump;
    }

    public void setCanJump(boolean var1) {
        this.canJump = var1;
    }

    @Override
    public void tick() {
        if (this.active) {
            this.rabbit.startJumping(RabbitEntity__Action.STEP);
            this.active = false;
        }
    }
}

