package net.minecraft.entity.ai.goal;

import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;

public class ZombieAttackGoal extends MeleeAttackGoal {
    private final ZombieEntity zombie;

    public ZombieAttackGoal(ZombieEntity zombieEntity, Class<? extends Entity> class_, double d, boolean bl) {
        super(zombieEntity, class_, d, bl);
        this.zombie = zombieEntity;
    }

    @Override
    public void start() {
        super.start();
        this.zombie.setAggressive(true);
    }

    @Override
    public void stop() {
        super.stop();
        this.zombie.setAggressive(false);
    }
}

