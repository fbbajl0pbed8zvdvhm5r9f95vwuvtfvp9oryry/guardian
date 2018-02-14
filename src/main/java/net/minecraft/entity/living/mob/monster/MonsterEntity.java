package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public abstract class MonsterEntity extends PathFinderMobEntity implements Monster {
    protected MonsterEntity(EntityType<?> entityType, World world) {
        super(entityType, world);
        this.xpDrop = 5;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.MOBS;
    }

    @Override
    public void mobTick() {
        this.updateArmSwing();
        float f = this.getBrightness();
        if (f > 0.5F) {
            this.farFromPlayerTicks += 2;
        }

        super.mobTick();
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.world.isClient && this.world.getDifficulty() == Difficulty.PEACEFUL) {
            this.remove();
        }
    }

    @Override
    protected SoundEvent getSwimSound() {
        return SoundEvents.ENTITY_HOSTILE_SWIM;
    }

    @Override
    protected SoundEvent getSplashSound() {
        return SoundEvents.ENTITY_HOSTILE_SPLASH;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        return this.isInvulnerable(damageSource) ? false : super.takeDamage(damageSource, f);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_HOSTILE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_HOSTILE_DEATH;
    }

    @Override
    protected SoundEvent getFallSound(int i) {
        return i > 4 ? SoundEvents.ENTITY_HOSTILE_BIG_FALL : SoundEvents.ENTITY_HOSTILE_SMALL_FALL;
    }

    @Override
    public float getPathfindingFavor(BlockPos blockPos) {
        return 0.5F - this.world.getBrightness(blockPos);
    }

    protected boolean canSpawnAtLightLevel() {
        BlockPos blockPos = new BlockPos(this.x, this.getShape().minY, this.z);
        if (this.world.getLight(LightType.SKY, blockPos) > this.random.nextInt(32)) {
            return false;
        }

        int i = this.world.getRawBrightness(blockPos);
        if (this.world.isThundering()) {
            int j = this.world.getAmbientDarkness();
            this.world.setAmbientDarkness(10);
            i = this.world.getRawBrightness(blockPos);
            this.world.setAmbientDarkness(j);
        }

        return i <= this.random.nextInt(8);
    }

    @Override
    public boolean canSpawn() {
        return this.world.getDifficulty() != Difficulty.PEACEFUL && this.canSpawnAtLightLevel() && super.canSpawn();
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttributes().register(EntityAttributes.ATTACK_DAMAGE);
    }

    @Override
    protected boolean isGrownUp() {
        return true;
    }

    public boolean isAngryAt(PlayerEntity playerEntity) {
        return true;
    }
}

