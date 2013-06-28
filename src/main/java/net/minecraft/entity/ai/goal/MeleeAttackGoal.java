package net.minecraft.entity.ai.goal;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class MeleeAttackGoal extends Goal {
    World world;
    PathAwareEntity mob;
    int field_3534;
    double speed;
    boolean pauseWhenMobIdle;
    Path path;
    Class targetClass;
    private int updateCountdownTicks;

    public MeleeAttackGoal(PathAwareEntity var1, Class var2, double var3, boolean var5) {
        this(var1, var3, var5);
        this.targetClass = var2;
    }

    public MeleeAttackGoal(PathAwareEntity var1, double var2, boolean var4) {
        this.mob = var1;
        this.world = var1.world;
        this.speed = var2;
        this.pauseWhenMobIdle = var4;
        this.setCategoryBits(3);
    }

    @Override
    public boolean canStart() {
        LivingEntity var1 = this.mob.getTarget();
        if (var1 == null) {
            return false;
        }

        if (!var1.isAlive()) {
            return false;
        }

        if (this.targetClass != null && !this.targetClass.isAssignableFrom(var1.getClass())) {
            return false;
        }

        this.path = this.mob.getNavigation().findPathTo(var1);
        return this.path != null;
    }

    @Override
    public boolean shouldContinue() {
        LivingEntity var1 = this.mob.getTarget();
        if (var1 == null) {
            return false;
        } else if (!var1.isAlive()) {
            return false;
        } else {
            return !this.pauseWhenMobIdle
                ? !this.mob.getNavigation().isIdle()
                : this.mob.method_6168(MathHelper.floor(var1.x), MathHelper.floor(var1.y), MathHelper.floor(var1.z));
        }
    }

    @Override
    public void start() {
        this.mob.getNavigation().startMovingAlong(this.path, this.speed);
        this.updateCountdownTicks = 0;
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity var1 = this.mob.getTarget();
        this.mob.getLookControl().lookAt(var1, 30.0F, 30.0F);
        if ((this.pauseWhenMobIdle || this.mob.getVisibilityCache().canSee(var1)) && --this.updateCountdownTicks <= 0) {
            this.updateCountdownTicks = 4 + this.mob.getRandom().nextInt(7);
            this.mob.getNavigation().startMovingTo(var1, this.speed);
        }

        this.field_3534 = Math.max(this.field_3534 - 1, 0);
        double var2 = this.mob.width * 2.0F * (this.mob.width * 2.0F) + var1.width;
        if (!(this.mob.squaredDistanceTo(var1.x, var1.boundingBox.minY, var1.z) > var2)) {
            if (this.field_3534 <= 0) {
                this.field_3534 = 20;
                if (this.mob.getStackInHand() != null) {
                    this.mob.swingHand();
                }

                this.mob.tryAttack(var1);
            }
        }
    }
}

