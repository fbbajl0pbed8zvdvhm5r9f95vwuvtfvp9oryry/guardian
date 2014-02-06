package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.ai.goal.Goal;

class SlimeEntity__SwimAroundGoal extends Goal {
    private SlimeEntity slime;

    public SlimeEntity__SwimAroundGoal(SlimeEntity var1) {
        this.slime = var1;
        this.setControls(5);
        var1.getNavigation().setCanSwim(true);
    }

    @Override
    public boolean canStart() {
        return this.slime.isInWater() || this.slime.isInLava();
    }

    @Override
    public void tick() {
        if (this.slime.getRandom().nextFloat() < 0.8F) {
            this.slime.getJumpControl().setActive();
        }

        ((SlimeEntity__MovementControl)this.slime.getMovementControl()).setSpeed(1.2);
    }
}

