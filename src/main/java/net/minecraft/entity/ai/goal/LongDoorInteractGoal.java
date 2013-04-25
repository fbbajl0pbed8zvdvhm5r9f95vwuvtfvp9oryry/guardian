package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.mob.MobEntity;

public class LongDoorInteractGoal extends AbstractDoorInteractGoal {
    boolean shouldCloseDoor;
    int ticksLeft;

    public LongDoorInteractGoal(MobEntity var1, boolean var2) {
        super(var1);
        this.mob = var1;
        this.shouldCloseDoor = var2;
    }

    @Override
    public boolean shouldContinue() {
        return this.shouldCloseDoor && this.ticksLeft > 0 && super.shouldContinue();
    }

    @Override
    public void start() {
        this.ticksLeft = 20;
        this.doorBlock.updateOpenState(this.mob.world, this.doorX, this.doorY, this.doorZ, true);
    }

    @Override
    public void stop() {
        if (this.shouldCloseDoor) {
            this.doorBlock.updateOpenState(this.mob.world, this.doorX, this.doorY, this.doorZ, false);
        }
    }

    @Override
    public void tick() {
        this.ticksLeft--;
        super.tick();
    }
}

