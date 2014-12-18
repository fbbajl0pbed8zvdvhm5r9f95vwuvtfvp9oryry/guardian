package net.minecraft;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.player.PlayerEntity;

class class_2656 extends Goal {
    private SlimeEntity field_12094;
    private int field_12095;

    public class_2656(SlimeEntity var1) {
        this.field_12094 = var1;
        this.setCategoryBits(2);
    }

    @Override
    public boolean canStart() {
        LivingEntity var1 = this.field_12094.getTarget();
        if (var1 == null) {
            return false;
        } else {
            return !var1.isAlive() ? false : !(var1 instanceof PlayerEntity) || !((PlayerEntity)var1).abilities.invulnerable;
        }
    }

    @Override
    public void start() {
        this.field_12095 = 300;
        super.start();
    }

    @Override
    public boolean shouldContinue() {
        LivingEntity var1 = this.field_12094.getTarget();
        if (var1 == null) {
            return false;
        } else if (!var1.isAlive()) {
            return false;
        } else {
            return var1 instanceof PlayerEntity && ((PlayerEntity)var1).abilities.invulnerable ? false : --this.field_12095 > 0;
        }
    }

    @Override
    public void tick() {
        this.field_12094.lookAtEntity(this.field_12094.getTarget(), 10.0F, 10.0F);
        ((class_2659)this.field_12094.getMotionHelper()).method_11216(this.field_12094.yaw, this.field_12094.isBig());
    }
}

