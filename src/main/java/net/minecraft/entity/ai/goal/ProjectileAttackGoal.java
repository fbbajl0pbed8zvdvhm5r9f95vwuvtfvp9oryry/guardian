package net.minecraft.entity.ai.goal;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.monster.RangedAttackMob;
import net.minecraft.util.math.MathHelper;

public class ProjectileAttackGoal extends Goal {
    private final MobEntity mob;
    private final RangedAttackMob rangedAttackMob;
    private MobEntity target;
    private int ticksUntilNextAttack = -1;
    private float speed;
    private int seenTargetTicks = 0;
    private int minCooldown;
    private int maxCooldown;
    private float attackRange;
    private float squaredAttackRange;

    public ProjectileAttackGoal(RangedAttackMob var1, float var2, int var3, float var4) {
        this(var1, var2, var3, var3, var4);
    }

    public ProjectileAttackGoal(RangedAttackMob var1, float var2, int var3, int var4, float var5) {
        if (!(var1 instanceof MobEntity)) {
            throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
        }

        this.rangedAttackMob = var1;
        this.mob = (MobEntity)var1;
        this.speed = var2;
        this.minCooldown = var3;
        this.maxCooldown = var4;
        this.attackRange = var5;
        this.squaredAttackRange = var5 * var5;
        this.setControls(3);
    }

    @Override
    public boolean canStart() {
        MobEntity var1 = this.mob.getAttackTarget();
        if (var1 == null) {
            return false;
        }

        this.target = var1;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return this.canStart() || !this.mob.getPathNavigation().isDone();
    }

    @Override
    public void stop() {
        this.target = null;
        this.seenTargetTicks = 0;
        this.ticksUntilNextAttack = -1;
    }

    @Override
    public void tick() {
        double var1 = this.mob.squaredDistanceTo(this.target.x, this.target.shape.minY, this.target.z);
        boolean var3 = this.mob.getVisibilityCache().canSee(this.target);
        if (var3) {
            this.seenTargetTicks++;
        } else {
            this.seenTargetTicks = 0;
        }

        if (!(var1 > this.squaredAttackRange) && this.seenTargetTicks >= 20) {
            this.mob.getPathNavigation().stop();
        } else {
            this.mob.getPathNavigation().moveTo(this.target, this.speed);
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

