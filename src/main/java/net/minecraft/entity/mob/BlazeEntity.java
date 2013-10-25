package net.minecraft.entity.mob;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class BlazeEntity extends HostileEntity {
    private float eyeOffset = 0.5F;
    private int eyeOffsetCooldown;
    private int field_3916;

    public BlazeEntity(World var1) {
        super(var1);
        this.isFireImmune = true;
        this.experiencePoints = 10;
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(6.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, new Byte((byte)0));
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
    public int getLightmapCoordinates(float var1) {
        return 15728880;
    }

    @Override
    public float getBrightnessAtEyes(float var1) {
        return 1.0F;
    }

    @Override
    public void tickMovement() {
        if (!this.world.isClient) {
            if (this.tickFire()) {
                this.damage(DamageSource.DROWN, 1.0F);
            }

            this.eyeOffsetCooldown--;
            if (this.eyeOffsetCooldown <= 0) {
                this.eyeOffsetCooldown = 100;
                this.eyeOffset = 0.5F + (float)this.random.nextGaussian() * 3.0F;
            }

            if (this.method_2691() != null && this.method_2691().y + this.method_2691().getEyeHeight() > this.y + this.getEyeHeight() + this.eyeOffset) {
                this.velocityY = this.velocityY + (0.3F - this.velocityY) * 0.3F;
            }
        }

        if (this.random.nextInt(24) == 0) {
            this.world.playSound(this.x + 0.5, this.y + 0.5, this.z + 0.5, "fire.fire", 1.0F + this.random.nextFloat(), this.random.nextFloat() * 0.7F + 0.3F);
        }

        if (!this.onGround && this.velocityY < 0.0) {
            this.velocityY *= 0.6;
        }

        for (int var1 = 0; var1 < 2; var1++) {
            this.world
                .spawnParticle(
                    "largesmoke",
                    this.x + (this.random.nextDouble() - 0.5) * this.width,
                    this.y + this.random.nextDouble() * this.height,
                    this.z + (this.random.nextDouble() - 0.5) * this.width,
                    0.0,
                    0.0,
                    0.0
                );
        }

        super.tickMovement();
    }

    @Override
    protected void method_2685(Entity var1, float var2) {
        if (this.field_6745 <= 0 && var2 < 2.0F && var1.boundingBox.maxY > this.boundingBox.minY && var1.boundingBox.minY < this.boundingBox.maxY) {
            this.field_6745 = 20;
            this.tryAttack(var1);
        } else if (var2 < 30.0F) {
            double var3 = var1.x - this.x;
            double var5 = var1.boundingBox.minY + var1.height / 2.0F - (this.y + this.height / 2.0F);
            double var7 = var1.z - this.z;
            if (this.field_6745 == 0) {
                this.field_3916++;
                if (this.field_3916 == 1) {
                    this.field_6745 = 60;
                    this.setFireActive(true);
                } else if (this.field_3916 <= 4) {
                    this.field_6745 = 6;
                } else {
                    this.field_6745 = 100;
                    this.field_3916 = 0;
                    this.setFireActive(false);
                }

                if (this.field_3916 > 1) {
                    float var9 = MathHelper.sqrt(var2) * 0.5F;
                    this.world.dispatchEvent(null, 1009, (int)this.x, (int)this.y, (int)this.z, 0);

                    for (int var10 = 0; var10 < 1; var10++) {
                        SmallFireballEntity var11 = new SmallFireballEntity(
                            this.world, this, var3 + this.random.nextGaussian() * var9, var5, var7 + this.random.nextGaussian() * var9
                        );
                        var11.y = this.y + this.height / 2.0F + 0.5;
                        this.world.spawnEntity(var11);
                    }
                }
            }

            this.yaw = (float)(Math.atan2(var7, var3) * 180.0 / (float) Math.PI) - 90.0F;
            this.field_3416 = true;
        }
    }

    @Override
    protected void method_2490(float var1) {
    }

    @Override
    protected Item getDefaultDrop() {
        return Items.BLAZE_ROD;
    }

    @Override
    public boolean isOnFire() {
        return this.isFireActive();
    }

    @Override
    protected void dropLoot(boolean var1, int var2) {
        if (var1) {
            int var3 = this.random.nextInt(2 + var2);

            for (int var4 = 0; var4 < var3; var4++) {
                this.dropItem(Items.BLAZE_ROD, 1);
            }
        }
    }

    public boolean isFireActive() {
        return (this.dataTracker.getByte(16) & 1) != 0;
    }

    public void setFireActive(boolean var1) {
        byte var2 = this.dataTracker.getByte(16);
        if (var1) {
            var2 = (byte)(var2 | 1);
        } else {
            var2 = (byte)(var2 & -2);
        }

        this.dataTracker.setProperty(16, var2);
    }

    @Override
    protected boolean method_3087() {
        return true;
    }
}

