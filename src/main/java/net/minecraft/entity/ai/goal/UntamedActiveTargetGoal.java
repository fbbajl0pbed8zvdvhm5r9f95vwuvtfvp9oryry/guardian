package net.minecraft.entity.ai.goal;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;

public class UntamedActiveTargetGoal<T extends LivingEntity> extends ActiveTargetGoal<T> {
    private final TameableEntity pet;

    public UntamedActiveTargetGoal(TameableEntity tameableEntity, Class<T> class_, boolean bl, @Nullable Predicate<LivingEntity> predicate) {
        super(tameableEntity, class_, 10, bl, false, predicate);
        this.pet = tameableEntity;
    }

    @Override
    public boolean canStart() {
        return !this.pet.isTamed() && super.canStart();
    }

    @Override
    public boolean shouldContinue() {
        return this.targetFilter != null ? this.targetFilter.m_86801959(this.mob, this.target) : super.shouldContinue();
    }
}

