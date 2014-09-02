package net.minecraft;

import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.SlimeEntity;

class class_2658 extends Goal {
    private SlimeEntity field_12097;

    public class_2658(SlimeEntity var1) {
        this.field_12097 = var1;
        this.setCategoryBits(5);
    }

    @Override
    public boolean canStart() {
        return true;
    }

    @Override
    public void tick() {
        ((class_2659)this.field_12097.getMotionHelper()).method_11215(1.0);
    }
}

