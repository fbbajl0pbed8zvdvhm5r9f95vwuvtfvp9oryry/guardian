package net.minecraft.entity.ai.goal;

import javax.annotation.Nullable;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.unmapped.C_33411697;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public abstract class TrackTargetGoal extends Goal {
    protected final MobEntity mob;
    protected final boolean checkVisibility;
    private final boolean checkCanNavigate;
    private int canNavigateFlag;
    private int checkCanNavigateCooldown;
    private int timeWithoutVisibility;
    protected LivingEntity target;
    protected int maxTimeWithoutVisibility = 60;

    public TrackTargetGoal(MobEntity mobEntity, boolean bl) {
        this(mobEntity, bl, false);
    }

    public TrackTargetGoal(MobEntity mobEntity, boolean bl, boolean bl2) {
        this.mob = mobEntity;
        this.checkVisibility = bl;
        this.checkCanNavigate = bl2;
    }

    @Override
    public boolean shouldContinue() {
        LivingEntity livingEntity = this.mob.getAttackTarget();
        if (livingEntity == null) {
            livingEntity = this.target;
        }

        if (livingEntity == null) {
            return false;
        }

        if (!livingEntity.isAlive()) {
            return false;
        }

        AbstractTeam abstractTeam = this.mob.getTeam();
        AbstractTeam abstractTeam2 = livingEntity.getTeam();
        if (abstractTeam != null && abstractTeam2 == abstractTeam) {
            return false;
        }

        double d = this.getFollowRange();
        if (this.mob.squaredDistanceTo(livingEntity) > d * d) {
            return false;
        }

        if (this.checkVisibility) {
            if (this.mob.getMobVisibilityCache().canSee(livingEntity)) {
                this.timeWithoutVisibility = 0;
            } else if (++this.timeWithoutVisibility > this.maxTimeWithoutVisibility) {
                return false;
            }
        }

        if (livingEntity instanceof PlayerEntity && ((PlayerEntity)livingEntity).abilities.invulnerable) {
            return false;
        }

        this.mob.setAttackTarget(livingEntity);
        return true;
    }

    protected double getFollowRange() {
        EntityAttributeInstance entityAttributeInstance = this.mob.getAttribute(EntityAttributes.FOLLOW_RANGE);
        return entityAttributeInstance == null ? 16.0 : entityAttributeInstance.get();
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
        this.target = null;
    }

    protected boolean canTarget(@Nullable LivingEntity livingEntity, C_33411697 c_33411697) {
        if (livingEntity == null) {
            return false;
        }

        if (!c_33411697.m_86801959(this.mob, livingEntity)) {
            return false;
        }

        if (!this.mob.m_73145172(new BlockPos(livingEntity))) {
            return false;
        }

        if (this.checkCanNavigate) {
            if (--this.checkCanNavigateCooldown <= 0) {
                this.canNavigateFlag = 0;
            }

            if (this.canNavigateFlag == 0) {
                this.canNavigateFlag = this.canNavigateToTarget(livingEntity) ? 1 : 2;
            }

            if (this.canNavigateFlag == 2) {
                return false;
            }
        }

        return true;
    }

    private boolean canNavigateToTarget(LivingEntity livingEntity) {
        this.checkCanNavigateCooldown = 10 + this.mob.getRandom().nextInt(5);
        Path path = this.mob.getNavigation().findPath(livingEntity, 0);
        if (path == null) {
            return false;
        }

        PathNode pathNode = path.getTarget();
        if (pathNode == null) {
            return false;
        }

        int i = pathNode.x - MathHelper.floor(livingEntity.x);
        int j = pathNode.z - MathHelper.floor(livingEntity.z);
        return i * i + j * j <= 2.25;
    }

    public TrackTargetGoal setMaxTimeWithoutVisibility(int i) {
        this.maxTimeWithoutVisibility = i;
        return this;
    }
}

