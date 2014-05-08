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
    private AnimalEntity animal;
    World world;
    private AnimalEntity mate;
    int breedTimer;
    double speedModifier;

    public AnimalBreedGoal(AnimalEntity var1, double var2) {
        this.animal = var1;
        this.world = var1.world;
        this.speedModifier = var2;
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
        float var1 = 8.0F;
        List var2 = this.world.getEntitiesOfType(this.animal.getClass(), this.animal.getShape().grown(var1, var1, var1));
        double var3 = Double.MAX_VALUE;
        AnimalEntity var5 = null;

        for (AnimalEntity var7 : var2) {
            if (this.animal.canBreedWith(var7) && this.animal.squaredDistanceTo(var7) < var3) {
                var5 = var7;
                var3 = this.animal.squaredDistanceTo(var7);
            }
        }

        return var5;
    }

    private void breed() {
        PassiveEntity var1 = this.animal.makeChild(this.mate);
        if (var1 != null) {
            PlayerEntity var2 = this.animal.getLoveCausingPlayer();
            if (var2 == null && this.mate.getLoveCausingPlayer() != null) {
                var2 = this.mate.getLoveCausingPlayer();
            }

            if (var2 != null) {
                var2.incrementStat(Stats.ANIMALS_BRED);
                if (this.animal instanceof CowEntity) {
                    var2.incrementStat(Achievements.BREED_COW);
                }
            }

            this.animal.setBreedingAge(6000);
            this.mate.setBreedingAge(6000);
            this.animal.resetLoveTicks();
            this.mate.resetLoveTicks();
            var1.setBreedingAge(-24000);
            var1.setPositionAndAngles(this.animal.x, this.animal.y, this.animal.z, 0.0F, 0.0F);
            this.world.addEntity(var1);
            Random var3 = this.animal.getRandom();

            for (int var4 = 0; var4 < 7; var4++) {
                double var5 = var3.nextGaussian() * 0.02;
                double var7 = var3.nextGaussian() * 0.02;
                double var9 = var3.nextGaussian() * 0.02;
                this.world
                    .addParticle(
                        ParticleType.HEART,
                        this.animal.x + var3.nextFloat() * this.animal.width * 2.0F - this.animal.width,
                        this.animal.y + 0.5 + var3.nextFloat() * this.animal.height,
                        this.animal.z + var3.nextFloat() * this.animal.width * 2.0F - this.animal.width,
                        var5,
                        var7,
                        var9
                    );
            }

            if (this.world.getGameRules().getBoolean("doMobLoot")) {
                this.world.addEntity(new ExperienceOrbEntity(this.world, this.animal.x, this.animal.y, this.animal.z, var3.nextInt(7) + 1));
            }
        }
    }
}

