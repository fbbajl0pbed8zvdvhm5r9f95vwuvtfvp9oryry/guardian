package net.minecraft.entity.thrown;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class EyeOfEnderEntity extends Entity {
    private double targetX;
    private double targetY;
    private double targetZ;
    private int lifespan;
    private boolean dropsItem;

    public EyeOfEnderEntity(World var1) {
        super(var1);
        this.setBounds(0.25F, 0.25F);
    }

    @Override
    protected void initDataTracker() {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double var1) {
        double var3 = this.getBoundingBox().getAverage() * 4.0;
        if (Double.isNaN(var3)) {
            var3 = 4.0;
        }

        var3 *= 64.0;
        return var1 < var3 * var3;
    }

    public EyeOfEnderEntity(World var1, double var2, double var4, double var6) {
        super(var1);
        this.lifespan = 0;
        this.setBounds(0.25F, 0.25F);
        this.updatePosition(var2, var4, var6);
    }

    /**
     * Sets where the eye will fly towards.
     * If close enough, it will fly directly towards it, otherwise, it will fly upwards, in the direction of the BlockPos.
     * 
     * @param pos the block the eye of ender is drawn towards
     */
    public void initTargetPos(BlockPos var1) {
        double var2 = var1.getX();
        int var4 = var1.getY();
        double var5 = var1.getZ();
        double var7 = var2 - this.x;
        double var9 = var5 - this.z;
        float var11 = MathHelper.sqrt(var7 * var7 + var9 * var9);
        if (var11 > 12.0F) {
            this.targetX = this.x + var7 / var11 * 12.0;
            this.targetZ = this.z + var9 / var11 * 12.0;
            this.targetY = this.y + 8.0;
        } else {
            this.targetX = var2;
            this.targetY = var4;
            this.targetZ = var5;
        }

        this.lifespan = 0;
        this.dropsItem = this.random.nextInt(5) > 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setVelocityClient(double var1, double var3, double var5) {
        this.velocityX = var1;
        this.velocityY = var3;
        this.velocityZ = var5;
        if (this.prevPitch == 0.0F && this.prevYaw == 0.0F) {
            float var7 = MathHelper.sqrt(var1 * var1 + var5 * var5);
            this.prevYaw = this.yaw = (float)(MathHelper.atan2(var1, var5) * 180.0 / (float) Math.PI);
            this.prevPitch = this.pitch = (float)(MathHelper.atan2(var3, var7) * 180.0 / (float) Math.PI);
        }
    }

    @Override
    public void tick() {
        this.prevTickX = this.x;
        this.prevTickY = this.y;
        this.prevTickZ = this.z;
        super.tick();
        this.x = this.x + this.velocityX;
        this.y = this.y + this.velocityY;
        this.z = this.z + this.velocityZ;
        float var1 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        this.yaw = (float)(MathHelper.atan2(this.velocityX, this.velocityZ) * 180.0 / (float) Math.PI);
        this.pitch = (float)(MathHelper.atan2(this.velocityY, var1) * 180.0 / (float) Math.PI);

        while (this.pitch - this.prevPitch < -180.0F) {
            this.prevPitch -= 360.0F;
        }

        while (this.pitch - this.prevPitch >= 180.0F) {
            this.prevPitch += 360.0F;
        }

        while (this.yaw - this.prevYaw < -180.0F) {
            this.prevYaw -= 360.0F;
        }

        while (this.yaw - this.prevYaw >= 180.0F) {
            this.prevYaw += 360.0F;
        }

        this.pitch = this.prevPitch + (this.pitch - this.prevPitch) * 0.2F;
        this.yaw = this.prevYaw + (this.yaw - this.prevYaw) * 0.2F;
        if (!this.world.isClient) {
            double var2 = this.targetX - this.x;
            double var4 = this.targetZ - this.z;
            float var6 = (float)Math.sqrt(var2 * var2 + var4 * var4);
            float var7 = (float)MathHelper.atan2(var4, var2);
            double var8 = var1 + (var6 - var1) * 0.0025;
            if (var6 < 1.0F) {
                var8 *= 0.8;
                this.velocityY *= 0.8;
            }

            this.velocityX = Math.cos(var7) * var8;
            this.velocityZ = Math.sin(var7) * var8;
            if (this.y < this.targetY) {
                this.velocityY = this.velocityY + (1.0 - this.velocityY) * 0.015F;
            } else {
                this.velocityY = this.velocityY + (-1.0 - this.velocityY) * 0.015F;
            }
        }

        float var10 = 0.25F;
        if (this.isTouchingWater()) {
            for (int var3 = 0; var3 < 4; var3++) {
                this.world
                    .addParticle(
                        ParticleType.BUBBLE,
                        this.x - this.velocityX * var10,
                        this.y - this.velocityY * var10,
                        this.z - this.velocityZ * var10,
                        this.velocityX,
                        this.velocityY,
                        this.velocityZ
                    );
            }
        } else {
            this.world
                .addParticle(
                    ParticleType.NETHER_PORTAL,
                    this.x - this.velocityX * var10 + this.random.nextDouble() * 0.6 - 0.3,
                    this.y - this.velocityY * var10 - 0.5,
                    this.z - this.velocityZ * var10 + this.random.nextDouble() * 0.6 - 0.3,
                    this.velocityX,
                    this.velocityY,
                    this.velocityZ
                );
        }

        if (!this.world.isClient) {
            this.updatePosition(this.x, this.y, this.z);
            this.lifespan++;
            if (this.lifespan > 80 && !this.world.isClient) {
                this.remove();
                if (this.dropsItem) {
                    this.world.spawnEntity(new ItemEntity(this.world, this.x, this.y, this.z, new ItemStack(Items.EYE_OF_ENDER)));
                } else {
                    this.world.syncGlobalEvent(2003, new BlockPos(this), 0);
                }
            }
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
    }

    @Override
    public float getBrightnessAtEyes(float var1) {
        return 1.0F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightmapCoordinates(float var1) {
        return 15728880;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }
}

