package net.minecraft.unmapped;

import java.util.EnumSet;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.monster.RangedAttackMob;
import net.minecraft.entity.projectile.ProjectileUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class C_0392330<T extends MonsterEntity & RangedAttackMob & C_6206303> extends Goal {
    private final T f_8934093;
    private C_0392330.C_7541721 f_7083540 = C_0392330.C_7541721.f_5423438;
    private final double f_1791147;
    private final float f_9121270;
    private int f_9361769;
    private int f_8506805;

    public C_0392330(T monsterEntity, double d, float f) {
        this.f_8934093 = monsterEntity;
        this.f_1791147 = d;
        this.f_9121270 = f * f;
        this.setControls(EnumSet.of(Goal.C_6614172.f_0740888, Goal.C_6614172.f_7007310));
    }

    @Override
    public boolean canStart() {
        return this.m_3688722() && this.m_8862248();
    }

    private boolean m_8862248() {
        return this.f_8934093.m_8680917(Items.CROSSBOW);
    }

    @Override
    public boolean shouldContinue() {
        return this.m_3688722() && (this.canStart() || !this.f_8934093.getNavigation().isDone()) && this.m_8862248();
    }

    private boolean m_3688722() {
        return this.f_8934093.getAttackTarget() != null && this.f_8934093.getAttackTarget().isAlive();
    }

    @Override
    public void stop() {
        super.stop();
        this.f_8934093.m_8602956(false);
        this.f_8934093.setAttackTarget(null);
        this.f_9361769 = 0;
        if (this.f_8934093.isUsingItem()) {
            this.f_8934093.clearItemInUse();
            this.f_8934093.m_4064185(false);
            C_3262860.m_4399522(this.f_8934093.getItemInUse(), false);
        }
    }

    @Override
    public void tick() {
        LivingEntity livingEntity = this.f_8934093.getAttackTarget();
        if (livingEntity != null) {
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

            double d = this.f_8934093.squaredDistanceTo(livingEntity);
            boolean bl3 = (d > this.f_9121270 || this.f_9361769 < 5) && this.f_8506805 == 0;
            if (bl3) {
                this.f_8934093.getNavigation().moveTo(livingEntity, this.m_4247807() ? this.f_1791147 : this.f_1791147 * 0.5);
            } else {
                this.f_8934093.getNavigation().stop();
            }

            this.f_8934093.getLookControl().setLookatValues(livingEntity, 30.0F, 30.0F);
            if (this.f_7083540 == C_0392330.C_7541721.f_5423438) {
                if (!bl3) {
                    this.f_8934093.setHandInUse(ProjectileUtils.m_2588314(this.f_8934093, Items.CROSSBOW));
                    this.f_7083540 = C_0392330.C_7541721.f_2480462;
                    this.f_8934093.m_4064185(true);
                }
            } else if (this.f_7083540 == C_0392330.C_7541721.f_2480462) {
                if (!this.f_8934093.isUsingItem()) {
                    this.f_7083540 = C_0392330.C_7541721.f_5423438;
                }

                int i = this.f_8934093.getTicksUsingItem();
                ItemStack itemStack = this.f_8934093.getItemInUse();
                if (i >= C_3262860.m_0975075(itemStack)) {
                    this.f_8934093.stopUsingItem();
                    this.f_7083540 = C_0392330.C_7541721.f_6542923;
                    this.f_8506805 = 20 + this.f_8934093.getRandom().nextInt(20);
                    this.f_8934093.m_4064185(false);
                }
            } else if (this.f_7083540 == C_0392330.C_7541721.f_6542923) {
                this.f_8506805--;
                if (this.f_8506805 == 0) {
                    this.f_7083540 = C_0392330.C_7541721.f_1151661;
                }
            } else if (this.f_7083540 == C_0392330.C_7541721.f_1151661 && bl) {
                this.f_8934093.doRangedAttack(livingEntity, 1.0F);
                ItemStack itemStack2 = this.f_8934093.getItemInHand(ProjectileUtils.m_2588314(this.f_8934093, Items.CROSSBOW));
                C_3262860.m_4399522(itemStack2, false);
                this.f_7083540 = C_0392330.C_7541721.f_5423438;
            }
        }
    }

    private boolean m_4247807() {
        return this.f_7083540 == C_0392330.C_7541721.f_5423438;
    }

    enum C_7541721 {
        f_5423438,
        f_2480462,
        f_6542923,
        f_1151661;
    }
}

