package net.minecraft.entity.living.mob.monster;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class BlazeEntity extends MonsterEntity {
    private float eyeOffset = 0.5F;
    private int eyeOffsetCooldown;
    private int fireActivation;

    public BlazeEntity(World var1) {
        super(var1);
        this.immuneToFire = true;
        this.xpDrop = 10;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(6.0);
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
        if (!this.world.isMultiplayer) {
            if (this.isInWaterOrRain()) {
                this.takeDamage(DamageSource.DROWN, 1.0F);
            }

            this.eyeOffsetCooldown--;
            if (this.eyeOffsetCooldown <= 0) {
                this.eyeOffsetCooldown = 100;
                this.eyeOffset = 0.5F + (float)this.random.nextGaussian() * 3.0F;
            }

            if (this.getWalkTarget() != null && this.getWalkTarget().y + this.getWalkTarget().getEyeHeight() > this.y + this.getEyeHeight() + this.eyeOffset) {
                this.velocityY = this.velocityY + (0.3F - this.velocityY) * 0.3F;
            }
        }

        if (this.random.nextInt(24) == 0) {
            this.world
                .playSound(
                    this.x + 0.5,
                    this.y + 0.5,
                    this.z + 0.5,
                    "fire.fire",
                    1.0F + this.random.nextFloat(),
                    this.random.nextFloat() * 0.7F + 0.3F,
                    SoundCategory.MOBS
                );
        }

        if (!this.onGround && this.velocityY < 0.0) {
            this.velocityY *= 0.6;
        }

        for (int var1 = 0; var1 < 2; var1++) {
            this.world
                .addParticle(
                    "largesmoke",
                    this.x + (this.random.nextDouble() - 0.5) * this.width,
                    this.y + this.random.nextDouble() * this.height,
                    this.z + (this.random.nextDouble() - 0.5) * this.width,
                    0.0,
                    0.0,
                    0.0
                );
        }

        super.mobTick();
    }

    @Override
    protected void targetInSight(Entity var1, float var2) {
        if (this.attackTimer <= 0 && var2 < 2.0F && var1.shape.maxY > this.shape.minY && var1.shape.minY < this.shape.maxY) {
            this.attackTimer = 20;
            this.tryDamage(var1);
        } else if (var2 < 30.0F) {
            double var3 = var1.x - this.x;
            double var5 = var1.shape.minY + var1.height / 2.0F - (this.y + this.height / 2.0F);
            double var7 = var1.z - this.z;
            if (this.attackTimer == 0) {
                this.fireActivation++;
                if (this.fireActivation == 1) {
                    this.attackTimer = 60;
                    this.setFireActive(true);
                } else if (this.fireActivation <= 4) {
                    this.attackTimer = 6;
                } else {
                    this.attackTimer = 100;
                    this.fireActivation = 0;
                    this.setFireActive(false);
                }

                if (this.fireActivation > 1) {
                    float var9 = MathHelper.sqrt(var2) * 0.5F;
                    this.world.doEvent(null, 1009, (int)this.x, (int)this.y, (int)this.z, 0);

                    for (int var10 = 0; var10 < 1; var10++) {
                        SmallFireballEntity var11 = new SmallFireballEntity(
                            this.world, this, var3 + this.random.nextGaussian() * var9, var5, var7 + this.random.nextGaussian() * var9
                        );
                        var11.y = this.y + this.height / 2.0F + 0.5;
                        this.world.addEntity(var11);
                    }
                }
            }

            this.yaw = (float)(Math.atan2(var7, var3) * 180.0 / (float) Math.PI) - 90.0F;
            this.stoppedMoving = true;
        }
    }

    @Override
    protected void takeFallDamage(float var1) {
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

