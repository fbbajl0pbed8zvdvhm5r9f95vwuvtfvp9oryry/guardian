package net.minecraft.entity.ai.goal;

import net.minecraft.entity.passive.TameableEntity;

public class FollowTargetIfTamedGoal extends FollowTargetGoal {
    private TameableEntity tameable;

    public FollowTargetIfTamedGoal(TameableEntity var1, Class var2, float var3, int var4, boolean var5) {
        super(var1, var2, var3, var4, var5);
        this.tameable = var1;
    }

    @Override
    public boolean canStart() {
        return this.tameable.isTamed() ? false : super.canStart();
    }
}

