package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.Items;
import net.minecraft.world.InteractionHand;

public class BowAttackGoal extends Goal {
    private final SkeletonEntity mobEntity;
    private LivingEntity f_7312224;
    private int attackCountdown = -1;
    private double speed;
    private int targetVisibleTicks;
    private int attackInterval;
    private int f_9280970;
    private float f_1228062;
    private float maxDistance;

    public BowAttackGoal(SkeletonEntity skeletonEntity, double d, int i, int j, float f) {
        this.mobEntity = skeletonEntity;
        this.speed = d;
        this.attackInterval = i;
        this.f_9280970 = j;
        this.f_1228062 = f;
        this.maxDistance = f * f;
        this.setControls(3);
    }

    @Override
    public boolean canStart() {
        LivingEntity livingEntity = this.mobEntity.getAttackTarget();
        if (livingEntity == null) {
            return false;
        }

        this.f_7312224 = livingEntity;
        return this.canDoRangedAttack();
    }

    protected boolean canDoRangedAttack() {
        return this.mobEntity.getItemInMainHand() != null && this.mobEntity.getItemInMainHand().getItem() == Items.BOW;
    }

    @Override
    public boolean shouldContinue() {
        return (this.canStart() || !this.mobEntity.getNavigation().isDone()) && this.canDoRangedAttack();
    }

    @Override
    public void start() {
        super.start();
        this.mobEntity.setAggressive(true);
    }

    @Override
    public void stop() {
        super.start();
        this.mobEntity.setAggressive(false);
        this.f_7312224 = null;
        this.targetVisibleTicks = 0;
        this.attackCountdown = -1;
        this.mobEntity.clearItemInUse();
    }

    @Override
    public void tick() {
        double d = this.mobEntity.squaredDistanceTo(this.f_7312224.x, this.f_7312224.getShape().minY, this.f_7312224.z);
        boolean bl = this.mobEntity.getMobVisibilityCache().canSee(this.f_7312224);
        boolean bl2 = this.targetVisibleTicks > 0;
        if (bl != bl2) {
            this.targetVisibleTicks = 0;
        }

        if (bl) {
            this.targetVisibleTicks++;
        } else {
            this.targetVisibleTicks--;
        }

        if (!(d > this.maxDistance) && this.targetVisibleTicks >= 20) {
            this.mobEntity.getNavigation().stop();
        } else {
            this.mobEntity.getNavigation().moveTo(this.f_7312224, this.speed);
        }

        this.mobEntity.getLookControl().setLookatValues(this.f_7312224, 30.0F, 30.0F);
        if (this.mobEntity.isUsingItem()) {
            if (!bl && this.targetVisibleTicks < -60) {
                this.mobEntity.clearItemInUse();
            } else if (bl) {
                int i = this.mobEntity.getTicksUsingItem();
                if (i >= 20) {
                    this.mobEntity.clearItemInUse();
                    this.mobEntity.doRangedAttack(this.f_7312224, BowItem.getPower(i));
                    this.attackCountdown = this.attackInterval;
                }
            }
        } else if (--this.attackCountdown <= 0 && this.targetVisibleTicks >= -60) {
            this.mobEntity.setHandInUse(InteractionHand.MAIN_HAND);
        }
    }
}

