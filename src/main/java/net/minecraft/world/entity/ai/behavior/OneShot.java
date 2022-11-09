package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;

public abstract class OneShot<E extends LivingEntity> implements BehaviorControl<E>, Trigger<E> {
    private Behavior.Status status;

    public OneShot() {
        this.status = Behavior.Status.STOPPED;
    }

    public final Behavior.Status getStatus() {
        return this.status;
    }

    public final boolean tryStart(ServerLevel serverLevel, E livingEntity, long l) {
        if (this.trigger(serverLevel, livingEntity, l)) {
            this.status = Behavior.Status.RUNNING;
            return true;
        } else {
            return false;
        }
    }

    public final void tickOrStop(ServerLevel serverLevel, E livingEntity, long l) {
        this.doStop(serverLevel, livingEntity, l);
    }

    public final void doStop(ServerLevel serverLevel, E livingEntity, long l) {
        this.status = Behavior.Status.STOPPED;
    }

    public String debugString() {
        return this.getClass().getSimpleName();
    }
}

