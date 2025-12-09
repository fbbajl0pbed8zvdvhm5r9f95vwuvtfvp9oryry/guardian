package net.minecraft.world.entity.ai.goal.target;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.raid.Raider;
import org.jspecify.annotations.Nullable;

public class NearestAttackableWitchTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {
    private boolean canAttack = true;

    public NearestAttackableWitchTargetGoal(
        Raider raider, Class<T> targetType, int interval, boolean mustSee, boolean mustReach, TargetingConditions.@Nullable Selector selector
    ) {
        super(raider, targetType, interval, mustSee, mustReach, selector);
    }

    public void setCanAttack(boolean canAttack) {
        this.canAttack = canAttack;
    }

    /**
     * Returns whether execution should begin. You can also read and cache any state necessary for execution in this method as well.
     */
    @Override
    public boolean canUse() {
        return this.canAttack && super.canUse();
    }
}

