package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.unmapped.C_8688443;

public class AttackWithOwnerGoal extends TrackTargetGoal {
    private final TameableEntity pet;
    private LivingEntity targetEntity;
    private int lasAttackTime;

    public AttackWithOwnerGoal(TameableEntity tameableEntity) {
        super(tameableEntity, false);
        this.pet = tameableEntity;
        this.setControls(EnumSet.of(Goal.C_6614172.f_7351205));
    }

    @Override
    public boolean canStart() {
        if (this.pet.isTamed() && !this.pet.isSitting()) {
            LivingEntity livingEntity = this.pet.getOwner();
            if (livingEntity == null) {
                return false;
            }

            this.targetEntity = livingEntity.getAttacker();
            int i = livingEntity.getLastAttackedTime();
            return i != this.lasAttackTime && this.canTarget(this.targetEntity, C_8688443.f_1903911) && this.pet.shouldAttack(this.targetEntity, livingEntity);
        } else {
            return false;
        }
    }

    @Override
    public void start() {
        this.mob.setAttackTarget(this.targetEntity);
        LivingEntity livingEntity = this.pet.getOwner();
        if (livingEntity != null) {
            this.lasAttackTime = livingEntity.getLastAttackedTime();
        }

        super.start();
    }
}

