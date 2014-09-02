package net.minecraft.entity.ai.goal;

import java.util.List;
import java.util.Random;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;

public class BreedGoal extends Goal {
    private AnimalEntity animal;
    World world;
    private AnimalEntity mate;
    int timer;
    double chance;

    public BreedGoal(AnimalEntity var1, double var2) {
        this.animal = var1;
        this.world = var1.world;
        this.chance = var2;
        this.setCategoryBits(3);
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
        return this.mate.isAlive() && this.mate.isInLove() && this.timer < 60;
    }

    @Override
    public void stop() {
        this.mate = null;
        this.timer = 0;
    }

    @Override
    public void tick() {
        this.animal.getLookControl().lookAt(this.mate, 10.0F, this.animal.getLookPitchSpeed());
        this.animal.getNavigation().startMovingTo(this.mate, this.chance);
        this.timer++;
        if (this.timer >= 60 && this.animal.squaredDistanceTo(this.mate) < 9.0) {
            this.breed();
        }
    }

    private AnimalEntity findMate() {
        float var1 = 8.0F;
        List var2 = this.world.getEntitiesInBox(this.animal.getClass(), this.animal.getBoundingBox().expand(var1, var1, var1));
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
        PassiveEntity var1 = this.animal.breed(this.mate);
        if (var1 != null) {
            PlayerEntity var2 = this.animal.getLovingPlayer();
            if (var2 == null && this.mate.getLovingPlayer() != null) {
                var2 = this.mate.getLovingPlayer();
            }

            if (var2 != null) {
                var2.incrementStat(Stats.ANIMALS_BRED);
                if (this.animal instanceof CowEntity) {
                    var2.incrementStat(AchievementsAndCriterions.BREED_COW);
                }
            }

            this.animal.setAge(6000);
            this.mate.setAge(6000);
            this.animal.resetLoveTicks();
            this.mate.resetLoveTicks();
            var1.setAge(-24000);
            var1.refreshPositionAndAngles(this.animal.x, this.animal.y, this.animal.z, 0.0F, 0.0F);
            this.world.spawnEntity(var1);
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
                this.world.spawnEntity(new ExperienceOrbEntity(this.world, this.animal.x, this.animal.y, this.animal.z, var3.nextInt(7) + 1));
            }
        }
    }
}

