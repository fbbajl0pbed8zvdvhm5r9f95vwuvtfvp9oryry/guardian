package net.minecraft;

import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.SlimeEntity;

class class_2660 extends Goal {
    private SlimeEntity field_12102;
    private float field_12103;
    private int field_12104;

    public class_2660(SlimeEntity var1) {
        this.field_12102 = var1;
        this.setCategoryBits(2);
    }

    @Override
    public boolean canStart() {
        return this.field_12102.getTarget() == null && (this.field_12102.onGround || this.field_12102.isTouchingWater() || this.field_12102.isTouchingLava());
    }

    @Override
    public void tick() {
        if (--this.field_12104 <= 0) {
            this.field_12104 = 40 + this.field_12102.getRandom().nextInt(60);
            this.field_12103 = this.field_12102.getRandom().nextInt(360);
        }

        ((class_2659)this.field_12102.getMotionHelper()).method_11216(this.field_12103, false);
    }
}

