package net.minecraft.entity.living.mob.passive.animal;

import com.google.common.base.Predicate;
import net.minecraft.entity.ai.goal.FleeEntityGoal;

class RabbitEntity__FleeEntityGoal extends FleeEntityGoal {
    private RabbitEntity rabbit;

    public RabbitEntity__FleeEntityGoal(RabbitEntity var1, Predicate var2, float var3, double var4, double var6) {
        super(var1, var2, var3, var4, var6);
        this.rabbit = var1;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.mob.squaredDistanceTo(this.target) < 49.0) {
            this.rabbit.setAction(RabbitEntity__Action.SPRINT);
        } else {
            this.rabbit.setAction(RabbitEntity__Action.HOP);
        }
    }
}

