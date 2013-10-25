package net.minecraft.entity.ai.goal;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.Tameable;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.StringUtils;

public abstract class TrackTargetGoal extends Goal {
    protected PathAwareEntity mob;
    protected boolean checkVisibility;
    private boolean checkNavigable;
    private int canNavigateFlag;
    private int checkCanNavigateCooldown;
    private int timeWithoutVisibility;

    public TrackTargetGoal(PathAwareEntity var1, boolean var2) {
        this(var1, var2, false);
    }

    public TrackTargetGoal(PathAwareEntity var1, boolean var2, boolean var3) {
        this.mob = var1;
        this.checkVisibility = var2;
        this.checkNavigable = var3;
    }

    @Override
    public boolean shouldContinue() {
        LivingEntity var1 = this.mob.getTarget();
        if (var1 == null) {
            return false;
        }

        if (!var1.isAlive()) {
            return false;
        }

        double var2 = this.getFollowRange();
        if (this.mob.squaredDistanceTo(var1) > var2 * var2) {
            return false;
        }

        if (this.checkVisibility) {
            if (this.mob.getVisibilityCache().canSee(var1)) {
                this.timeWithoutVisibility = 0;
            } else if (++this.timeWithoutVisibility > 60) {
                return false;
            }
        }

        return !(var1 instanceof ServerPlayerEntity) || !((ServerPlayerEntity)var1).interactionManager.isCreative();
    }

    protected double getFollowRange() {
        EntityAttributeInstance var1 = this.mob.initializeAttribute(EntityAttributes.GENERIC_FOLLOW_RANGE);
        return var1 == null ? 16.0 : var1.getValue();
    }

    @Override
    public void start() {
        this.canNavigateFlag = 0;
        this.checkCanNavigateCooldown = 0;
        this.timeWithoutVisibility = 0;
    }

    @Override
    public void stop() {
        this.mob.setTarget(null);
    }

    protected boolean canTrack(LivingEntity var1, boolean var2) {
        if (var1 == null) {
            return false;
        }

        if (var1 == this.mob) {
            return false;
        }

        if (!var1.isAlive()) {
            return false;
        }

        if (!this.mob.canAttackEntity(var1.getClass())) {
            return false;
        }

        if (this.mob instanceof Tameable && StringUtils.isNotEmpty(((Tameable)this.mob).getOwnerId())) {
            if (var1 instanceof Tameable && ((Tameable)this.mob).getOwnerId().equals(((Tameable)var1).getOwnerId())) {
                return false;
            }

            if (var1 == ((Tameable)this.mob).getOwner()) {
                return false;
            }
        } else if (var1 instanceof PlayerEntity && !var2 && ((PlayerEntity)var1).abilities.invulnerable) {
            return false;
        }

        if (!this.mob.method_6168(MathHelper.floor(var1.x), MathHelper.floor(var1.y), MathHelper.floor(var1.z))) {
            return false;
        }

        if (this.checkVisibility && !this.mob.getVisibilityCache().canSee(var1)) {
            return false;
        }

        if (this.checkNavigable) {
            if (--this.checkCanNavigateCooldown <= 0) {
                this.canNavigateFlag = 0;
            }

            if (this.canNavigateFlag == 0) {
                this.canNavigateFlag = this.canNavigateToEntity(var1) ? 1 : 2;
            }

            if (this.canNavigateFlag == 2) {
                return false;
            }
        }

        return true;
    }

    private boolean canNavigateToEntity(LivingEntity var1) {
        this.checkCanNavigateCooldown = 10 + this.mob.getRandom().nextInt(5);
        Path var2 = this.mob.getNavigation().findPathTo(var1);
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

