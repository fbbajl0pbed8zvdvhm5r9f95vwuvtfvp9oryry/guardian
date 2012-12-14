package net.minecraft.entity.ai.goal;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.monster.RangedAttackMob;

public class ProjectileAttackGoal extends Goal {
    private final MobEntity mob;
    private final RangedAttackMob rangedAttackMob;
    private MobEntity target;
    private int ticksUntilNextAttack = 0;
    private float speed;
    private int seenTargetTicks = 0;
    private int cooldown;
    private float squaredAttackRange;

    public ProjectileAttackGoal(RangedAttackMob var1, float var2, int var3, float var4) {
        if (!(var1 instanceof MobEntity)) {
            throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
        }

        this.rangedAttackMob = var1;
        this.mob = (MobEntity)var1;
        this.speed = var2;
        this.cooldown = var3;
        this.squaredAttackRange = var4 * var4;
        this.ticksUntilNextAttack = var3 / 2;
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
        this.ticksUntilNextAttack = this.cooldown / 2;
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
        this.ticksUntilNextAttack = Math.max(this.ticksUntilNextAttack - 1, 0);
        if (this.ticksUntilNextAttack <= 0) {
            if (!(var1 > this.squaredAttackRange) && var3) {
                this.rangedAttackMob.doRangedAttack(this.target);
                this.ticksUntilNextAttack = this.cooldown;
            }
        }
    }
}

