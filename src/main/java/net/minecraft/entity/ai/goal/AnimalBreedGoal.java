package net.minecraft.entity.ai.goal;

import java.util.List;
import java.util.Random;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.passive.animal.CowEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.stat.Stats;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.world.World;

public class AnimalBreedGoal extends Goal {
    private final AnimalEntity animal;
    private final Class<? extends AnimalEntity> animalClass;
    World world;
    private AnimalEntity mate;
    int breedTimer;
    double speedModifier;

    public AnimalBreedGoal(AnimalEntity animalEntity, double d) {
        this(animalEntity, d, (Class<? extends AnimalEntity>)animalEntity.getClass());
    }

    public AnimalBreedGoal(AnimalEntity animalEntity, double d, Class<? extends AnimalEntity> class_) {
        this.animal = animalEntity;
        this.world = animalEntity.world;
        this.animalClass = class_;
        this.speedModifier = d;
        this.setControls(3);
    }

    @Override
    public boolean canStart() {
        if (!this.animal.isInLove()) {
            return false;
        }

        this.mate = this.findMate();
        return this.mate != null;
    }

    @Override
    public boolean shouldContinue() {
        return this.mate.isAlive() && this.mate.isInLove() && this.breedTimer < 60;
    }

    @Override
    public void stop() {
        this.mate = null;
        this.breedTimer = 0;
    }

    @Override
    public void tick() {
        this.animal.getLookControl().setLookatValues(this.mate, 10.0F, this.animal.getLookPitchSpeed());
        this.animal.getNavigation().moveTo(this.mate, this.speedModifier);
        this.breedTimer++;
        if (this.breedTimer >= 60 && this.animal.squaredDistanceTo(this.mate) < 9.0) {
            this.breed();
        }
    }

    private AnimalEntity findMate() {
        List<AnimalEntity> list = this.world.getEntitiesOfType(this.animalClass, this.animal.getShape().expand(8.0));
        double d = Double.MAX_VALUE;
        AnimalEntity animalEntity = null;

        for (AnimalEntity animalEntity2 : list) {
            if (this.animal.canBreedWith(animalEntity2) && this.animal.squaredDistanceTo(animalEntity2) < d) {
                animalEntity = animalEntity2;
                d = this.animal.squaredDistanceTo(animalEntity2);
            }
        }

        return animalEntity;
    }

    private void breed() {
        PassiveEntity passiveEntity = this.animal.makeChild(this.mate);
        if (passiveEntity != null) {
            PlayerEntity playerEntity = this.animal.getLoveCausingPlayer();
            if (playerEntity == null && this.mate.getLoveCausingPlayer() != null) {
                playerEntity = this.mate.getLoveCausingPlayer();
            }

            if (playerEntity != null) {
                playerEntity.incrementStat(Stats.ANIMALS_BRED);
                if (this.animal instanceof CowEntity) {
                    playerEntity.incrementStat(Achievements.BREED_COW);
                }
            }

            this.animal.setBreedingAge(6000);
            this.mate.setBreedingAge(6000);
            this.animal.resetLoveTicks();
            this.mate.resetLoveTicks();
            passiveEntity.setBreedingAge(-24000);
            passiveEntity.setPositionAndAngles(this.animal.x, this.animal.y, this.animal.z, 0.0F, 0.0F);
            this.world.addEntity(passiveEntity);
            Random random = this.animal.getRandom();

            for (int i = 0; i < 7; i++) {
                double d = random.nextGaussian() * 0.02;
                double e = random.nextGaussian() * 0.02;
                double f = random.nextGaussian() * 0.02;
                double g = random.nextDouble() * this.animal.width * 2.0 - this.animal.width;
                double h = 0.5 + random.nextDouble() * this.animal.height;
                double j = random.nextDouble() * this.animal.width * 2.0 - this.animal.width;
                this.world.addParticle(ParticleType.HEART, this.animal.x + g, this.animal.y + h, this.animal.z + j, d, e, f);
            }

            if (this.world.getGameRules().getBoolean("doMobLoot")) {
                this.world.addEntity(new ExperienceOrbEntity(this.world, this.animal.x, this.animal.y, this.animal.z, random.nextInt(7) + 1));
            }
        }
    }
}

