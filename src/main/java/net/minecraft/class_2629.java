package net.minecraft;

import net.minecraft.entity.ai.control.MoveControl;
import net.minecraft.entity.passive.RabbitEntity;

class class_2629 extends MoveControl {
    private RabbitEntity field_12001;

    public class_2629(RabbitEntity var1) {
        super(var1);
        this.field_12001 = var1;
    }

    @Override
    public void updateMovement() {
        if (this.field_12001.onGround && !this.field_12001.method_11081()) {
            this.field_12001.setSpeed(0.0);
        }

        super.updateMovement();
    }
}

