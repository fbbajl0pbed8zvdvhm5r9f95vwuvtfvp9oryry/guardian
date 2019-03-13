package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.world.BlockView;

public class AttackGoal extends Goal {
    private final BlockView world;
    private final MobEntity mob;
    private LivingEntity target;
    private int cooldown;

    public AttackGoal(MobEntity mobEntity) {
        this.mob = mobEntity;
        this.world = mobEntity.world;
        this.setControls(EnumSet.of(Goal.C_6614172.f_0740888, Goal.C_6614172.f_7007310));
    }

    @Override
    public boolean canStart() {
        LivingEntity livingEntity = this.mob.getAttackTarget();
        if (livingEntity == null) {
            return false;
        }

        this.target = livingEntity;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        if (!this.target.isAlive()) {
            return false;
        } else {
            return this.mob.squaredDistanceTo(this.target) > 225.0 ? false : !this.mob.getNavigation().isDone() || this.canStart();
        }
    }

    @Override
    public void stop() {
        this.target = null;
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        this.mob.getLookControl().setLookatValues(this.target, 30.0F, 30.0F);
        double d = this.mob.m_2698934() * 2.0F * (this.mob.m_2698934() * 2.0F);
        double e = this.mob.squaredDistanceTo(this.target.x, this.target.getShape().minY, this.target.z);
        double f = 0.8;
        if (e > d && e < 16.0) {
            f = 1.33;
        } else if (e < 225.0) {
            f = 0.6;
        }

        this.mob.getNavigation().moveTo(this.target, f);
        this.cooldown = Math.max(this.cooldown - 1, 0);
        if (!(e > d)) {
            if (this.cooldown <= 0) {
                this.cooldown = 20;
                this.mob.tryDamage(this.target);
            }
        }
    }
}

