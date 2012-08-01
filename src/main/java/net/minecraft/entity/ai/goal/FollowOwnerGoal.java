package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class FollowOwnerGoal extends Goal {
    private TameableEntity tameable;
    private MobEntity field_3496;
    World world;
    private float field_3497;
    private EntityNavigation navigation;
    private int updateCountdownTicks;
    float maxDistance;
    float minDistance;
    private boolean field_3500;

    public FollowOwnerGoal(TameableEntity var1, float var2, float var3, float var4) {
        this.tameable = var1;
        this.world = var1.world;
        this.field_3497 = var2;
        this.navigation = var1.getNavigation();
        this.minDistance = var3;
        this.maxDistance = var4;
        this.setCategoryBits(3);
    }

    @Override
    public boolean canStart() {
        MobEntity var1 = this.tameable.method_2720();
        if (var1 == null) {
            return false;
        }

        if (this.tameable.isSitting()) {
            return false;
        }

        if (this.tameable.squaredDistanceTo(var1) < this.minDistance * this.minDistance) {
            return false;
        }

        this.field_3496 = var1;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return !this.navigation.isIdle()
            && this.tameable.squaredDistanceTo(this.field_3496) > this.maxDistance * this.maxDistance
            && !this.tameable.isSitting();
    }

    @Override
    public void start() {
        this.updateCountdownTicks = 0;
        this.field_3500 = this.tameable.getNavigation().method_2771();
        this.tameable.getNavigation().method_2780(false);
    }

    @Override
    public void stop() {
        this.field_3496 = null;
        this.navigation.stop();
        this.tameable.getNavigation().method_2780(this.field_3500);
    }

    @Override
    public void tick() {
        this.tameable.getLookControl().lookAt(this.field_3496, 10.0F, this.tameable.getLookPitchSpeed());
        if (!this.tameable.isSitting()) {
            if (--this.updateCountdownTicks <= 0) {
                this.updateCountdownTicks = 10;
                if (!this.navigation.method_2779(this.field_3496, this.field_3497)) {
                    if (!(this.tameable.squaredDistanceTo(this.field_3496) < 144.0)) {
                        int var1 = MathHelper.floor(this.field_3496.x) - 2;
                        int var2 = MathHelper.floor(this.field_3496.z) - 2;
                        int var3 = MathHelper.floor(this.field_3496.boundingBox.minY);

                        for (int var4 = 0; var4 <= 4; var4++) {
                            for (int var5 = 0; var5 <= 4; var5++) {
                                if ((var4 < 1 || var5 < 1 || var4 > 3 || var5 > 3)
                                    && this.world.isTopSolid(var1 + var4, var3 - 1, var2 + var5)
                                    && !this.world.isBlockSolid(var1 + var4, var3, var2 + var5)
                                    && !this.world.isBlockSolid(var1 + var4, var3 + 1, var2 + var5)) {
                                    this.tameable
                                        .refreshPositionAndAngles(var1 + var4 + 0.5F, var3, var2 + var5 + 0.5F, this.tameable.yaw, this.tameable.pitch);
                                    this.navigation.stop();
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

