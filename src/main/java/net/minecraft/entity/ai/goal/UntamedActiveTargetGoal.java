package net.minecraft.entity.ai.goal;

import com.google.common.base.Predicate;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;

public class UntamedActiveTargetGoal<T extends LivingEntity> extends ActiveTargetGoal<T> {
    private final TameableEntity pet;

    public UntamedActiveTargetGoal(TameableEntity tameableEntity, Class<T> class_, boolean bl, Predicate<? super T> predicate) {
        super(tameableEntity, class_, 10, bl, false, predicate);
        this.pet = tameableEntity;
    }

    @Override
    public boolean canStart() {
        return !this.pet.isTamed() && super.canStart();
    }
}

