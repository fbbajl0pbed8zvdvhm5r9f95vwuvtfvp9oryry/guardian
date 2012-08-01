package net.minecraft.entity.ai.goal;

import net.minecraft.entity.mob.MobEntity;

public class LongDoorInteractGoal extends DoorInteractGoal {
    boolean delayedClose;
    int ticksLeft;

    public LongDoorInteractGoal(MobEntity var1, boolean var2) {
        super(var1);
        this.mob = var1;
        this.delayedClose = var2;
    }

    @Override
    public boolean shouldContinue() {
        return this.delayedClose && this.ticksLeft > 0 && super.shouldContinue();
    }

    @Override
    public void start() {
        this.ticksLeft = 20;
        this.doorBlock.method_302(this.mob.world, this.field_3475, this.field_3476, this.field_3477, true);
    }

    @Override
    public void stop() {
        if (this.delayedClose) {
            this.doorBlock.method_302(this.mob.world, this.field_3475, this.field_3476, this.field_3477, false);
        }
    }

    @Override
    public void tick() {
        this.ticksLeft--;
        super.tick();
    }
}

