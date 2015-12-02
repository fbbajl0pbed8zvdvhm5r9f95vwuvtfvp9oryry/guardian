package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.mob.monster.ZombieEntity;

public class ZombieAttackGoal extends MeleeAttackGoal {
    private final ZombieEntity zombie;
    private int ticks;

    public ZombieAttackGoal(ZombieEntity zombieEntity, double d, boolean bl) {
        super(zombieEntity, d, bl);
        this.zombie = zombieEntity;
    }

    @Override
    public void start() {
        super.start();
        this.ticks = 0;
    }

    @Override
    public void stop() {
        super.stop();
        this.zombie.setAggressive(false);
    }

    @Override
    public void tick() {
        super.tick();
        this.ticks++;
        if (this.ticks >= 5 && this.attackCooldown < 10) {
            this.zombie.setAggressive(true);
        } else {
            this.zombie.setAggressive(false);
        }
    }
}

