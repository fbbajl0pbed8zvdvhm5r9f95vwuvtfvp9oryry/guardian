package net.minecraft;

import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.mob.SlimeEntity;

class class_2657 extends Goal {
    private SlimeEntity field_12096;

    public class_2657(SlimeEntity var1) {
        this.field_12096 = var1;
        this.setCategoryBits(5);
        ((MobNavigation)var1.getNavigation()).setCanSwim(true);
    }

    @Override
    public boolean canStart() {
        return this.field_12096.isTouchingWater() || this.field_12096.isTouchingLava();
    }

    @Override
    public void tick() {
        if (this.field_12096.getRandom().nextFloat() < 0.8F) {
            this.field_12096.getJumpControl().setActive();
        }

        ((class_2659)this.field_12096.getMotionHelper()).method_11215(1.2);
    }
}

