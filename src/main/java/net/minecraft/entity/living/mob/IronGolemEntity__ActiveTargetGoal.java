package net.minecraft.entity.living.mob;

import com.google.common.base.Predicate;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;

class IronGolemEntity__ActiveTargetGoal extends ActiveTargetGoal {
    public IronGolemEntity__ActiveTargetGoal(PathFinderMobEntity var1, Class var2, int var3, boolean var4, boolean var5, Predicate var6) {
        super(var1, var2, var3, var4, var5, var6);
        this.targetFilter = new IronGolemEntity__ActiveTargetGoal__54294046(this, var6, var1);
    }
}

