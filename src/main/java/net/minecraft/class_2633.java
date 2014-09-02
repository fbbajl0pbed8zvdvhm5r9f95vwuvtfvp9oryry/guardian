package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.ai.goal.FollowTargetGoal;

class class_2633 extends FollowTargetGoal {
    public class_2633(PathAwareEntity var1, Class var2, int var3, boolean var4, boolean var5, Predicate var6) {
        super(var1, var2, var3, var4, var5, var6);
        this.targetPredicate = new class_4536(this, var6, var1);
    }
}

