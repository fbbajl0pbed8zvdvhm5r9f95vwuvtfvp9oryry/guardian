package net.minecraft.entity.living.mob.passive.animal;

import net.minecraft.entity.ai.control.MovementControl;

class RabbitEntity__MovementControl extends MovementControl {
    private RabbitEntity rabbit;

    public RabbitEntity__MovementControl(RabbitEntity var1) {
        super(var1);
        this.rabbit = var1;
    }

    @Override
    public void tick() {
        if (this.rabbit.onGround && !this.rabbit.isJumping()) {
            this.rabbit.setSpeed(0.0);
        } else {
            this.rabbit.setSpeed(1.5);
        }

        super.tick();
    }
}

