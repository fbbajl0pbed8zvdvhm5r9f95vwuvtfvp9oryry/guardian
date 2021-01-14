package net.minecraft.world.entity.ai.targeting;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public class TargetingConditions {
    public static final TargetingConditions DEFAULT = new TargetingConditions();
    private double range = -1.0;
    private boolean allowInvulnerable;
    private boolean allowSameTeam;
    private boolean allowUnseeable;
    private boolean allowNonAttackable;
    private boolean testInvisible = true;
    private Predicate<LivingEntity> selector;

    public TargetingConditions range(double distance) {
        this.range = distance;
        return this;
    }

    public TargetingConditions allowInvulnerable() {
        this.allowInvulnerable = true;
        return this;
    }

    public TargetingConditions allowSameTeam() {
        this.allowSameTeam = true;
        return this;
    }

    public TargetingConditions allowUnseeable() {
        this.allowUnseeable = true;
        return this;
    }

    public TargetingConditions allowNonAttackable() {
        this.allowNonAttackable = true;
        return this;
    }

    public TargetingConditions ignoreInvisibilityTesting() {
        this.testInvisible = false;
        return this;
    }

    public TargetingConditions selector(@Nullable Predicate<LivingEntity> customPredicate) {
        this.selector = customPredicate;
        return this;
    }

    public boolean test(@Nullable LivingEntity attacker, LivingEntity target) {
        if (attacker == target) {
            return false;
        }

        if (target.isSpectator()) {
            return false;
        }

        if (!target.isAlive()) {
            return false;
        }

        if (!this.allowInvulnerable && target.isInvulnerable()) {
            return false;
        }

        if (this.selector != null && !this.selector.test(target)) {
            return false;
        }

        if (attacker != null) {
            if (!this.allowNonAttackable) {
                if (!attacker.canAttack(target)) {
                    return false;
                }

                if (!attacker.canAttackType(target.getType())) {
                    return false;
                }
            }

            if (!this.allowSameTeam && attacker.isAlliedTo(target)) {
                return false;
            }

            if (this.range > 0.0) {
                double d = this.testInvisible ? target.getVisibilityPercent(attacker) : 1.0;
                double e = Math.max(this.range * d, 2.0);
                double f = attacker.distanceToSqr(target.getX(), target.getY(), target.getZ());
                if (f > e * e) {
                    return false;
                }
            }

            if (!this.allowUnseeable && attacker instanceof Mob && !((Mob)attacker).getSensing().canSee(target)) {
                return false;
            }
        }

        return true;
    }
}

