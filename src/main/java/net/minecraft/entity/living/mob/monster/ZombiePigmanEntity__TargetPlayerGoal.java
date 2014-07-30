package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.living.player.PlayerEntity;

class ZombiePigmanEntity__TargetPlayerGoal extends ActiveTargetGoal {
    public ZombiePigmanEntity__TargetPlayerGoal(ZombiePigmanEntity var1) {
        super(var1, PlayerEntity.class, true);
    }

    @Override
    public boolean canStart() {
        return ((ZombiePigmanEntity)this.mob).isAngry() && super.canStart();
    }
}

