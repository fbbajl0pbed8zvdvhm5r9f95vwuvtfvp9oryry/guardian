package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.mob.MobEntity;

public class LongDoorInteractGoal extends AbstractDoorInteractGoal {
    boolean shouldCloseDoor;
    int ticksLeft;

    public LongDoorInteractGoal(MobEntity mobEntity, boolean bl) {
        super(mobEntity);
        this.mob = mobEntity;
        this.shouldCloseDoor = bl;
    }

    @Override
    public boolean shouldContinue() {
        return this.shouldCloseDoor && this.ticksLeft > 0 && super.shouldContinue();
    }

    @Override
    public void start() {
        this.ticksLeft = 20;
        this.doorBlock.updateOpenState(this.mob.world, this.doorPos, true);
    }

    @Override
    public void stop() {
        if (this.shouldCloseDoor) {
            this.doorBlock.updateOpenState(this.mob.world, this.doorPos, false);
        }
    }

    @Override
    public void tick() {
        this.ticksLeft--;
        super.tick();
    }
}

