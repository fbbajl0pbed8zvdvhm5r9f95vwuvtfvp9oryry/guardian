package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.unmapped.C_33411697;
import net.minecraft.world.World;

public class AnimalBreedGoal extends Goal {
    private static final C_33411697 f_75336954 = new C_33411697().m_19840068(8.0).m_43016773().m_80974451().m_64308598();
    protected final AnimalEntity animal;
    private final Class<? extends AnimalEntity> animalClass;
    protected final World world;
    protected AnimalEntity mate;
    private int breedTimer;
    private final double speedModifier;

    public AnimalBreedGoal(AnimalEntity animalEntity, double d) {
        this(animalEntity, d, (Class<? extends AnimalEntity>)animalEntity.getClass());
    }

    public AnimalBreedGoal(AnimalEntity animalEntity, double d, Class<? extends AnimalEntity> class_) {
        this.animal = animalEntity;
        this.world = animalEntity.world;
        this.animalClass = class_;
        this.speedModifier = d;
        this.setControls(EnumSet.of(Goal.C_33472295.MOVE, Goal.C_33472295.LOOK));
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

    @Nullable
    private AnimalEntity findMate() {
        List<AnimalEntity> list = this.world.m_20074467(this.animalClass, f_75336954, this.animal, this.animal.getShape().expand(8.0));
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

    protected void breed() {
        PassiveEntity passiveEntity = this.animal.makeChild(this.mate);
        if (passiveEntity != null) {
            ServerPlayerEntity serverPlayerEntity = this.animal.getLoveCausingPlayer();
            if (serverPlayerEntity == null && this.mate.getLoveCausingPlayer() != null) {
                serverPlayerEntity = this.mate.getLoveCausingPlayer();
            }

            if (serverPlayerEntity != null) {
                serverPlayerEntity.incrementStat(Stats.ANIMALS_BRED);
                CriterionTriggers.BRED_ANIMALS.run(serverPlayerEntity, this.animal, this.mate, passiveEntity);
            }

            this.animal.setBreedingAge(6000);
            this.mate.setBreedingAge(6000);
            this.animal.resetLoveTicks();
            this.mate.resetLoveTicks();
            passiveEntity.setBreedingAge(-24000);
            passiveEntity.setPositionAndAngles(this.animal.x, this.animal.y, this.animal.z, 0.0F, 0.0F);
            this.world.addEntity(passiveEntity);
            Random random = this.animal.getRandom();
            this.m_78578309(random);
            if (this.world.getGameRules().getBoolean("doMobLoot")) {
                this.world.addEntity(new ExperienceOrbEntity(this.world, this.animal.x, this.animal.y, this.animal.z, random.nextInt(7) + 1));
            }
        }
    }

    protected void m_78578309(Random random) {
        for (int i = 0; i < 7; i++) {
            double d = random.nextGaussian() * 0.02;
            double e = random.nextGaussian() * 0.02;
            double f = random.nextGaussian() * 0.02;
            double g = random.nextDouble() * this.animal.m_64705399() * 2.0 - this.animal.m_64705399();
            double h = 0.5 + random.nextDouble() * this.animal.m_94915055();
            double j = random.nextDouble() * this.animal.m_64705399() * 2.0 - this.animal.m_64705399();
            this.world.addParticle(ParticleTypes.HEART, this.animal.x + g, this.animal.y + h, this.animal.z + j, d, e, f);
        }
    }
}

