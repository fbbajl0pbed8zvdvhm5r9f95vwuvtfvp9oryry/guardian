package net.minecraft.entity.living.mob.monster;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.world.World;

public class BlazeEntity extends MonsterEntity {
    private float eyeOffset = 0.5F;
    private int fireActivation;

    public BlazeEntity(World var1) {
        super(var1);
        this.immuneToFire = true;
        this.xpDrop = 10;
        this.goalSelector.addGoal(4, new BlazeEntity__AttackGoal(this));
        this.goalSelector.addGoal(5, new WanderThroughVillageGoal(this, 1.0));
        this.goalSelector.addGoal(7, new WanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this, true));
        this.targetSelector.addGoal(2, new ActiveTargetGoal(this, PlayerEntity.class, true));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(6.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.23F);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(48.0);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(16, new Byte((byte)0));
    }

    @Override
    protected String getAmbientSound() {
        return "mob.blaze.breathe";
    }

    @Override
    protected String getHurtSound() {
        return "mob.blaze.hit";
    }

    @Override
    protected String getDeathSound() {
        return "mob.blaze.death";
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightLevel(float var1) {
        return 15728880;
    }

    @Override
    public float getBrightness(float var1) {
        return 1.0F;
    }

    @Override
    public void mobTick() {
        if (!this.onGround && this.velocityY < 0.0) {
            this.velocityY *= 0.6;
        }

        if (this.world.isClient) {
            if (this.random.nextInt(24) == 0 && !this.isSilent()) {
                this.world
                    .playSound(
                        this.x + 0.5, this.y + 0.5, this.z + 0.5, "fire.fire", 1.0F + this.random.nextFloat(), this.random.nextFloat() * 0.7F + 0.3F, false
                    );
            }

            for (int var1 = 0; var1 < 2; var1++) {
                this.world
                    .addParticle(
                        ParticleType.SMOKE_LARGE,
                        this.x + (this.random.nextDouble() - 0.5) * this.width,
                        this.y + this.random.nextDouble() * this.height,
                        this.z + (this.random.nextDouble() - 0.5) * this.width,
                        0.0,
                        0.0,
                        0.0
                    );
            }
        }

        super.mobTick();
    }

    @Override
    protected void mobAiTick() {
        if (this.isInWaterOrRain()) {
            this.takeDamage(DamageSource.DROWN, 1.0F);
        }

        this.fireActivation--;
        if (this.fireActivation <= 0) {
            this.fireActivation = 100;
            this.eyeOffset = 0.5F + (float)this.random.nextGaussian() * 3.0F;
        }

        LivingEntity var1 = this.getAttackTarget();
        if (var1 != null && var1.y + var1.getEyeHeight() > this.y + this.getEyeHeight() + this.eyeOffset) {
            this.velocityY = this.velocityY + (0.3F - this.velocityY) * 0.3F;
            this.velocityDirty = true;
        }

        super.mobAiTick();
    }

    @Override
    public void takeFallDamage(float var1, float var2) {
    }

    @Override
    protected Item getDropItem() {
        return Items.BLAZE_ROD;
    }

    @Override
    public boolean isOnFire() {
        return this.isFireActive();
    }

    @Override
    protected void dropItems(boolean var1, int var2) {
        if (var1) {
            int var3 = this.random.nextInt(2 + var2);

            for (int var4 = 0; var4 < var3; var4++) {
                this.dropItem(Items.BLAZE_ROD, 1);
            }
        }
    }

    public boolean isFireActive() {
        return (this.syncedData.getByte(16) & 1) != 0;
    }

    public void setFireActive(boolean var1) {
        byte var2 = this.syncedData.getByte(16);
        if (var1) {
            var2 = (byte)(var2 | 1);
        } else {
            var2 = (byte)(var2 & -2);
        }

        this.syncedData.update(16, var2);
    }

    @Override
    protected boolean canSpawnAtLightLevel() {
        return true;
    }
}

