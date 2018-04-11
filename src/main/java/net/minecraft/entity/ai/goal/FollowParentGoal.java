package net.minecraft.entity.ai.goal;

import java.util.List;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;

public class FollowParentGoal extends Goal {
    private final AnimalEntity childAnimal;
    private AnimalEntity parentAnimalEntity;
    private final double speed;
    private int delay;

    public FollowParentGoal(AnimalEntity animalEntity, double d) {
        this.childAnimal = animalEntity;
        this.speed = d;
    }

    @Override
    public boolean canStart() {
        if (this.childAnimal.getBreedingAge() >= 0) {
            return false;
        }

        List<AnimalEntity> list = this.childAnimal
            .world
            .getEntitiesOfType((Class<? extends AnimalEntity>)this.childAnimal.getClass(), this.childAnimal.getShape().grown(8.0, 4.0, 8.0));
        AnimalEntity animalEntity = null;
        double d = Double.MAX_VALUE;

        for (AnimalEntity animalEntity2 : list) {
            if (animalEntity2.getBreedingAge() >= 0) {
                double e = this.childAnimal.squaredDistanceTo(animalEntity2);
                if (!(e > d)) {
                    d = e;
                    animalEntity = animalEntity2;
                }
            }
        }

        if (animalEntity == null) {
            return false;
        }

        if (d < 9.0) {
            return false;
        }

        this.parentAnimalEntity = animalEntity;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        if (this.childAnimal.getBreedingAge() >= 0) {
            return false;
        }

        if (!this.parentAnimalEntity.isAlive()) {
            return false;
        }

        double d = this.childAnimal.squaredDistanceTo(this.parentAnimalEntity);
        return !(d < 9.0) && !(d > 256.0);
    }

    @Override
    public void start() {
        this.delay = 0;
    }

    @Override
    public void stop() {
        this.parentAnimalEntity = null;
    }

    @Override
    public void tick() {
        if (--this.delay <= 0) {
            this.delay = 10;
            this.childAnimal.getNavigation().moveTo(this.parentAnimalEntity, this.speed);
        }
    }
}

