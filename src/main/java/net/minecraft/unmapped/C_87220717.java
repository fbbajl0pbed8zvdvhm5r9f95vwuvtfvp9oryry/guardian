package net.minecraft.unmapped;

import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.monster.RangedAttackMob;
import net.minecraft.item.Items;

public class C_87220717<T extends MonsterEntity & RangedAttackMob> extends Goal {
    private final T f_92571406;
    private final double f_44801048;
    private final float f_53070396;
    private int f_06638830;

    public C_87220717(T monsterEntity, double d, float f) {
        this.f_92571406 = monsterEntity;
        this.f_44801048 = d;
        this.f_53070396 = f * f;
        this.setControls(3);
    }

    @Override
    public boolean canStart() {
        LivingEntity livingEntity = this.f_92571406.getAttackTarget();
        if (livingEntity == null) {
            return false;
        } else if (!livingEntity.isAlive()) {
            return false;
        } else {
            return !this.m_66997111() ? false : C_83676245.m_02860178(this.f_92571406.getItemInMainHand());
        }
    }

    protected boolean m_66997111() {
        return !this.f_92571406.getItemInMainHand().isEmpty() && this.f_92571406.getItemInMainHand().getItem() == Items.CROSSBOW;
    }

    @Override
    public boolean shouldContinue() {
        return this.canStart() && this.m_66997111();
    }

    @Override
    public void start() {
        super.start();
        this.f_92571406.setAggressive(true);
    }

    @Override
    public void stop() {
        super.stop();
        this.f_92571406.setAttackTarget(null);
        this.f_92571406.setAggressive(false);
        this.f_06638830 = 0;
    }

    @Override
    public void tick() {
        LivingEntity livingEntity = this.f_92571406.getAttackTarget();
        if (livingEntity != null) {
            double d = this.f_92571406.squaredDistanceTo(livingEntity.x, livingEntity.getShape().minY, livingEntity.z);
            boolean bl = this.f_92571406.getMobVisibilityCache().canSee(livingEntity);
            boolean bl2 = this.f_06638830 > 0;
            if (bl != bl2) {
                this.f_06638830 = 0;
            }

            if (bl) {
                this.f_06638830++;
            } else {
                this.f_06638830--;
            }

            if (!(d > this.f_53070396) && this.f_06638830 >= 20) {
                this.f_92571406.getNavigation().stop();
            } else {
                this.f_92571406.getNavigation().moveTo(livingEntity, this.f_44801048);
            }

            if (bl && C_83676245.m_02860178(this.f_92571406.getItemInMainHand())) {
                this.f_92571406.doRangedAttack(livingEntity, 1.0F);
            }
        }
    }
}

