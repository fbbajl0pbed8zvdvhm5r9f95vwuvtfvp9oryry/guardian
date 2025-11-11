package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.KineticWeaponComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.FuzzyTargeting;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import org.jspecify.annotations.Nullable;

public class ChargeKineticWeaponGoal<T extends HostileEntity> extends Goal {
    private final T entity;
    private final double speed;
    private final double targetFollowingSpeed;
    private final double maxSquaredDistanceToTarget;
    private final double minSquaredDistanceToTarget;
    private static final double CHARGING_TIME_TICKS = toGoalTicks(100);
    private int remainingUseTicks = -1;
    private int chargeTicks = -1;
    private @Nullable Vec3d startPos;
    private boolean charged = false;

    public ChargeKineticWeaponGoal(T entity, double speed, double targetFollowingSpeed, float maxDistanceToTarget, float minDistanceToTarget) {
        this.entity = entity;
        this.speed = speed;
        this.targetFollowingSpeed = targetFollowingSpeed;
        this.maxSquaredDistanceToTarget = maxDistanceToTarget * maxDistanceToTarget;
        this.minSquaredDistanceToTarget = minDistanceToTarget * minDistanceToTarget;
        this.setControls(EnumSet.of(Goal.Control.MOVE, Goal.Control.LOOK));
    }

    @Override
    public boolean canStart() {
        return this.canAttack() && !this.entity.isUsingItem();
    }

    private boolean canAttack() {
        return this.entity.getTarget() != null && this.entity.getMainHandStack().contains(DataComponentTypes.KINETIC_WEAPON);
    }

    private int getUseGoalTicks() {
        int i = Optional.ofNullable(this.entity.getMainHandStack().get(DataComponentTypes.KINETIC_WEAPON)).map(KineticWeaponComponent::getUseTicks).orElse(0);
        return toGoalTicks(i);
    }

    @Override
    public boolean shouldContinue() {
        return !this.charged && this.canAttack();
    }

    @Override
    public void start() {
        super.start();
        this.entity.setAttacking(true);
    }

    @Override
    public void stop() {
        super.stop();
        this.entity.getNavigation().stop();
        this.entity.setAttacking(false);
        this.remainingUseTicks = -1;
        this.chargeTicks = -1;
        this.startPos = null;
        this.charged = false;
        this.entity.clearActiveItem();
    }

    @Override
    public void tick() {
        LivingEntity livingEntity = this.entity.getTarget();
        double d = this.entity.squaredDistanceTo(livingEntity.getX(), livingEntity.getY(), livingEntity.getZ());
        Entity entity = this.entity.getRootVehicle();
        float f = 1.0F;
        if (entity instanceof MobEntity mobEntity) {
            f = mobEntity.getRiderChargingSpeedMultiplier();
        }

        this.entity.lookAtEntity(livingEntity, 30.0F, 30.0F);
        this.entity.getLookControl().lookAt(livingEntity, 30.0F, 30.0F);
        if (this.remainingUseTicks < 0) {
            if (d > this.maxSquaredDistanceToTarget) {
                this.entity.getNavigation().startMovingTo(livingEntity, f * this.targetFollowingSpeed);
                return;
            }

            this.remainingUseTicks = this.getUseGoalTicks();
            this.entity.setCurrentHand(Hand.MAIN_HAND);
        }

        if (this.remainingUseTicks > 0) {
            this.remainingUseTicks--;
            if (this.remainingUseTicks == 0) {
                this.entity.clearActiveItem();
                double e = Math.sqrt(d);
                this.startPos = FuzzyTargeting.findFrom(this.entity, Math.max(0.0, 10.0 - e), Math.max(1.0, 14.0 - e), 7, livingEntity.getEntityPos());
                this.chargeTicks = 1;
            }
        }

        if (this.chargeTicks > 0) {
            this.chargeTicks++;
            if (this.chargeTicks > CHARGING_TIME_TICKS) {
                this.charged = true;
                return;
            }
        }

        if (this.startPos != null) {
            this.entity.getNavigation().startMovingTo(this.startPos.x, this.startPos.y, this.startPos.z, f * this.targetFollowingSpeed);
            if (this.entity.getNavigation().isIdle()) {
                if (this.chargeTicks > 0) {
                    this.charged = true;
                    return;
                }

                this.startPos = null;
            }
        } else {
            this.entity.getNavigation().startMovingTo(livingEntity, f * this.speed);
            if (d < this.minSquaredDistanceToTarget || this.entity.getNavigation().isIdle()) {
                double g = Math.sqrt(d);
                this.startPos = FuzzyTargeting.findFrom(this.entity, 6.0 - g, 9.0 - g, 7, livingEntity.getEntityPos());
            }
        }
    }
}

