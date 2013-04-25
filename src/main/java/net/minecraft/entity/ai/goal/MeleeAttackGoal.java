package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class MeleeAttackGoal extends Goal {
    World world;
    PathFinderMobEntity entity;
    LivingEntity target;
    int attackCooldown = 0;
    double speed;
    boolean pauseWhenMobIdle;
    Path path;
    Class targetType;
    private int updateCountdownTicks;

    public MeleeAttackGoal(PathFinderMobEntity var1, Class var2, double var3, boolean var5) {
        this(var1, var3, var5);
        this.targetType = var2;
    }

    public MeleeAttackGoal(PathFinderMobEntity var1, double var2, boolean var4) {
        this.entity = var1;
        this.world = var1.world;
        this.speed = var2;
        this.pauseWhenMobIdle = var4;
        this.setControls(3);
    }

    @Override
    public boolean canStart() {
        LivingEntity var1 = this.entity.getAttackTarget();
        if (var1 == null) {
            return false;
        }

        if (this.targetType != null && !this.targetType.isAssignableFrom(var1.getClass())) {
            return false;
        }

        this.target = var1;
        this.path = this.entity.getNavigation().findPath(this.target);
        return this.path != null;
    }

    @Override
    public boolean shouldContinue() {
        LivingEntity var1 = this.entity.getAttackTarget();
        if (var1 == null) {
            return false;
        } else if (!this.target.isAlive()) {
            return false;
        } else {
            return !this.pauseWhenMobIdle
                ? !this.entity.getNavigation().isDone()
                : this.entity.isValidGoalTarget(MathHelper.floor(this.target.x), MathHelper.floor(this.target.y), MathHelper.floor(this.target.z));
        }
    }

    @Override
    public void start() {
        this.entity.getNavigation().moveAlong(this.path, this.speed);
        this.updateCountdownTicks = 0;
    }

    @Override
    public void stop() {
        this.target = null;
        this.entity.getNavigation().stop();
    }

    @Override
    public void tick() {
        this.entity.getLookControl().setLookatValues(this.target, 30.0F, 30.0F);
        if ((this.pauseWhenMobIdle || this.entity.getMobVisibilityCache().canSee(this.target)) && --this.updateCountdownTicks <= 0) {
            this.updateCountdownTicks = 4 + this.entity.getRandom().nextInt(7);
            this.entity.getNavigation().moveTo(this.target, this.speed);
        }

        this.attackCooldown = Math.max(this.attackCooldown - 1, 0);
        double var1 = this.entity.width * 2.0F * (this.entity.width * 2.0F);
        if (!(this.entity.squaredDistanceTo(this.target.x, this.target.shape.minY, this.target.z) > var1)) {
            if (this.attackCooldown <= 0) {
                this.attackCooldown = 20;
                if (this.entity.getDisplayItemInHand() != null) {
                    this.entity.swingArm();
                }

                this.entity.tryDamage(this.target);
            }
        }
    }
}

