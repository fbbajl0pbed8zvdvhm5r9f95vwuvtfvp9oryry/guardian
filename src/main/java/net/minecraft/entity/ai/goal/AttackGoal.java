package net.minecraft.entity.ai.goal;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.world.World;

public class AttackGoal extends Goal {
    World world;
    MobEntity entity;
    LivingEntity target;
    int cooldown;

    public AttackGoal(MobEntity var1) {
        this.entity = var1;
        this.world = var1.world;
        this.setCategoryBits(3);
    }

    @Override
    public boolean canStart() {
        LivingEntity var1 = this.entity.getTarget();
        if (var1 == null) {
            return false;
        }

        this.target = var1;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        if (!this.target.isAlive()) {
            return false;
        } else {
            return this.entity.squaredDistanceTo(this.target) > 225.0 ? false : !this.entity.getNavigation().isIdle() || this.canStart();
        }
    }

    @Override
    public void stop() {
        this.target = null;
        this.entity.getNavigation().stop();
    }

    @Override
    public void tick() {
        this.entity.getLookControl().lookAt(this.target, 30.0F, 30.0F);
        double var1 = this.entity.width * 2.0F * (this.entity.width * 2.0F);
        double var3 = this.entity.squaredDistanceTo(this.target.x, this.target.getBoundingBox().minY, this.target.z);
        double var5 = 0.8;
        if (var3 > var1 && var3 < 16.0) {
            var5 = 1.33;
        } else if (var3 < 225.0) {
            var5 = 0.6;
        }

        this.entity.getNavigation().startMovingTo(this.target, var5);
        this.cooldown = Math.max(this.cooldown - 1, 0);
        if (!(var3 > var1)) {
            if (this.cooldown <= 0) {
                this.cooldown = 20;
                this.entity.tryAttack(this.target);
            }
        }
    }
}

