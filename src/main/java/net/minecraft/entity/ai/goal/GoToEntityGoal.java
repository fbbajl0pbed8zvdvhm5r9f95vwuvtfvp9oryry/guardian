package net.minecraft.entity.ai.goal;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;

public class GoToEntityGoal extends LookAtEntityGoal {
    public GoToEntityGoal(MobEntity var1, Class<? extends Entity> var2, float var3, float var4) {
        super(var1, var2, var3, var4);
        this.setControls(3);
    }
}

