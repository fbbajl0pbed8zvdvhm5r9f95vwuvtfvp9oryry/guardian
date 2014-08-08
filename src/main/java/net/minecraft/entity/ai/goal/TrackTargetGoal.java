package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.Tameable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.StringUtils;

public abstract class TrackTargetGoal extends Goal {
    protected PathFinderMobEntity mob;
    protected boolean checkVisibility;
    private boolean checkCanNavigate;
    private int canNavigateFlag;
    private int checkCanNavigateCooldown;
    private int timeWithoutVisibility;

    public TrackTargetGoal(PathFinderMobEntity var1, boolean var2) {
        this(var1, var2, false);
    }

    public TrackTargetGoal(PathFinderMobEntity var1, boolean var2, boolean var3) {
        this.mob = var1;
        this.checkVisibility = var2;
        this.checkCanNavigate = var3;
    }

    @Override
    public boolean shouldContinue() {
        LivingEntity var1 = this.mob.getAttackTarget();
        if (var1 == null) {
            return false;
        }

        if (!var1.isAlive()) {
            return false;
        }

        AbstractTeam var2 = this.mob.getScoreboardTeam();
        AbstractTeam var3 = var1.getScoreboardTeam();
        if (var2 != null && var3 == var2 && !var2.allowFriendlyFire()) {
            return false;
        }

        double var4 = this.getFollowRange();
        if (this.mob.squaredDistanceTo(var1) > var4 * var4) {
            return false;
        }

        if (this.checkVisibility) {
            if (this.mob.getMobVisibilityCache().canSee(var1)) {
                this.timeWithoutVisibility = 0;
            } else if (++this.timeWithoutVisibility > 60) {
                return false;
            }
        }

        return !(var1 instanceof PlayerEntity) || !((PlayerEntity)var1).abilities.invulnerable;
    }

    protected double getFollowRange() {
        EntityAttributeInstance var1 = this.mob.getAttribute(EntityAttributes.FOLLOW_RANGE);
        return var1 == null ? 16.0 : var1.get();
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

    public static boolean isTarget(MobEntity var0, LivingEntity var1, boolean var2, boolean var3) {
        if (var1 == null) {
            return false;
        }

        if (var1 == var0) {
            return false;
        }

        if (!var1.isAlive()) {
            return false;
        }

        if (!var0.canAttack(var1.getClass())) {
            return false;
        }

        AbstractTeam var4 = var0.getScoreboardTeam();
        AbstractTeam var5 = var1.getScoreboardTeam();
        if (var4 != null && var5 == var4 && !var4.allowFriendlyFire()) {
            return false;
        }

        if (var0 instanceof Tameable && StringUtils.isNotEmpty(((Tameable)var0).getOwnerName())) {
            if (var1 instanceof Tameable && ((Tameable)var0).getOwnerName().equals(((Tameable)var1).getOwnerName())) {
                return false;
            }

            if (var1 == ((Tameable)var0).getOwner()) {
                return false;
            }
        } else if (var1 instanceof PlayerEntity && !var2 && ((PlayerEntity)var1).abilities.invulnerable) {
            return false;
        }

        return !var3 || var0.getMobVisibilityCache().canSee(var1);
    }

    protected boolean canTarget(LivingEntity var1, boolean var2) {
        if (!isTarget(this.mob, var1, var2, this.checkVisibility)) {
            return false;
        }

        if (!this.mob.isValidGoalTarget(new BlockPos(var1))) {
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
    }

    private boolean canNavigateToTarget(LivingEntity var1) {
        this.checkCanNavigateCooldown = 10 + this.mob.getRandom().nextInt(5);
        Path var2 = this.mob.getNavigation().findPath(var1);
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

