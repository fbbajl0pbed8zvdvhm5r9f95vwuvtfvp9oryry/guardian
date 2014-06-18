package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.world.Difficulty;

class GuardianEntity__GuardianAttackEntityGoal extends Goal {
    private GuardianEntity guardianEntity;
    private int attackChargeTicks;

    public GuardianEntity__GuardianAttackEntityGoal(GuardianEntity var1) {
        this.guardianEntity = var1;
        this.setControls(3);
    }

    @Override
    public boolean canStart() {
        LivingEntity var1 = this.guardianEntity.getAttackTarget();
        return var1 != null && var1.isAlive();
    }

    @Override
    public boolean shouldContinue() {
        return super.shouldContinue() && (this.guardianEntity.isElder() || this.guardianEntity.squaredDistanceTo(this.guardianEntity.getAttackTarget()) > 9.0);
    }

    @Override
    public void start() {
        this.attackChargeTicks = -10;
        this.guardianEntity.getNavigation().stop();
        this.guardianEntity.getLookControl().setLookatValues(this.guardianEntity.getAttackTarget(), 90.0F, 90.0F);
        this.guardianEntity.velocityDirty = true;
    }

    @Override
    public void stop() {
        GuardianEntity.m_95861584(this.guardianEntity, 0);
        this.guardianEntity.setAttackTarget(null);
        GuardianEntity.m_56369752(this.guardianEntity).updateGoal();
    }

    @Override
    public void tick() {
        LivingEntity var1 = this.guardianEntity.getAttackTarget();
        this.guardianEntity.getNavigation().stop();
        this.guardianEntity.getLookControl().setLookatValues(var1, 90.0F, 90.0F);
        if (!this.guardianEntity.canSee(var1)) {
            this.guardianEntity.setAttackTarget(null);
        } else {
            this.attackChargeTicks++;
            if (this.attackChargeTicks == 0) {
                GuardianEntity.m_95861584(this.guardianEntity, this.guardianEntity.getAttackTarget().getNetworkId());
                this.guardianEntity.world.doEntityEvent(this.guardianEntity, (byte)21);
            } else if (this.attackChargeTicks >= this.guardianEntity.getAttackChargeTime()) {
                float var2 = 1.0F;
                if (this.guardianEntity.world.getDifficulty() == Difficulty.HARD) {
                    var2 += 2.0F;
                }

                if (this.guardianEntity.isElder()) {
                    var2 += 2.0F;
                }

                var1.takeDamage(DamageSource.magic(this.guardianEntity, this.guardianEntity), var2);
                var1.takeDamage(DamageSource.mob(this.guardianEntity), (float)this.guardianEntity.getAttribute(EntityAttributes.ATTACK_DAMAGE).get());
                this.guardianEntity.setAttackTarget(null);
            } else if (this.attackChargeTicks >= 60 && this.attackChargeTicks % 20 == 0) {
            }

            super.tick();
        }
    }
}

