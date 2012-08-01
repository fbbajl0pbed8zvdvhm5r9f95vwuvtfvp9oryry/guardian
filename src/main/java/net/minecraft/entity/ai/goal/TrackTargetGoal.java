package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public abstract class TrackTargetGoal extends Goal {
    protected MobEntity mob;
    protected float range;
    protected boolean checkVisibility;
    private boolean checkCanNavigate;
    private int canNavigateFlag = 0;
    private int checkCanNavigateCooldown = 0;
    private int timeWithoutVisibility = 0;

    public TrackTargetGoal(MobEntity var1, float var2, boolean var3) {
        this(var1, var2, var3, false);
    }

    public TrackTargetGoal(MobEntity var1, float var2, boolean var3, boolean var4) {
        this.mob = var1;
        this.range = var2;
        this.checkVisibility = var3;
        this.checkCanNavigate = var4;
    }

    @Override
    public boolean shouldContinue() {
        MobEntity var1 = this.mob.getAttackTarget();
        if (var1 == null) {
            return false;
        }

        if (!var1.isAlive()) {
            return false;
        }

        if (this.mob.squaredDistanceTo(var1) > this.range * this.range) {
            return false;
        }

        if (this.checkVisibility) {
            if (this.mob.getVisibilityCache().canSee(var1)) {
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
        this.mob.setAttackTarget(null);
    }

    protected boolean canTarget(MobEntity var1, boolean var2) {
        if (var1 == null) {
            return false;
        }

        if (var1 == this.mob) {
            return false;
        }

        if (!var1.isAlive()) {
            return false;
        }

        if (!(var1.shape.maxY <= this.mob.shape.minY) && !(var1.shape.minY >= this.mob.shape.maxY)) {
            if (!this.mob.canExplode(var1.getClass())) {
                return false;
            }

            if (this.mob instanceof TameableEntity && ((TameableEntity)this.mob).isTamed()) {
                if (var1 instanceof TameableEntity && ((TameableEntity)var1).isTamed()) {
                    return false;
                }

                if (var1 == ((TameableEntity)this.mob).getOwner()) {
                    return false;
                }
            } else if (var1 instanceof PlayerEntity && !var2 && ((PlayerEntity)var1).abilities.invulnerable) {
                return false;
            }

            if (!this.mob.canReachHouse(MathHelper.floor(var1.x), MathHelper.floor(var1.y), MathHelper.floor(var1.z))) {
                return false;
            }

            if (this.checkVisibility && !this.mob.getVisibilityCache().canSee(var1)) {
                return false;
            }

            if (this.checkCanNavigate) {
                if (--this.checkCanNavigateCooldown <= 0) {
                    this.canNavigateFlag = 0;
                }

                if (this.canNavigateFlag == 0) {
                    this.canNavigateFlag = this.canNavigateToTarget(var1) ? 1 : 2;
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

    private boolean canNavigateToTarget(MobEntity var1) {
        this.checkCanNavigateCooldown = 10 + this.mob.getRandom().nextInt(5);
        Path var2 = this.mob.getPathNavigation().findPath(var1);
        if (var2 == null) {
            return false;
        }

        PathNode var3 = var2.getTarget();
        if (var3 == null) {
            return false;
        }

        int var4 = var3.x - MathHelper.floor(var1.x);
        int var5 = var3.z - MathHelper.floor(var1.z);
        return var4 * var4 + var5 * var5 <= 2.25;
    }
}

