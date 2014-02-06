package net.minecraft.entity.living.mob.monster;

import java.util.Collections;
import java.util.List;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;

class EndermanEntity__LookAtPlayerGoal extends ActiveTargetGoal {
    private PlayerEntity pendingTarget;
    private int creepySoundTimer;
    private int targetFarAwayTicks;
    private EndermanEntity enderman;

    public EndermanEntity__LookAtPlayerGoal(EndermanEntity var1) {
        super(var1, PlayerEntity.class, true);
        this.enderman = var1;
    }

    @Override
    public boolean canStart() {
        double var1 = this.getFollowRange();
        List var3 = this.mob.world.getEntitiesOfType(PlayerEntity.class, this.mob.getShape().grown(var1, 4.0, var1), this.targetFilter);
        Collections.sort(var3, this.comparator);
        if (var3.isEmpty()) {
            return false;
        }

        this.pendingTarget = (PlayerEntity)var3.get(0);
        return true;
    }

    @Override
    public void start() {
        this.creepySoundTimer = 5;
        this.targetFarAwayTicks = 0;
    }

    @Override
    public void stop() {
        this.pendingTarget = null;
        this.enderman.setAngry(false);
        EntityAttributeInstance var1 = this.enderman.getAttribute(EntityAttributes.MOVEMENT_SPEED);
        var1.removeModifier(EndermanEntity.m_00313089());
        super.stop();
    }

    @Override
    public boolean shouldContinue() {
        if (this.pendingTarget != null) {
            if (!EndermanEntity.m_48883391(this.enderman, this.pendingTarget)) {
                return false;
            }

            EndermanEntity.m_88487571(this.enderman, true);
            this.enderman.lookAt(this.pendingTarget, 10.0F, 10.0F);
            return true;
        } else {
            return super.shouldContinue();
        }
    }

    @Override
    public void tick() {
        if (this.pendingTarget != null) {
            if (--this.creepySoundTimer <= 0) {
                this.target = this.pendingTarget;
                this.pendingTarget = null;
                super.start();
                this.enderman.playSound("mob.endermen.stare", 1.0F, 1.0F);
                this.enderman.setAngry(true);
                EntityAttributeInstance var1 = this.enderman.getAttribute(EntityAttributes.MOVEMENT_SPEED);
                var1.addModifier(EndermanEntity.m_00313089());
            }
        } else {
            if (this.target != null) {
                if (this.target instanceof PlayerEntity && EndermanEntity.m_48883391(this.enderman, (PlayerEntity)this.target)) {
                    if (this.target.squaredDistanceTo(this.enderman) < 16.0) {
                        this.enderman.teleport();
                    }

                    this.targetFarAwayTicks = 0;
                } else if (this.target.squaredDistanceTo(this.enderman) > 256.0 && this.targetFarAwayTicks++ >= 30 && this.enderman.teleportTo(this.target)) {
                    this.targetFarAwayTicks = 0;
                }
            }

            super.tick();
        }
    }
}

