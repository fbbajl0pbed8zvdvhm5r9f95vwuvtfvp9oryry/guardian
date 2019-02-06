package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.mob.passive.animal.tameable.PerchableTameableEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class PerchOnShoulderGoal extends Goal {
    private final PerchableTameableEntity pet;
    private ServerPlayerEntity owner;
    private boolean isStopped;

    public PerchOnShoulderGoal(PerchableTameableEntity perchableTameableEntity) {
        this.pet = perchableTameableEntity;
    }

    @Override
    public boolean canStart() {
        ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)this.pet.getOwner();
        boolean bl = serverPlayerEntity != null && !serverPlayerEntity.isSpectator() && !serverPlayerEntity.abilities.flying && !serverPlayerEntity.isInWater();
        return !this.pet.isSitting() && bl && this.pet.canPerch();
    }

    @Override
    public boolean canStop() {
        return !this.isStopped;
    }

    @Override
    public void start() {
        this.owner = (ServerPlayerEntity)this.pet.getOwner();
        this.isStopped = false;
    }

    @Override
    public void tick() {
        if (!this.isStopped && !this.pet.isSitting() && !this.pet.isLeashed()) {
            if (this.pet.getShape().intersects(this.owner.getShape())) {
                this.isStopped = this.pet.canPerch(this.owner);
            }
        }
    }
}

