package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.IntRange;
import net.minecraft.world.entity.LivingEntity;

public class RunSometimes<E extends LivingEntity> extends Behavior<E> {
    private boolean resetTicks;
    private boolean wasRunning;
    private final IntRange interval;
    private final Behavior<? super E> wrappedBehavior;
    private int ticksUntilNextStart;

    public RunSometimes(Behavior<? super E> behavior, IntRange intRange) {
        this(behavior, false, intRange);
    }

    public RunSometimes(Behavior<? super E> behavior, boolean bl, IntRange intRange) {
        super(behavior.entryCondition);
        this.wrappedBehavior = behavior;
        this.resetTicks = !bl;
        this.interval = intRange;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, E owner) {
        if (!this.wrappedBehavior.checkExtraStartConditions(level, owner)) {
            return false;
        }

        if (this.resetTicks) {
            this.resetTicksUntilNextStart(level);
            this.resetTicks = false;
        }

        if (this.ticksUntilNextStart > 0) {
            this.ticksUntilNextStart--;
        }

        return !this.wasRunning && this.ticksUntilNextStart == 0;
    }

    @Override
    protected void start(ServerLevel level, E entity, long gameTime) {
        this.wrappedBehavior.start(level, entity, gameTime);
    }

    @Override
    protected boolean canStillUse(ServerLevel level, E entity, long gameTime) {
        return this.wrappedBehavior.canStillUse(level, entity, gameTime);
    }

    @Override
    protected void tick(ServerLevel level, E owner, long gameTime) {
        this.wrappedBehavior.tick(level, owner, gameTime);
        this.wasRunning = this.wrappedBehavior.getStatus() == Behavior.Status.RUNNING;
    }

    @Override
    protected void stop(ServerLevel level, E entity, long gameTime) {
        this.resetTicksUntilNextStart(level);
        this.wrappedBehavior.stop(level, entity, gameTime);
    }

    private void resetTicksUntilNextStart(ServerLevel serverLevel) {
        this.ticksUntilNextStart = this.interval.randomValue(serverLevel.random);
    }

    @Override
    protected boolean timedOut(long gameTime) {
        return false;
    }

    @Override
    public String toString() {
        return "RunSometimes: " + this.wrappedBehavior;
    }
}

