package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

public class ProjectileAttackGoal extends Goal {
    private final MobEntity entity;
    private final RangedAttackMob rangedAttackMob;
    private MobEntity field_3448;
    private int updateCountdownTicks = -1;
    private float field_3450;
    private int seenTargetTicks = 0;
    private int minIntervalTicks;
    private int maxIntervalTicks;
    private float maxShootRange;
    private float squaredMaxShootRange;

    public ProjectileAttackGoal(RangedAttackMob var1, float var2, int var3, float var4) {
        this(var1, var2, var3, var3, var4);
    }

    public ProjectileAttackGoal(RangedAttackMob var1, float var2, int var3, int var4, float var5) {
        if (!(var1 instanceof MobEntity)) {
            throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
        }

        this.rangedAttackMob = var1;
        this.entity = (MobEntity)var1;
        this.field_3450 = var2;
        this.minIntervalTicks = var3;
        this.maxIntervalTicks = var4;
        this.maxShootRange = var5;
        this.squaredMaxShootRange = var5 * var5;
        this.setCategoryBits(3);
    }

    @Override
    public boolean canStart() {
        MobEntity var1 = this.entity.method_2623();
        if (var1 == null) {
            return false;
        }

        this.field_3448 = var1;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return this.canStart() || !this.entity.getNavigation().isIdle();
    }

    @Override
    public void stop() {
        this.field_3448 = null;
        this.seenTargetTicks = 0;
        this.updateCountdownTicks = -1;
    }

    @Override
    public void tick() {
        double var1 = this.entity.squaredDistanceTo(this.field_3448.x, this.field_3448.boundingBox.minY, this.field_3448.z);
        boolean var3 = this.entity.getVisibilityCache().canSee(this.field_3448);
        if (var3) {
            this.seenTargetTicks++;
        } else {
            this.seenTargetTicks = 0;
        }

        if (!(var1 > this.squaredMaxShootRange) && this.seenTargetTicks >= 20) {
            this.entity.getNavigation().stop();
        } else {
            this.entity.getNavigation().method_2779(this.field_3448, this.field_3450);
        }

        this.entity.getLookControl().lookAt(this.field_3448, 30.0F, 30.0F);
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

            this.rangedAttackMob.method_4552(this.field_3448, var5);
            this.updateCountdownTicks = MathHelper.floor(var4 * (this.maxIntervalTicks - this.minIntervalTicks) + this.minIntervalTicks);
        } else if (this.updateCountdownTicks < 0) {
            float var6 = MathHelper.sqrt(var1) / this.maxShootRange;
            this.updateCountdownTicks = MathHelper.floor(var6 * (this.maxIntervalTicks - this.minIntervalTicks) + this.minIntervalTicks);
        }
    }
}

