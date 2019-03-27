package net.minecraft.unmapped;

import java.util.EnumSet;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.monster.RangedAttackMob;
import net.minecraft.entity.projectile.ProjectileUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class C_87220717<T extends MonsterEntity & RangedAttackMob & C_81770888> extends Goal {
    private final T f_92571406;
    private C_87220717.C_95958027 f_89901410 = C_87220717.C_95958027.UNCHARGED;
    private final double f_44801048;
    private final float f_53070396;
    private int f_06638830;
    private int f_16505016;

    public C_87220717(T monsterEntity, double d, float f) {
        this.f_92571406 = monsterEntity;
        this.f_44801048 = d;
        this.f_53070396 = f * f;
        this.setControls(EnumSet.of(Goal.C_33472295.MOVE, Goal.C_33472295.LOOK));
    }

    @Override
    public boolean canStart() {
        return this.m_71750913() && this.m_66997111();
    }

    private boolean m_66997111() {
        return this.f_92571406.m_43128918(Items.CROSSBOW);
    }

    @Override
    public boolean shouldContinue() {
        return this.m_71750913() && (this.canStart() || !this.f_92571406.getNavigation().isDone()) && this.m_66997111();
    }

    private boolean m_71750913() {
        return this.f_92571406.getAttackTarget() != null && this.f_92571406.getAttackTarget().isAlive();
    }

    @Override
    public void stop() {
        super.stop();
        this.f_92571406.m_00959684(false);
        this.f_92571406.setAttackTarget(null);
        this.f_06638830 = 0;
        if (this.f_92571406.isUsingItem()) {
            this.f_92571406.clearItemInUse();
            this.f_92571406.m_52494842(false);
            C_83676245.m_88175886(this.f_92571406.getItemInUse(), false);
        }
    }

    @Override
    public void tick() {
        LivingEntity livingEntity = this.f_92571406.getAttackTarget();
        if (livingEntity != null) {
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

            double d = this.f_92571406.squaredDistanceTo(livingEntity);
            boolean bl3 = (d > this.f_53070396 || this.f_06638830 < 5) && this.f_16505016 == 0;
            if (bl3) {
                this.f_92571406.getNavigation().moveTo(livingEntity, this.m_75298904() ? this.f_44801048 : this.f_44801048 * 0.5);
            } else {
                this.f_92571406.getNavigation().stop();
            }

            this.f_92571406.getLookControl().setLookatValues(livingEntity, 30.0F, 30.0F);
            if (this.f_89901410 == C_87220717.C_95958027.UNCHARGED) {
                if (!bl3) {
                    this.f_92571406.setHandInUse(ProjectileUtils.m_40931483(this.f_92571406, Items.CROSSBOW));
                    this.f_89901410 = C_87220717.C_95958027.CHARGING;
                    this.f_92571406.m_52494842(true);
                }
            } else if (this.f_89901410 == C_87220717.C_95958027.CHARGING) {
                if (!this.f_92571406.isUsingItem()) {
                    this.f_89901410 = C_87220717.C_95958027.UNCHARGED;
                }

                int i = this.f_92571406.getTicksUsingItem();
                ItemStack itemStack = this.f_92571406.getItemInUse();
                if (i >= C_83676245.m_22569727(itemStack)) {
                    this.f_92571406.stopUsingItem();
                    this.f_89901410 = C_87220717.C_95958027.CHARGED;
                    this.f_16505016 = 20 + this.f_92571406.getRandom().nextInt(20);
                    this.f_92571406.m_52494842(false);
                }
            } else if (this.f_89901410 == C_87220717.C_95958027.CHARGED) {
                this.f_16505016--;
                if (this.f_16505016 == 0) {
                    this.f_89901410 = C_87220717.C_95958027.READY_TO_ATTACK;
                }
            } else if (this.f_89901410 == C_87220717.C_95958027.READY_TO_ATTACK && bl) {
                this.f_92571406.doRangedAttack(livingEntity, 1.0F);
                ItemStack itemStack2 = this.f_92571406.getItemInHand(ProjectileUtils.m_40931483(this.f_92571406, Items.CROSSBOW));
                C_83676245.m_88175886(itemStack2, false);
                this.f_89901410 = C_87220717.C_95958027.UNCHARGED;
            }
        }
    }

    private boolean m_75298904() {
        return this.f_89901410 == C_87220717.C_95958027.UNCHARGED;
    }

    enum C_95958027 {
        UNCHARGED,
        CHARGING,
        CHARGED,
        READY_TO_ATTACK;
    }
}

