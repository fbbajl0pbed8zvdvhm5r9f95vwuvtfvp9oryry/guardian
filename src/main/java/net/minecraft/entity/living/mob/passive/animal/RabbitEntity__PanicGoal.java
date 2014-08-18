package net.minecraft.entity.living.mob.passive.animal;

import net.minecraft.entity.ai.goal.EscapeDangerGoal;

class RabbitEntity__PanicGoal extends EscapeDangerGoal {
    private RabbitEntity rabbit;

    public RabbitEntity__PanicGoal(RabbitEntity var1, double var2) {
        super(var1, var2);
        this.rabbit = var1;
    }

    @Override
    public void tick() {
        super.tick();
        this.rabbit.setSpeed(this.speed);
    }
}

