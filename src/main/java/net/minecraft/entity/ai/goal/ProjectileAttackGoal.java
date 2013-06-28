package net.minecraft.entity.ai.goal;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

public class ProjectileAttackGoal extends Goal {
    private final MobEntity entity;
    private final RangedAttackMob rangedAttackMob;
    private LivingEntity target;
    private int updateCountdownTicks = -1;
    private double mobSpeed;
    private int seenTargetTicks;
    private int minIntervalTicks;
    private int maxIntervalTicks;
    private float maxShootRange;
    private float squaredMaxShootRange;

    public ProjectileAttackGoal(RangedAttackMob var1, double var2, int var4, float var5) {
        this(var1, var2, var4, var4, var5);
    }

    public ProjectileAttackGoal(RangedAttackMob var1, double var2, int var4, int var5, float var6) {
        if (!(var1 instanceof LivingEntity)) {
            throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
        }

        this.rangedAttackMob = var1;
        this.entity = (MobEntity)var1;
        this.mobSpeed = var2;
        this.minIntervalTicks = var4;
        this.maxIntervalTicks = var5;
        this.maxShootRange = var6;
        this.squaredMaxShootRange = var6 * var6;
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
        return this.canStart() || !this.entity.getNavigation().isIdle();
    }

    @Override
    public void stop() {
        this.target = null;
        this.seenTargetTicks = 0;
        this.updateCountdownTicks = -1;
    }

    @Override
    public void tick() {
        double var1 = this.entity.squaredDistanceTo(this.target.x, this.target.boundingBox.minY, this.target.z);
        boolean var3 = this.entity.getVisibilityCache().canSee(this.target);
        if (var3) {
            this.seenTargetTicks++;
        } else {
            this.seenTargetTicks = 0;
        }

        if (!(var1 > this.squaredMaxShootRange) && this.seenTargetTicks >= 20) {
            this.entity.getNavigation().stop();
        } else {
            this.entity.getNavigation().startMovingTo(this.target, this.mobSpeed);
        }

        this.entity.getLookControl().lookAt(this.target, 30.0F, 30.0F);
        if (--this.updateCountdownTicks == 0) {
            if (var1 > this.squaredMaxShootRange || !var3) {
                return;
            }

            float var4 = MathHelper.sqrt(var1) / this.maxShootRange;
            float var5 = var4;
            if (var5 < 0.1F) {
                var5 = 0.1F;
            }

            if (var5 > 1.0F) {
                var5 = 1.0F;
            }

            this.rangedAttackMob.rangedAttack(this.target, var5);
            this.updateCountdownTicks = MathHelper.floor(var4 * (this.maxIntervalTicks - this.minIntervalTicks) + this.minIntervalTicks);
        } else if (this.updateCountdownTicks < 0) {
            float var6 = MathHelper.sqrt(var1) / this.maxShootRange;
            this.updateCountdownTicks = MathHelper.floor(var6 * (this.maxIntervalTicks - this.minIntervalTicks) + this.minIntervalTicks);
        }
    }
}

