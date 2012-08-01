package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public abstract class TrackTargetGoal extends Goal {
    protected MobEntity field_3640;
    protected float field_3641;
    protected boolean checkVisibility;
    private boolean checkNavigable;
    private int canNavigateFlag = 0;
    private int checkCanNavigateCooldown = 0;
    private int timeWithoutVisibility = 0;

    public TrackTargetGoal(MobEntity var1, float var2, boolean var3) {
        this(var1, var2, var3, false);
    }

    public TrackTargetGoal(MobEntity var1, float var2, boolean var3, boolean var4) {
        this.field_3640 = var1;
        this.field_3641 = var2;
        this.checkVisibility = var3;
        this.checkNavigable = var4;
    }

    @Override
    public boolean shouldContinue() {
        MobEntity var1 = this.field_3640.method_2623();
        if (var1 == null) {
            return false;
        }

        if (!var1.isAlive()) {
            return false;
        }

        if (this.field_3640.squaredDistanceTo(var1) > this.field_3641 * this.field_3641) {
            return false;
        }

        if (this.checkVisibility) {
            if (this.field_3640.getVisibilityCache().canSee(var1)) {
                this.timeWithoutVisibility = 0;
            } else if (++this.timeWithoutVisibility > 60) {
                return false;
            }
        }

        return true;
    }

    @Override
    public void start() {
        this.canNavigateFlag = 0;
        this.checkCanNavigateCooldown = 0;
        this.timeWithoutVisibility = 0;
    }

    @Override
    public void stop() {
        this.field_3640.method_2629(null);
    }

    protected boolean method_2770(MobEntity var1, boolean var2) {
        if (var1 == null) {
            return false;
        }

        if (var1 == this.field_3640) {
            return false;
        }

        if (!var1.isAlive()) {
            return false;
        }

        if (!(var1.boundingBox.maxY <= this.field_3640.boundingBox.minY) && !(var1.boundingBox.minY >= this.field_3640.boundingBox.maxY)) {
            if (!this.field_3640.canAttackEntity(var1.getClass())) {
                return false;
            }

            if (this.field_3640 instanceof TameableEntity && ((TameableEntity)this.field_3640).isTamed()) {
                if (var1 instanceof TameableEntity && ((TameableEntity)var1).isTamed()) {
                    return false;
                }

                if (var1 == ((TameableEntity)this.field_3640).method_2720()) {
                    return false;
                }
            } else if (var1 instanceof PlayerEntity && !var2 && ((PlayerEntity)var1).abilities.invulnerable) {
                return false;
            }

            if (!this.field_3640.method_2652(MathHelper.floor(var1.x), MathHelper.floor(var1.y), MathHelper.floor(var1.z))) {
                return false;
            }

            if (this.checkVisibility && !this.field_3640.getVisibilityCache().canSee(var1)) {
                return false;
            }

            if (this.checkNavigable) {
                if (--this.checkCanNavigateCooldown <= 0) {
                    this.canNavigateFlag = 0;
                }

                if (this.canNavigateFlag == 0) {
                    this.canNavigateFlag = this.method_2769(var1) ? 1 : 2;
                }

                if (this.canNavigateFlag == 2) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private boolean method_2769(MobEntity var1) {
        this.checkCanNavigateCooldown = 10 + this.field_3640.method_2618().nextInt(5);
        Path var2 = this.field_3640.getNavigation().method_2778(var1);
        if (var2 == null) {
            return false;
        }

        PathNode var3 = var2.getEnd();
        if (var3 == null) {
            return false;
        }

        int var4 = var3.posX - MathHelper.floor(var1.x);
        int var5 = var3.posZ - MathHelper.floor(var1.z);
        return var4 * var4 + var5 * var5 <= 2.25;
    }
}

