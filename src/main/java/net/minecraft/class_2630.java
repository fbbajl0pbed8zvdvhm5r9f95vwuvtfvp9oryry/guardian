package net.minecraft;

import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.passive.RabbitEntity;

class class_2630 extends EscapeDangerGoal {
    private RabbitEntity field_12002;

    public class_2630(RabbitEntity var1, double var2) {
        super(var1, var2);
        this.field_12002 = var1;
    }

    @Override
    public void tick() {
        super.tick();
        this.field_12002.setSpeed(this.speed);
    }
}

