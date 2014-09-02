package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.passive.RabbitEntity;

class class_2626 extends FleeEntityGoal {
    private RabbitEntity field_11996;

    public class_2626(RabbitEntity var1, Predicate var2, float var3, double var4, double var6) {
        super(var1, var2, var3, var4, var6);
        this.field_11996 = var1;
    }

    @Override
    public void tick() {
        super.tick();
    }
}

