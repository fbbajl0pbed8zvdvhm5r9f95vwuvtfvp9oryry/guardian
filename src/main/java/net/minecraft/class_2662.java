package net.minecraft;

import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.mob.SpiderEntity;

class class_2662 extends FollowTargetGoal {
    public class_2662(SpiderEntity var1, Class var2) {
        super(var1, var2, true);
    }

    @Override
    public boolean canStart() {
        float var1 = this.mob.getBrightnessAtEyes(1.0F);
        return var1 >= 0.5F ? false : super.canStart();
    }
}

