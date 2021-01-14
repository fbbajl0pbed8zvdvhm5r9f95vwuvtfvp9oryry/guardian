package net.minecraft.world.entity.ai.goal.target;

import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.scores.Team;

public abstract class TargetGoal extends Goal {
    /**
     * The entity that this goal belongs to
     */
    protected final Mob mob;
    protected final boolean mustSee;
    private final boolean mustReach;
    private int reachCache;
    private int reachCacheTime;
    private int unseenTicks;
    protected LivingEntity targetMob;
    protected int unseenMemoryTicks = 60;

    public TargetGoal(Mob mob, boolean bl) {
        this(mob, bl, false);
    }

    public TargetGoal(Mob mob, boolean bl, boolean bl2) {
        this.mob = mob;
        this.mustSee = bl;
        this.mustReach = bl2;
    }

    /**
     * Returns whether an in-progress EntityAIBase should continue executing
     */
    @Override
    public boolean canContinueToUse() {
        LivingEntity livingEntity = this.mob.getTarget();
        if (livingEntity == null) {
            livingEntity = this.targetMob;
        }

        if (livingEntity == null) {
            return false;
        }

        if (!livingEntity.isAlive()) {
            return false;
        }

        Team team = this.mob.getTeam();
        Team team2 = livingEntity.getTeam();
        if (team != null && team2 == team) {
            return false;
        }

        double d = this.getFollowDistance();
        if (this.mob.distanceToSqr(livingEntity) > d * d) {
            return false;
        }

        if (this.mustSee) {
            if (this.mob.getSensing().canSee(livingEntity)) {
                this.unseenTicks = 0;
            } else if (++this.unseenTicks > this.unseenMemoryTicks) {
                return false;
            }
        }

        if (livingEntity instanceof Player && ((Player)livingEntity).abilities.invulnerable) {
            return false;
        }

        this.mob.setTarget(livingEntity);
        return true;
    }

    protected double getFollowDistance() {
        return this.mob.getAttributeValue(Attributes.FOLLOW_RANGE);
    }

    /**
     * Execute a one shot task or start executing a continuous task
     */
    @Override
    public void start() {
        this.reachCache = 0;
        this.reachCacheTime = 0;
        this.unseenTicks = 0;
    }

    /**
     * Reset the task's internal state. Called when this task is interrupted by another one
     */
    @Override
    public void stop() {
        this.mob.setTarget(null);
        this.targetMob = null;
    }

    /**
     * checks if is is a suitable target
     */
    protected boolean canAttack(@Nullable LivingEntity potentialTarget, TargetingConditions targetPredicate) {
        if (potentialTarget == null) {
            return false;
        }

        if (!targetPredicate.test(this.mob, potentialTarget)) {
            return false;
        }

        if (!this.mob.isWithinRestriction(potentialTarget.blockPosition())) {
            return false;
        }

        if (this.mustReach) {
            if (--this.reachCacheTime <= 0) {
                this.reachCache = 0;
            }

            if (this.reachCache == 0) {
                this.reachCache = this.canReach(potentialTarget) ? 1 : 2;
            }

            if (this.reachCache == 2) {
                return false;
            }
        }

        return true;
    }

    /**
     * Checks to see if this entity can find a short path to the given target.
     */
    private boolean canReach(LivingEntity target) {
        this.reachCacheTime = 10 + this.mob.getRandom().nextInt(5);
        Path path = this.mob.getNavigation().createPath(target, 0);
        if (path == null) {
            return false;
        }

        Node node = path.getEndNode();
        if (node == null) {
            return false;
        }

        int i = node.x - Mth.floor(target.getX());
        int j = node.z - Mth.floor(target.getZ());
        return i * i + j * j <= 2.25;
    }

    public TargetGoal setUnseenMemoryTicks(int unseenMemoryTicks) {
        this.unseenMemoryTicks = unseenMemoryTicks;
        return this;
    }
}

