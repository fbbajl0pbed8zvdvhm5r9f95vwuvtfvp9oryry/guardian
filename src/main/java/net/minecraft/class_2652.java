package net.minecraft;

import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.mob.ZombiePigmanEntity;
import net.minecraft.entity.player.PlayerEntity;

class class_2652 extends FollowTargetGoal {
    public class_2652(ZombiePigmanEntity var1) {
        super(var1, PlayerEntity.class, true);
    }

    @Override
    public boolean canStart() {
        return ((ZombiePigmanEntity)this.mob).isAngry() && super.canStart();
    }
}

