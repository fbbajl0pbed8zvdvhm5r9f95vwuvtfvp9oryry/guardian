package net.minecraft;

import net.minecraft.entity.ai.control.JumpControl;
import net.minecraft.entity.passive.RabbitEntity;

public class class_1463$class_5197 extends JumpControl {
    private final RabbitEntity field_24090;
    private boolean field_24091;

    public class_1463$class_5197(RabbitEntity rabbitEntity, RabbitEntity rabbitEntity2) {
        super(rabbitEntity2);
        this.field_24089 = rabbitEntity;
        this.field_24090 = rabbitEntity2;
    }

    public boolean method_27312() {
        return this.active;
    }

    public boolean method_27313() {
        return this.field_24091;
    }

    public void method_27311(boolean bl) {
        this.field_24091 = bl;
    }

    @Override
    public void tick() {
        if (this.active) {
            this.field_24090.startJump();
            this.active = false;
        }
    }
}

