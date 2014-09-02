package net.minecraft.entity.ai.goal;

import com.google.common.base.Predicate;
import net.minecraft.entity.passive.TameableEntity;

public class FollowTargetIfTamedGoal extends FollowTargetGoal {
    private TameableEntity tameable;

    public FollowTargetIfTamedGoal(TameableEntity var1, Class var2, boolean var3, Predicate var4) {
        super(var1, var2, 10, var3, false, var4);
        this.tameable = var1;
    }

    @Override
    public boolean canStart() {
        return !this.tameable.isTamed() && super.canStart();
    }
}

