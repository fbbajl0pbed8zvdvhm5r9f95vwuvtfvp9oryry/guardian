package net.minecraft.entity.ai.goal;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.Tameable;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.AbstractTeam;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.StringUtils;

public abstract class TrackTargetGoal extends Goal {
    protected final PathAwareEntity mob;
    protected boolean checkVisibility;
    private boolean checkNavigable;
    private int canNavigateFlag;
    private int checkCanNavigateCooldown;
    private int timeWithoutVisibility;

    public TrackTargetGoal(PathAwareEntity pathAwareEntity, boolean bl) {
        this(pathAwareEntity, bl, false);
    }

    public TrackTargetGoal(PathAwareEntity pathAwareEntity, boolean bl, boolean bl2) {
        this.mob = pathAwareEntity;
        this.checkVisibility = bl;
        this.checkNavigable = bl2;
    }

    @Override
    public boolean shouldContinue() {
        LivingEntity livingEntity = this.mob.getTarget();
        if (livingEntity == null) {
            return false;
        }

        if (!livingEntity.isAlive()) {
            return false;
        }

        AbstractTeam abstractTeam = this.mob.getScoreboardTeam();
        AbstractTeam abstractTeam2 = livingEntity.getScoreboardTeam();
        if (abstractTeam != null && abstractTeam2 == abstractTeam) {
            return false;
        }

        double d = this.getFollowRange();
        if (this.mob.squaredDistanceTo(livingEntity) > d * d) {
            return false;
        }

        if (this.checkVisibility) {
            if (this.mob.getVisibilityCache().canSee(livingEntity)) {
                this.timeWithoutVisibility = 0;
            } else if (++this.timeWithoutVisibility > 60) {
                return false;
            }
        }

        return !(livingEntity instanceof PlayerEntity) || !((PlayerEntity)livingEntity).abilities.invulnerable;
    }

    protected double getFollowRange() {
        EntityAttributeInstance entityAttributeInstance = this.mob.initializeAttribute(EntityAttributes.GENERIC_FOLLOW_RANGE);
        return entityAttributeInstance == null ? 16.0 : entityAttributeInstance.getValue();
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

    public static boolean method_11025(MobEntity mob, LivingEntity target, boolean bl, boolean bl2) {
        if (target == null) {
            return false;
        }

        if (target == mob) {
            return false;
        }

        if (!target.isAlive()) {
            return false;
        }

        if (!mob.canAttackEntity((Class<? extends LivingEntity>)target.getClass())) {
            return false;
        }

        AbstractTeam abstractTeam = mob.getScoreboardTeam();
        AbstractTeam abstractTeam2 = target.getScoreboardTeam();
        if (abstractTeam != null && abstractTeam2 == abstractTeam) {
            return false;
        }

        if (mob instanceof Tameable && StringUtils.isNotEmpty(((Tameable)mob).getOwnerId())) {
            if (target instanceof Tameable && ((Tameable)mob).getOwnerId().equals(((Tameable)target).getOwnerId())) {
                return false;
            }

            if (target == ((Tameable)mob).getOwner()) {
                return false;
            }
        } else if (target instanceof PlayerEntity && !bl && ((PlayerEntity)target).abilities.invulnerable) {
            return false;
        }

        return !bl2 || mob.getVisibilityCache().canSee(target);
    }

    protected boolean canTrack(LivingEntity target, boolean bl) {
        if (!method_11025(this.mob, target, bl, this.checkVisibility)) {
            return false;
        }

        if (!this.mob.isInWalkTargetRange(new BlockPos(target))) {
            return false;
        }

        if (this.checkNavigable) {
            if (--this.checkCanNavigateCooldown <= 0) {
                this.canNavigateFlag = 0;
            }

            if (this.canNavigateFlag == 0) {
                this.canNavigateFlag = this.canNavigateToEntity(target) ? 1 : 2;
            }

            if (this.canNavigateFlag == 2) {
                return false;
            }
        }

        return true;
    }

    private boolean canNavigateToEntity(LivingEntity entity) {
        this.checkCanNavigateCooldown = 10 + this.mob.getRandom().nextInt(5);
        Path path = this.mob.getNavigation().findPathTo(entity);
        if (path == null) {
            return false;
        }

        PathNode pathNode = path.getEnd();
        if (pathNode == null) {
            return false;
        }

        int i = pathNode.posX - MathHelper.floor(entity.x);
        int j = pathNode.posZ - MathHelper.floor(entity.z);
        return i * i + j * j <= 2.25;
    }
}

