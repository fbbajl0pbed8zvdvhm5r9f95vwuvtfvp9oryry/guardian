package net.minecraft.entity.living.mob.passive.animal;

import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.living.mob.MobEntity;

class RabbitEntity__RabbitLookAtEntityGoal extends LookAtEntityGoal {
    public RabbitEntity__RabbitLookAtEntityGoal(MobEntity var1, Class var2, float var3) {
        super(var1, var2, var3);
    }

    @Override
    public boolean canStart() {
        this.targetEntity = this.mob.world.getNearestPlayer(this.mob, this.range);
        return this.targetEntity != null;
    }

    @Override
    public boolean shouldContinue() {
        return !this.targetEntity.isAlive() ? false : !(this.mob.squaredDistanceTo(this.targetEntity) > this.range * this.range);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.targetEntity != null) {
            RabbitEntity.m_16192393((RabbitEntity)this.mob, this.targetEntity.x, this.targetEntity.z);
        }
    }
}

