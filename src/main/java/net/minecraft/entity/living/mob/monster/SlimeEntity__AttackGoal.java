package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;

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
        if (var1 == null) {
            return false;
        } else {
            return !var1.isAlive() ? false : !(var1 instanceof PlayerEntity) || !((PlayerEntity)var1).abilities.invulnerable;
        }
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
        } else if (!var1.isAlive()) {
            return false;
        } else {
            return var1 instanceof PlayerEntity && ((PlayerEntity)var1).abilities.invulnerable ? false : --this.stopTimer > 0;
        }
    }

    @Override
    public void tick() {
        this.slime.lookAt(this.slime.getAttackTarget(), 10.0F, 10.0F);
        ((SlimeEntity__MovementControl)this.slime.getMovementControl()).setDirection(this.slime.yaw, this.slime.isBig());
    }
}

