package net.minecraft.entity.ai.goal;

import net.minecraft.entity.mob.MobEntity;

public class StopAndLookAtEntityGoal extends LookAtEntityGoal {
    public StopAndLookAtEntityGoal(MobEntity var1, Class var2, float var3, float var4) {
        super(var1, var2, var3, var4);
        this.setCategoryBits(3);
    }
}

