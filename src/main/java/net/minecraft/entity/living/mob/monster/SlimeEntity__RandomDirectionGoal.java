package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.ai.goal.Goal;

class SlimeEntity__RandomDirectionGoal extends Goal {
    private SlimeEntity entity;
    private float direction;
    private int cooldown;

    public SlimeEntity__RandomDirectionGoal(SlimeEntity var1) {
        this.entity = var1;
        this.setControls(2);
    }

    @Override
    public boolean canStart() {
        return this.entity.getAttackTarget() == null && (this.entity.onGround || this.entity.isInWater() || this.entity.isInLava());
    }

    @Override
    public void tick() {
        if (--this.cooldown <= 0) {
            this.cooldown = 40 + this.entity.getRandom().nextInt(60);
            this.direction = this.entity.getRandom().nextInt(360);
        }

        ((SlimeEntity__MovementControl)this.entity.getMovementControl()).setDirection(this.direction, false);
    }
}

