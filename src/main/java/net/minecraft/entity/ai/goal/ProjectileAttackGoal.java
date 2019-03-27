package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.RangedAttackMob;
import net.minecraft.util.math.MathHelper;

public class ProjectileAttackGoal extends Goal {
    private final MobEntity mob;
    private final RangedAttackMob rangedAttackMob;
    private LivingEntity target;
    private int ticksUntilNextAttack = -1;
    private final double speed;
    private int seenTargetTicks;
    private final int minCooldown;
    private final int maxCooldown;
    private final float attackRange;
    private final float squaredAttackRange;

    public ProjectileAttackGoal(RangedAttackMob rangedAttackMob, double d, int i, float f) {
        this(rangedAttackMob, d, i, i, f);
    }

    public ProjectileAttackGoal(RangedAttackMob rangedAttackMob, double d, int i, int j, float f) {
        if (!(rangedAttackMob instanceof LivingEntity)) {
            throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
        }

        this.rangedAttackMob = rangedAttackMob;
        this.mob = (MobEntity)rangedAttackMob;
        this.speed = d;
        this.minCooldown = i;
        this.maxCooldown = j;
        this.attackRange = f;
        this.squaredAttackRange = f * f;
        this.setControls(EnumSet.of(Goal.C_6614172.f_0740888, Goal.C_6614172.f_7007310));
    }

    @Override
    public boolean canStart() {
        LivingEntity livingEntity = this.mob.getAttackTarget();
        if (livingEntity != null && livingEntity.isAlive()) {
            this.target = livingEntity;
            return true;
        } else {
            return false;
        }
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
        double d = this.mob.squaredDistanceTo(this.target.x, this.target.getShape().minY, this.target.z);
        boolean bl = this.mob.getMobVisibilityCache().canSee(this.target);
        if (bl) {
            this.seenTargetTicks++;
        } else {
            this.seenTargetTicks = 0;
        }

        if (!(d > this.squaredAttackRange) && this.seenTargetTicks >= 5) {
            this.mob.getNavigation().stop();
        } else {
            this.mob.getNavigation().moveTo(this.target, this.speed);
        }

        this.mob.getLookControl().setLookatValues(this.target, 30.0F, 30.0F);
        if (--this.ticksUntilNextAttack == 0) {
            if (!bl) {
                return;
            }

            float f = MathHelper.sqrt(d) / this.attackRange;
            float g = f;
            g = MathHelper.clamp(g, 0.1F, 1.0F);
            this.rangedAttackMob.doRangedAttack(this.target, g);
            this.ticksUntilNextAttack = MathHelper.floor(f * (this.maxCooldown - this.minCooldown) + this.minCooldown);
        } else if (this.ticksUntilNextAttack < 0) {
            float h = MathHelper.sqrt(d) / this.attackRange;
            this.ticksUntilNextAttack = MathHelper.floor(h * (this.maxCooldown - this.minCooldown) + this.minCooldown);
        }
    }
}

