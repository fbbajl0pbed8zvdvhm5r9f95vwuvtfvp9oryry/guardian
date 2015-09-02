package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.Items;
import net.minecraft.world.InteractionHand;

public class BowAttackGoal extends Goal {
    private final SkeletonEntity mobEntity;
    private final double speed;
    private final int attackInterval;
    private final float maxDistance;
    private int attackCountdown = -1;
    private int targetVisibleTicks;

    public BowAttackGoal(SkeletonEntity skeletonEntity, double d, int i, float f) {
        this.mobEntity = skeletonEntity;
        this.speed = d;
        this.attackInterval = i;
        this.maxDistance = f * f;
        this.setControls(3);
    }

    @Override
    public boolean canStart() {
        return this.mobEntity.getAttackTarget() == null ? false : this.canDoRangedAttack();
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
        this.targetVisibleTicks = 0;
        this.attackCountdown = -1;
        this.mobEntity.clearItemInUse();
    }

    @Override
    public void tick() {
        LivingEntity livingEntity = this.mobEntity.getAttackTarget();
        if (livingEntity != null) {
            double d = this.mobEntity.squaredDistanceTo(livingEntity.x, livingEntity.getShape().minY, livingEntity.z);
            boolean bl = this.mobEntity.getMobVisibilityCache().canSee(livingEntity);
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
                this.mobEntity.getNavigation().moveTo(livingEntity, this.speed);
            }

            this.mobEntity.getLookControl().setLookatValues(livingEntity, 30.0F, 30.0F);
            if (this.mobEntity.isUsingItem()) {
                if (!bl && this.targetVisibleTicks < -60) {
                    this.mobEntity.clearItemInUse();
                } else if (bl) {
                    int i = this.mobEntity.getTicksUsingItem();
                    if (i >= 20) {
                        this.mobEntity.clearItemInUse();
                        this.mobEntity.doRangedAttack(livingEntity, BowItem.getPower(i));
                        this.attackCountdown = this.attackInterval;
                    }
                }
            } else if (--this.attackCountdown <= 0 && this.targetVisibleTicks >= -60) {
                this.mobEntity.setHandInUse(InteractionHand.MAIN_HAND);
            }
        }
    }
}

