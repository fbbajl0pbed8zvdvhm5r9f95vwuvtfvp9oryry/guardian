package net.minecraft.unmapped;

import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.monster.RangedAttackMob;
import net.minecraft.item.Items;

public class C_0392330<T extends MonsterEntity & RangedAttackMob> extends Goal {
    private final T f_8934093;
    private final double f_1791147;
    private final float f_9121270;
    private int f_9361769;

    public C_0392330(T monsterEntity, double d, float f) {
        this.f_8934093 = monsterEntity;
        this.f_1791147 = d;
        this.f_9121270 = f * f;
        this.setControls(3);
    }

    @Override
    public boolean canStart() {
        LivingEntity livingEntity = this.f_8934093.getAttackTarget();
        if (livingEntity == null) {
            return false;
        } else if (!livingEntity.isAlive()) {
            return false;
        } else {
            return !this.m_8862248() ? false : C_3262860.m_0486217(this.f_8934093.getItemInMainHand());
        }
    }

    protected boolean m_8862248() {
        return !this.f_8934093.getItemInMainHand().isEmpty() && this.f_8934093.getItemInMainHand().getItem() == Items.CROSSBOW;
    }

    @Override
    public boolean shouldContinue() {
        return this.canStart() && this.m_8862248();
    }

    @Override
    public void start() {
        super.start();
        this.f_8934093.setAggressive(true);
    }

    @Override
    public void stop() {
        super.stop();
        this.f_8934093.setAttackTarget(null);
        this.f_8934093.setAggressive(false);
        this.f_9361769 = 0;
    }

    @Override
    public void tick() {
        LivingEntity livingEntity = this.f_8934093.getAttackTarget();
        if (livingEntity != null) {
            double d = this.f_8934093.squaredDistanceTo(livingEntity.x, livingEntity.getShape().minY, livingEntity.z);
            boolean bl = this.f_8934093.getMobVisibilityCache().canSee(livingEntity);
            boolean bl2 = this.f_9361769 > 0;
            if (bl != bl2) {
                this.f_9361769 = 0;
            }

            if (bl) {
                this.f_9361769++;
            } else {
                this.f_9361769--;
            }

            if (!(d > this.f_9121270) && this.f_9361769 >= 20) {
                this.f_8934093.getNavigation().stop();
            } else {
                this.f_8934093.getNavigation().moveTo(livingEntity, this.f_1791147);
            }

            if (bl && C_3262860.m_0486217(this.f_8934093.getItemInMainHand())) {
                this.f_8934093.doRangedAttack(livingEntity, 1.0F);
            }
        }
    }
}

