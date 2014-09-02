package net.minecraft;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.world.Difficulty;

class class_2649 extends Goal {
    private GuardianEntity field_12082;
    private int field_12083;

    public class_2649(GuardianEntity var1) {
        this.field_12082 = var1;
        this.setCategoryBits(3);
    }

    @Override
    public boolean canStart() {
        LivingEntity var1 = this.field_12082.getTarget();
        return var1 != null && var1.isAlive();
    }

    @Override
    public boolean shouldContinue() {
        return super.shouldContinue() && (this.field_12082.isElder() || this.field_12082.squaredDistanceTo(this.field_12082.getTarget()) > 9.0);
    }

    @Override
    public void start() {
        this.field_12083 = -10;
        this.field_12082.getNavigation().stop();
        this.field_12082.getLookControl().lookAt(this.field_12082.getTarget(), 90.0F, 90.0F);
        this.field_12082.velocityDirty = true;
    }

    @Override
    public void stop() {
        GuardianEntity.method_11195(this.field_12082, 0);
        this.field_12082.setTarget(null);
        GuardianEntity.method_11194(this.field_12082).ignoreChanceOnce();
    }

    @Override
    public void tick() {
        LivingEntity var1 = this.field_12082.getTarget();
        this.field_12082.getNavigation().stop();
        this.field_12082.getLookControl().lookAt(var1, 90.0F, 90.0F);
        if (!this.field_12082.canSee(var1)) {
            this.field_12082.setTarget(null);
        } else {
            this.field_12083++;
            if (this.field_12083 == 0) {
                GuardianEntity.method_11195(this.field_12082, this.field_12082.getTarget().getEntityId());
                this.field_12082.world.sendEntityStatus(this.field_12082, (byte)21);
            } else if (this.field_12083 >= this.field_12082.getWarmupTime()) {
                float var2 = 1.0F;
                if (this.field_12082.world.getGlobalDifficulty() == Difficulty.HARD) {
                    var2 += 2.0F;
                }

                if (this.field_12082.isElder()) {
                    var2 += 2.0F;
                }

                var1.damage(DamageSource.magic(this.field_12082, this.field_12082), var2);
                var1.damage(DamageSource.mob(this.field_12082), (float)this.field_12082.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).getValue());
                this.field_12082.setTarget(null);
            } else if (this.field_12083 >= 60 && this.field_12083 % 20 == 0) {
            }

            super.tick();
        }
    }
}

