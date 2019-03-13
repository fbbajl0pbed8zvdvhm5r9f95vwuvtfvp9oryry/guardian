package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.CreeperEntity;

public class CreeperIgniteGoal extends Goal {
    private final CreeperEntity creeper;
    private LivingEntity target;

    public CreeperIgniteGoal(CreeperEntity creeperEntity) {
        this.creeper = creeperEntity;
        this.setControls(EnumSet.of(Goal.C_6614172.f_0740888));
    }

    @Override
    public boolean canStart() {
        LivingEntity livingEntity = this.creeper.getAttackTarget();
        return this.creeper.getFuseDirection() > 0 || livingEntity != null && this.creeper.squaredDistanceTo(livingEntity) < 9.0;
    }

    @Override
    public void start() {
        this.creeper.getNavigation().stop();
        this.target = this.creeper.getAttackTarget();
    }

    @Override
    public void stop() {
        this.target = null;
    }

    @Override
    public void tick() {
        if (this.target == null) {
            this.creeper.setFuseDirection(-1);
        } else if (this.creeper.squaredDistanceTo(this.target) > 49.0) {
            this.creeper.setFuseDirection(-1);
        } else if (!this.creeper.getMobVisibilityCache().canSee(this.target)) {
            this.creeper.setFuseDirection(-1);
        } else {
            this.creeper.setFuseDirection(1);
        }
    }
}

