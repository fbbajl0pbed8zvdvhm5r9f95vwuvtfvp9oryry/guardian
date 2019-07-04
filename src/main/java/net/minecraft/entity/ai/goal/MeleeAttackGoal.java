package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.InteractionHand;

public class MeleeAttackGoal extends Goal {
    protected final PathFinderMobEntity entity;
    protected int attackCooldown;
    private final double speed;
    private final boolean pauseWhenMobIdle;
    private Path path;
    private int updateCountdownTicks;
    private double targetX;
    private double targetY;
    private double targetZ;
    protected final int lastUpdate = 20;
    private long f_46897574;

    public MeleeAttackGoal(PathFinderMobEntity pathFinderMobEntity, double d, boolean bl) {
        this.entity = pathFinderMobEntity;
        this.speed = d;
        this.pauseWhenMobIdle = bl;
        this.setControls(EnumSet.of(Goal.C_33472295.MOVE, Goal.C_33472295.LOOK));
    }

    @Override
    public boolean canStart() {
        long l = this.entity.world.getTime();
        if (l - this.f_46897574 < 20L) {
            return false;
        }

        this.f_46897574 = l;
        LivingEntity livingEntity = this.entity.getAttackTarget();
        if (livingEntity == null) {
            return false;
        }

        if (!livingEntity.isAlive()) {
            return false;
        }

        this.path = this.entity.getNavigation().findPath(livingEntity, 0);
        return this.path != null
            ? true
            : this.getReach(livingEntity) >= this.entity.squaredDistanceTo(livingEntity.x, livingEntity.getShape().minY, livingEntity.z);
    }

    @Override
    public boolean shouldContinue() {
        LivingEntity livingEntity = this.entity.getAttackTarget();
        if (livingEntity == null) {
            return false;
        } else if (!livingEntity.isAlive()) {
            return false;
        } else if (!this.pauseWhenMobIdle) {
            return !this.entity.getNavigation().isDone();
        } else {
            return !this.entity.m_73145172(new BlockPos(livingEntity))
                ? false
                : !(livingEntity instanceof PlayerEntity) || !livingEntity.isSpectator() && !((PlayerEntity)livingEntity).isCreative();
        }
    }

    @Override
    public void start() {
        this.entity.getNavigation().moveAlong(this.path, this.speed);
        this.entity.m_00959684(true);
        this.updateCountdownTicks = 0;
    }

    @Override
    public void stop() {
        LivingEntity livingEntity = this.entity.getAttackTarget();
        if (!EntityFilter.NOT_SPECTATOR_NOT_CREATIVE.test(livingEntity)) {
            this.entity.setAttackTarget(null);
        }

        this.entity.m_00959684(false);
        this.entity.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity livingEntity = this.entity.getAttackTarget();
        this.entity.getLookControl().setLookatValues(livingEntity, 30.0F, 30.0F);
        double d = this.entity.squaredDistanceTo(livingEntity.x, livingEntity.getShape().minY, livingEntity.z);
        this.updateCountdownTicks--;
        if ((this.pauseWhenMobIdle || this.entity.getMobVisibilityCache().canSee(livingEntity))
            && this.updateCountdownTicks <= 0
            && (
                this.targetX == 0.0 && this.targetY == 0.0 && this.targetZ == 0.0
                    || livingEntity.squaredDistanceTo(this.targetX, this.targetY, this.targetZ) >= 1.0
                    || this.entity.getRandom().nextFloat() < 0.05F
            )) {
            this.targetX = livingEntity.x;
            this.targetY = livingEntity.getShape().minY;
            this.targetZ = livingEntity.z;
            this.updateCountdownTicks = 4 + this.entity.getRandom().nextInt(7);
            if (d > 1024.0) {
                this.updateCountdownTicks += 10;
            } else if (d > 256.0) {
                this.updateCountdownTicks += 5;
            }

            if (!this.entity.getNavigation().moveTo(livingEntity, this.speed)) {
                this.updateCountdownTicks += 15;
            }
        }

        this.attackCooldown = Math.max(this.attackCooldown - 1, 0);
        this.tryAttack(livingEntity, d);
    }

    protected void tryAttack(LivingEntity livingEntity, double d) {
        double e = this.getReach(livingEntity);
        if (d <= e && this.attackCooldown <= 0) {
            this.attackCooldown = 20;
            this.entity.swingArm(InteractionHand.MAIN_HAND);
            this.entity.tryDamage(livingEntity);
        }
    }

    protected double getReach(LivingEntity livingEntity) {
        return this.entity.m_64705399() * 2.0F * (this.entity.m_64705399() * 2.0F) + livingEntity.m_64705399();
    }
}

