package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.LivingEntity;

public class RunSometimes<E extends LivingEntity> extends Behavior<E> {
    private boolean resetTicks;
    private boolean wasRunning;
    private final UniformInt interval;
    private final Behavior<? super E> wrappedBehavior;
    private int ticksUntilNextStart;

    public RunSometimes(Behavior<? super E> wrappedBehavior, UniformInt interval) {
        this(wrappedBehavior, false, interval);
    }

    public RunSometimes(Behavior<? super E> wrappedBehavior, boolean keepTicks, UniformInt interval) {
        super(wrappedBehavior.entryCondition);
        this.wrappedBehavior = wrappedBehavior;
        this.resetTicks = !keepTicks;
        this.interval = interval;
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

    private void resetTicksUntilNextStart(ServerLevel level) {
        this.ticksUntilNextStart = this.interval.sample(level.random);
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

