package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.living.LivingEntity;

class SlimeEntity__AttackGoal extends Goal {
    private SlimeEntity slime;
    private int stopTimer;

    public SlimeEntity__AttackGoal(SlimeEntity var1) {
        this.slime = var1;
        this.setControls(2);
    }

    @Override
    public boolean canStart() {
        LivingEntity var1 = this.slime.getAttackTarget();
        return var1 == null ? false : var1.isAlive();
    }

    @Override
    public void start() {
        this.stopTimer = 300;
        super.start();
    }

    @Override
    public boolean shouldContinue() {
        LivingEntity var1 = this.slime.getAttackTarget();
        if (var1 == null) {
            return false;
        } else {
            return !var1.isAlive() ? false : --this.stopTimer > 0;
        }
    }

    @Override
    public void tick() {
        this.slime.lookAt(this.slime.getAttackTarget(), 10.0F, 10.0F);
        ((SlimeEntity__MovementControl)this.slime.getMovementControl()).setDirection(this.slime.yaw, this.slime.isBig());
    }
}

