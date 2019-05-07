package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.unmapped.C_33411697;

public class OwnerHurtGoal extends TrackTargetGoal {
    private final TameableEntity pet;
    private LivingEntity target;
    private int ownerLastAttackedTime;

    public OwnerHurtGoal(TameableEntity tameableEntity) {
        super(tameableEntity, false);
        this.pet = tameableEntity;
        this.setControls(EnumSet.of(Goal.C_33472295.TARGET));
    }

    @Override
    public boolean canStart() {
        if (this.pet.isTamed() && !this.pet.isSitting()) {
            LivingEntity livingEntity = this.pet.getOwner();
            if (livingEntity == null) {
                return false;
            }

            this.target = livingEntity.getLastAttackedMob();
            int i = livingEntity.getLastAttackTime();
            return i != this.ownerLastAttackedTime && this.canTarget(this.target, C_33411697.f_36661685) && this.pet.shouldAttack(this.target, livingEntity);
        } else {
            return false;
        }
    }

    @Override
    public void start() {
        this.mob.setAttackTarget(this.target);
        LivingEntity livingEntity = this.pet.getOwner();
        if (livingEntity != null) {
            this.ownerLastAttackedTime = livingEntity.getLastAttackTime();
        }

        super.start();
    }
}

