package net.minecraft;

import net.minecraft.entity.ai.control.JumpControl;
import net.minecraft.entity.passive.RabbitEntity;

public class class_2628 extends JumpControl {
    private RabbitEntity field_11999;
    private boolean field_12000;

    public class_2628(RabbitEntity var1, RabbitEntity var2) {
        super(var2);
        this.field_11998 = var1;
        this.field_12000 = false;
        this.field_11999 = var2;
    }

    public boolean method_11098() {
        return this.active;
    }

    public boolean method_11099() {
        return this.field_12000;
    }

    public void method_11097(boolean var1) {
        this.field_12000 = var1;
    }

    @Override
    public void tick() {
        if (this.active) {
            this.field_11999.method_11080(class_2625.STEP);
            this.active = false;
        }
    }
}

