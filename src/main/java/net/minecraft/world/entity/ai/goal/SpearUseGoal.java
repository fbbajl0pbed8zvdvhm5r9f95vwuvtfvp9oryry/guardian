package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class SpearUseGoal<T extends Monster> extends Goal {
    private final T mob;
    private final double speedModifierWhenCharging;
    private final double speedModifierWhenRepositioning;
    private final double attackRadiusSqr;
    private final double targetInRangeSqr;
    private static final double MAX_FLEEING_TIME = reducedTickDelay(100);
    private int engageTime = -1;
    private int fleeingTime = -1;
    private @Nullable Vec3 awayPos;
    private boolean done = false;

    public SpearUseGoal(T monster, double d, double e, float f, float g) {
        this.mob = monster;
        this.speedModifierWhenCharging = d;
        this.speedModifierWhenRepositioning = e;
        this.attackRadiusSqr = f * f;
        this.targetInRangeSqr = g * g;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.ableToAttack() && !this.mob.isUsingItem();
    }

    private boolean ableToAttack() {
        return this.mob.getTarget() != null && this.mob.getMainHandItem().has(DataComponents.KINETIC_WEAPON);
    }

    private int getKineticWeaponUseDuration() {
        int i = Optional.ofNullable(this.mob.getMainHandItem().get(DataComponents.KINETIC_WEAPON)).map(KineticWeapon::computeDamageUseDuration).orElse(0);
        return reducedTickDelay(i);
    }

    @Override
    public boolean canContinueToUse() {
        return !this.done && this.ableToAttack();
    }

    @Override
    public void start() {
        super.start();
        this.mob.setAggressive(true);
    }

    @Override
    public void stop() {
        super.stop();
        this.mob.getNavigation().stop();
        this.mob.setAggressive(false);
        this.engageTime = -1;
        this.fleeingTime = -1;
        this.awayPos = null;
        this.done = false;
        this.mob.stopUsingItem();
    }

    @Override
    public void tick() {
        LivingEntity livingEntity = this.mob.getTarget();
        double d = this.mob.distanceToSqr(livingEntity.getX(), livingEntity.getY(), livingEntity.getZ());
        Entity entity = this.mob.getRootVehicle();
        float f = 1.0F;
        if (entity instanceof Mob mob) {
            f = mob.chargeSpeedModifier();
        }

        this.mob.lookAt(livingEntity, 30.0F, 30.0F);
        this.mob.getLookControl().setLookAt(livingEntity, 30.0F, 30.0F);
        if (this.engageTime < 0) {
            if (d > this.attackRadiusSqr) {
                this.mob.getNavigation().moveTo(livingEntity, f * this.speedModifierWhenRepositioning);
                return;
            }

            this.engageTime = this.getKineticWeaponUseDuration();
            this.mob.startUsingItem(InteractionHand.MAIN_HAND);
        }

        if (this.engageTime > 0) {
            this.engageTime--;
            if (this.engageTime == 0) {
                this.mob.stopUsingItem();
                double e = Math.sqrt(d);
                this.awayPos = LandRandomPos.getPosAway(this.mob, Math.max(0.0, 10.0 - e), Math.max(1.0, 14.0 - e), 7, livingEntity.position());
                this.fleeingTime = 1;
            }
        }

        if (this.fleeingTime > 0) {
            this.fleeingTime++;
            if (this.fleeingTime > MAX_FLEEING_TIME) {
                this.done = true;
                return;
            }
        }

        if (this.awayPos != null) {
            this.mob.getNavigation().moveTo(this.awayPos.x, this.awayPos.y, this.awayPos.z, f * this.speedModifierWhenRepositioning);
            if (this.mob.getNavigation().isDone()) {
                if (this.fleeingTime > 0) {
                    this.done = true;
                    return;
                }

                this.awayPos = null;
            }
        } else {
            this.mob.getNavigation().moveTo(livingEntity, f * this.speedModifierWhenCharging);
            if (d < this.targetInRangeSqr || this.mob.getNavigation().isDone()) {
                double g = Math.sqrt(d);
                this.awayPos = LandRandomPos.getPosAway(this.mob, 6.0 - g, 9.0 - g, 7, livingEntity.position());
            }
        }
    }
}

