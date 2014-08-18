package net.minecraft.entity.ai.goal;

import com.google.common.base.Predicate;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;

public class UntamedActiveTargetGoal extends ActiveTargetGoal {
    private TameableEntity pet;

    public UntamedActiveTargetGoal(TameableEntity var1, Class var2, boolean var3, Predicate var4) {
        super(var1, var2, 10, var3, false, var4);
        this.pet = var1;
    }

    @Override
    public boolean canStart() {
        return !this.pet.isTamed() && super.canStart();
    }
}

