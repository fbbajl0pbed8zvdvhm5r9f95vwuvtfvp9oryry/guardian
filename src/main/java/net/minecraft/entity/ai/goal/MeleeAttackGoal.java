package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class MeleeAttackGoal extends Goal {
    World world;
    MobEntity field_3532;
    MobEntity field_3533;
    int field_3534 = 0;
    float field_3535;
    boolean pauseWhenMobIdle;
    Path path;
    Class targetClass;
    private int updateCountdownTicks;

    public MeleeAttackGoal(MobEntity var1, Class var2, float var3, boolean var4) {
        this(var1, var3, var4);
        this.targetClass = var2;
    }

    public MeleeAttackGoal(MobEntity var1, float var2, boolean var3) {
        this.field_3532 = var1;
        this.world = var1.world;
        this.field_3535 = var2;
        this.pauseWhenMobIdle = var3;
        this.setCategoryBits(3);
    }

    @Override
    public boolean canStart() {
        MobEntity var1 = this.field_3532.method_2623();
        if (var1 == null) {
            return false;
        }

        if (this.targetClass != null && !this.targetClass.isAssignableFrom(var1.getClass())) {
            return false;
        }

        this.field_3533 = var1;
        this.path = this.field_3532.getNavigation().method_2778(this.field_3533);
        return this.path != null;
    }

    @Override
    public boolean shouldContinue() {
        MobEntity var1 = this.field_3532.method_2623();
        if (var1 == null) {
            return false;
        } else if (!this.field_3533.isAlive()) {
            return false;
        } else {
            return !this.pauseWhenMobIdle
                ? !this.field_3532.getNavigation().isIdle()
                : this.field_3532.method_2652(MathHelper.floor(this.field_3533.x), MathHelper.floor(this.field_3533.y), MathHelper.floor(this.field_3533.z));
        }
    }

    @Override
    public void start() {
        this.field_3532.getNavigation().method_2776(this.path, this.field_3535);
        this.updateCountdownTicks = 0;
    }

    @Override
    public void stop() {
        this.field_3533 = null;
        this.field_3532.getNavigation().stop();
    }

    @Override
    public void tick() {
        this.field_3532.getLookControl().lookAt(this.field_3533, 30.0F, 30.0F);
        if ((this.pauseWhenMobIdle || this.field_3532.getVisibilityCache().canSee(this.field_3533)) && --this.updateCountdownTicks <= 0) {
            this.updateCountdownTicks = 4 + this.field_3532.method_2618().nextInt(7);
            this.field_3532.getNavigation().method_2779(this.field_3533, this.field_3535);
        }

        this.field_3534 = Math.max(this.field_3534 - 1, 0);
        double var1 = this.field_3532.width * 2.0F * (this.field_3532.width * 2.0F);
        if (!(this.field_3532.squaredDistanceTo(this.field_3533.x, this.field_3533.boundingBox.minY, this.field_3533.z) > var1)) {
            if (this.field_3534 <= 0) {
                this.field_3534 = 20;
                if (this.field_3532.method_2640() != null) {
                    this.field_3532.method_3207();
                }

                this.field_3532.method_2671(this.field_3533);
            }
        }
    }
}

