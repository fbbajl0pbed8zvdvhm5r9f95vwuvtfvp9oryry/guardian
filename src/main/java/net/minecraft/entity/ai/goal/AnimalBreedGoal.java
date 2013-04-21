package net.minecraft.entity.ai.goal;

import java.util.List;
import java.util.Random;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.world.World;

public class AnimalBreedGoal extends Goal {
    private AnimalEntity animal;
    World world;
    private AnimalEntity mate;
    int breedTimer = 0;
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
        List var2 = this.world.getEntitiesOfType(this.animal.getClass(), this.animal.shape.grown(var1, var1, var1));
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
            this.animal.setBreedingAge(6000);
            this.mate.setBreedingAge(6000);
            this.animal.resetLoveTicks();
            this.mate.resetLoveTicks();
            var1.setBreedingAge(-24000);
            var1.setPositionAndAngles(this.animal.x, this.animal.y, this.animal.z, 0.0F, 0.0F);
            this.world.addEntity(var1);
            Random var2 = this.animal.getRandom();

            for (int var3 = 0; var3 < 7; var3++) {
                double var4 = var2.nextGaussian() * 0.02;
                double var6 = var2.nextGaussian() * 0.02;
                double var8 = var2.nextGaussian() * 0.02;
                this.world
                    .addParticle(
                        "heart",
                        this.animal.x + var2.nextFloat() * this.animal.width * 2.0F - this.animal.width,
                        this.animal.y + 0.5 + var2.nextFloat() * this.animal.height,
                        this.animal.z + var2.nextFloat() * this.animal.width * 2.0F - this.animal.width,
                        var4,
                        var6,
                        var8
                    );
            }

            this.world.addEntity(new ExperienceOrbEntity(this.world, this.animal.x, this.animal.y, this.animal.z, var2.nextInt(7) + 1));
        }
    }
}

