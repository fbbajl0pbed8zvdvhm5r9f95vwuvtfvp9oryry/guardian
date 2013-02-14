package net.minecraft.entity.ai.goal;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.passive.animal.tameable.TameableEntity;

public class UntamedActiveTargetGoal extends ActiveTargetGoal {
    private TameableEntity pet;

    public UntamedActiveTargetGoal(TameableEntity var1, Class<? extends Entity> var2, float var3, int var4, boolean var5) {
        super(var1, var2, var3, var4, var5);
        this.pet = var1;
    }

    @Override
    public boolean canStart() {
        return this.pet.isTamed() ? false : super.canStart();
    }
}

