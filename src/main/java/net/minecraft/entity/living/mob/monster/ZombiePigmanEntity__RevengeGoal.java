package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;

class ZombiePigmanEntity__RevengeGoal extends RevengeGoal {
    public ZombiePigmanEntity__RevengeGoal(ZombiePigmanEntity var1) {
        super(var1, true);
    }

    @Override
    protected void setMobEntityTarget(PathFinderMobEntity var1, LivingEntity var2) {
        super.setMobEntityTarget(var1, var2);
        if (var1 instanceof ZombiePigmanEntity) {
            ZombiePigmanEntity.m_76809832((ZombiePigmanEntity)var1, var2);
        }
    }
}

