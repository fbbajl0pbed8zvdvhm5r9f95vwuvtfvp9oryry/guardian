package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.ai.goal.Goal;

class SlimeEntity__JumpAroundGoal extends Goal {
    private SlimeEntity slime;

    public SlimeEntity__JumpAroundGoal(SlimeEntity var1) {
        this.slime = var1;
        this.setControls(5);
    }

    @Override
    public boolean canStart() {
        return true;
    }

    @Override
    public void tick() {
        ((SlimeEntity__MovementControl)this.slime.getMovementControl()).setSpeed(1.0);
    }
}

