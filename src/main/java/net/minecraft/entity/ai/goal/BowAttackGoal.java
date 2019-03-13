package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.monster.RangedAttackMob;
import net.minecraft.entity.projectile.ProjectileUtils;
import net.minecraft.item.BowItem;
import net.minecraft.item.Items;

public class BowAttackGoal<T extends MonsterEntity & RangedAttackMob> extends Goal {
    private final T mobEntity;
    private final double speed;
    private int attackInterval;
    private final float maxDistance;
    private int attackCountdown = -1;
    private int targetVisibleTicks;
    private boolean f_89236996;
    private boolean f_97732499;
    private int f_88048660 = -1;

    public BowAttackGoal(T monsterEntity, double d, int i, float f) {
        this.mobEntity = monsterEntity;
        this.speed = d;
        this.attackInterval = i;
        this.maxDistance = f * f;
        this.setControls(EnumSet.of(Goal.C_33472295.MOVE, Goal.C_33472295.LOOK));
    }

    public void setAttackInterval(int i) {
        this.attackInterval = i;
    }

    @Override
    public boolean canStart() {
        return this.mobEntity.getAttackTarget() == null ? false : this.canDoRangedAttack();
    }

    protected boolean canDoRangedAttack() {
        return this.mobEntity.m_43128918(Items.BOW);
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
        super.stop();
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
                this.f_88048660++;
            } else {
                this.mobEntity.getNavigation().moveTo(livingEntity, this.speed);
                this.f_88048660 = -1;
            }

            if (this.f_88048660 >= 20) {
                if (this.mobEntity.getRandom().nextFloat() < 0.3) {
                    this.f_89236996 = !this.f_89236996;
                }

                if (this.mobEntity.getRandom().nextFloat() < 0.3) {
                    this.f_97732499 = !this.f_97732499;
                }

                this.f_88048660 = 0;
            }

            if (this.f_88048660 > -1) {
                if (d > this.maxDistance * 0.75F) {
                    this.f_97732499 = false;
                } else if (d < this.maxDistance * 0.25F) {
                    this.f_97732499 = true;
                }

                this.mobEntity.getMovementControl().strafe(this.f_97732499 ? -0.5F : 0.5F, this.f_89236996 ? 0.5F : -0.5F);
                this.mobEntity.lookAt(livingEntity, 30.0F, 30.0F);
            } else {
                this.mobEntity.getLookControl().setLookatValues(livingEntity, 30.0F, 30.0F);
            }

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
                this.mobEntity.setHandInUse(ProjectileUtils.m_40931483(this.mobEntity, Items.BOW));
            }
        }
    }
}

