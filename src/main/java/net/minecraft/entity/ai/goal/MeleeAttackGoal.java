package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class MeleeAttackGoal extends Goal {
    World world;
    protected PathFinderMobEntity entity;
    int attackCooldown;
    double speed;
    boolean pauseWhenMobIdle;
    Path path;
    Class targetType;
    private int updateCountdownTicks;
    private double targetX;
    private double targetY;
    private double targetZ;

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

        if (!var1.isAlive()) {
            return false;
        }

        if (this.targetType != null && !this.targetType.isAssignableFrom(var1.getClass())) {
            return false;
        }

        this.path = this.entity.getNavigation().findPath(var1);
        return this.path != null;
    }

    @Override
    public boolean shouldContinue() {
        LivingEntity var1 = this.entity.getAttackTarget();
        if (var1 == null) {
            return false;
        } else if (!var1.isAlive()) {
            return false;
        } else {
            return !this.pauseWhenMobIdle ? !this.entity.getNavigation().isDone() : this.entity.isValidGoalTarget(new BlockPos(var1));
        }
    }

    @Override
    public void start() {
        this.entity.getNavigation().moveAlong(this.path, this.speed);
        this.updateCountdownTicks = 0;
    }

    @Override
    public void stop() {
        this.entity.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity var1 = this.entity.getAttackTarget();
        this.entity.getLookControl().setLookatValues(var1, 30.0F, 30.0F);
        double var2 = this.entity.squaredDistanceTo(var1.x, var1.getShape().minY, var1.z);
        double var4 = this.getReach(var1);
        this.updateCountdownTicks--;
        if ((this.pauseWhenMobIdle || this.entity.getMobVisibilityCache().canSee(var1))
            && this.updateCountdownTicks <= 0
            && (
                this.targetX == 0.0 && this.targetY == 0.0 && this.targetZ == 0.0
                    || var1.squaredDistanceTo(this.targetX, this.targetY, this.targetZ) >= 1.0
                    || this.entity.getRandom().nextFloat() < 0.05F
            )) {
            this.targetX = var1.x;
            this.targetY = var1.getShape().minY;
            this.targetZ = var1.z;
            this.updateCountdownTicks = 4 + this.entity.getRandom().nextInt(7);
            if (var2 > 1024.0) {
                this.updateCountdownTicks += 10;
            } else if (var2 > 256.0) {
                this.updateCountdownTicks += 5;
            }

            if (!this.entity.getNavigation().moveTo(var1, this.speed)) {
                this.updateCountdownTicks += 15;
            }
        }

        this.attackCooldown = Math.max(this.attackCooldown - 1, 0);
        if (var2 <= var4 && this.attackCooldown <= 20) {
            this.attackCooldown = 20;
            if (this.entity.getDisplayItemInHand() != null) {
                this.entity.swingArm();
            }

            this.entity.tryDamage(var1);
        }
    }

    protected double getReach(LivingEntity var1) {
        return this.entity.width * 2.0F * (this.entity.width * 2.0F) + var1.width;
    }
}

