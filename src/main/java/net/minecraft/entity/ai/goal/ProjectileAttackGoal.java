package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.RangedAttackMob;
import net.minecraft.util.math.MathHelper;

public class ProjectileAttackGoal extends Goal {
    private final MobEntity mob;
    private final RangedAttackMob rangedAttackMob;
    private LivingEntity target;
    private int ticksUntilNextAttack = -1;
    private double speed;
    private int seenTargetTicks;
    private int minCooldown;
    private int maxCooldown;
    private float attackRange;
    private float squaredAttackRange;

    public ProjectileAttackGoal(RangedAttackMob var1, double var2, int var4, float var5) {
        this(var1, var2, var4, var4, var5);
    }

    public ProjectileAttackGoal(RangedAttackMob var1, double var2, int var4, int var5, float var6) {
        if (!(var1 instanceof LivingEntity)) {
            throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
        }

        this.rangedAttackMob = var1;
        this.mob = (MobEntity)var1;
        this.speed = var2;
        this.minCooldown = var4;
        this.maxCooldown = var5;
        this.attackRange = var6;
        this.squaredAttackRange = var6 * var6;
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
        return this.canStart() || !this.mob.getNavigation().isDone();
    }

    @Override
    public void stop() {
        this.target = null;
        this.seenTargetTicks = 0;
        this.ticksUntilNextAttack = -1;
    }

    @Override
    public void tick() {
        double var1 = this.mob.squaredDistanceTo(this.target.x, this.target.getShape().minY, this.target.z);
        boolean var3 = this.mob.getMobVisibilityCache().canSee(this.target);
        if (var3) {
            this.seenTargetTicks++;
        } else {
            this.seenTargetTicks = 0;
        }

        if (!(var1 > this.squaredAttackRange) && this.seenTargetTicks >= 20) {
            this.mob.getNavigation().stop();
        } else {
            this.mob.getNavigation().moveTo(this.target, this.speed);
        }

        this.mob.getLookControl().setLookatValues(this.target, 30.0F, 30.0F);
        if (--this.ticksUntilNextAttack == 0) {
            if (var1 > this.squaredAttackRange || !var3) {
                return;
            }

            float var4 = MathHelper.sqrt(var1) / this.attackRange;
            float var5 = var4;
            if (var5 < 0.1F) {
                var5 = 0.1F;
            }

            if (var5 > 1.0F) {
                var5 = 1.0F;
            }

            this.rangedAttackMob.doRangedAttack(this.target, var5);
            this.ticksUntilNextAttack = MathHelper.floor(var4 * (this.maxCooldown - this.minCooldown) + this.minCooldown);
        } else if (this.ticksUntilNextAttack < 0) {
            float var6 = MathHelper.sqrt(var1) / this.attackRange;
            this.ticksUntilNextAttack = MathHelper.floor(var6 * (this.maxCooldown - this.minCooldown) + this.minCooldown);
        }
    }
}

