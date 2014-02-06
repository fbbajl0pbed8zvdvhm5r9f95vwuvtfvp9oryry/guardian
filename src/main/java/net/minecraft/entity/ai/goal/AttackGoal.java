package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.world.World;

public class AttackGoal extends Goal {
    World world;
    MobEntity mob;
    LivingEntity target;
    int cooldown;

    public AttackGoal(MobEntity var1) {
        this.mob = var1;
        this.world = var1.world;
        this.setControls(3);
    }

    @Override
    public boolean canStart() {
        LivingEntity var1 = this.mob.getAttackTarget();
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
            return this.mob.squaredDistanceTo(this.target) > 225.0 ? false : !this.mob.getNavigation().isDone() || this.canStart();
        }
    }

    @Override
    public void stop() {
        this.target = null;
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        this.mob.getLookControl().setLookatValues(this.target, 30.0F, 30.0F);
        double var1 = this.mob.width * 2.0F * (this.mob.width * 2.0F);
        double var3 = this.mob.squaredDistanceTo(this.target.x, this.target.getShape().minY, this.target.z);
        double var5 = 0.8;
        if (var3 > var1 && var3 < 16.0) {
            var5 = 1.33;
        } else if (var3 < 225.0) {
            var5 = 0.6;
        }

        this.mob.getNavigation().moveTo(this.target, var5);
        this.cooldown = Math.max(this.cooldown - 1, 0);
        if (!(var3 > var1)) {
            if (this.cooldown <= 0) {
                this.cooldown = 20;
                this.mob.tryDamage(this.target);
            }
        }
    }
}

