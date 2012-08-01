package net.minecraft.entity.ai.goal;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.thrown.SnowballEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ProjectileAttackGoal extends Goal {
    World field_3446;
    MobEntity entity;
    MobEntity field_3448;
    int updateCountdownTicks = 0;
    float field_3450;
    int seenTargetTicks = 0;
    int field_3452;
    int maxIntervalTicks;

    public ProjectileAttackGoal(MobEntity var1, float var2, int var3, int var4) {
        this.entity = var1;
        this.field_3446 = var1.world;
        this.field_3450 = var2;
        this.field_3452 = var3;
        this.maxIntervalTicks = var4;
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
    }

    @Override
    public void tick() {
        double var1 = 100.0;
        double var3 = this.entity.squaredDistanceTo(this.field_3448.x, this.field_3448.boundingBox.minY, this.field_3448.z);
        boolean var5 = this.entity.getVisibilityCache().canSee(this.field_3448);
        if (var5) {
            this.seenTargetTicks++;
        } else {
            this.seenTargetTicks = 0;
        }

        if (!(var3 > var1) && this.seenTargetTicks >= 20) {
            this.entity.getNavigation().stop();
        } else {
            this.entity.getNavigation().method_2779(this.field_3448, this.field_3450);
        }

        this.entity.getLookControl().lookAt(this.field_3448, 30.0F, 30.0F);
        this.updateCountdownTicks = Math.max(this.updateCountdownTicks - 1, 0);
        if (this.updateCountdownTicks <= 0) {
            if (!(var3 > var1) && var5) {
                this.method_2735();
                this.updateCountdownTicks = this.maxIntervalTicks;
            }
        }
    }

    private void method_2735() {
        if (this.field_3452 == 1) {
            AbstractArrowEntity var1 = new AbstractArrowEntity(this.field_3446, this.entity, this.field_3448, 1.6F, 12.0F);
            this.field_3446.playSound(this.entity, "random.bow", 1.0F, 1.0F / (this.entity.method_2618().nextFloat() * 0.4F + 0.8F));
            this.field_3446.spawnEntity(var1);
        } else if (this.field_3452 == 2) {
            SnowballEntity var9 = new SnowballEntity(this.field_3446, this.entity);
            double var2 = this.field_3448.x - this.entity.x;
            double var4 = this.field_3448.y + this.field_3448.getEyeHeight() - 1.1F - var9.y;
            double var6 = this.field_3448.z - this.entity.z;
            float var8 = MathHelper.sqrt(var2 * var2 + var6 * var6) * 0.2F;
            var9.method_3233(var2, var4 + var8, var6, 1.6F, 12.0F);
            this.field_3446.playSound(this.entity, "random.bow", 1.0F, 1.0F / (this.entity.method_2618().nextFloat() * 0.4F + 0.8F));
            this.field_3446.spawnEntity(var9);
        }
    }
}

