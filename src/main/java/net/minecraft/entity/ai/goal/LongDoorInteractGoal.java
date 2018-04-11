package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.mob.MobEntity;

public class LongDoorInteractGoal extends AbstractDoorInteractGoal {
    private final boolean shouldCloseDoor;
    private int ticksLeft;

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
        this.m_47210185(true);
    }

    @Override
    public void stop() {
        this.m_47210185(false);
    }

    @Override
    public void tick() {
        this.ticksLeft--;
        super.tick();
    }
}

