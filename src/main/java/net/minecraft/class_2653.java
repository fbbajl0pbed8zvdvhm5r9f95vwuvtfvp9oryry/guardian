package net.minecraft;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.mob.ZombiePigmanEntity;

class class_2653 extends RevengeGoal {
    public class_2653(ZombiePigmanEntity var1) {
        super(var1, true);
    }

    @Override
    protected void setMobEntityTarget(PathAwareEntity var1, LivingEntity var2) {
        super.setMobEntityTarget(var1, var2);
        if (var1 instanceof ZombiePigmanEntity) {
            ZombiePigmanEntity.method_11210((ZombiePigmanEntity)var1, var2);
        }
    }
}

