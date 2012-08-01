package net.minecraft.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class EnderEyeEntity extends Entity {
    public int f_91495974 = 0;
    private double targetX;
    private double targetY;
    private double targetZ;
    private int lifespan;
    private boolean dropsItem;

    public EnderEyeEntity(World var1) {
        super(var1);
        this.setSize(0.25F, 0.25F);
    }

    @Override
    protected void registerSyncedData() {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double var1) {
        double var3 = this.shape.getAverageSideLength() * 4.0;
        var3 *= 64.0;
        return var1 < var3 * var3;
    }

    public EnderEyeEntity(World var1, double var2, double var4, double var6) {
        super(var1);
        this.lifespan = 0;
        this.setSize(0.25F, 0.25F);
        this.setPosition(var2, var4, var6);
        this.eyeHeight = 0.0F;
    }

    public void setTarget(double var1, int var3, double var4) {
        double var6 = var1 - this.x;
        double var8 = var4 - this.z;
        float var10 = MathHelper.sqrt(var6 * var6 + var8 * var8);
        if (var10 > 12.0F) {
            this.targetX = this.x + var6 / var10 * 12.0;
            this.targetZ = this.z + var8 / var10 * 12.0;
            this.targetY = this.y + 8.0;
        } else {
            this.targetX = var1;
            this.targetY = var3;
            this.targetZ = var4;
        }

        this.lifespan = 0;
        this.dropsItem = this.random.nextInt(5) > 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpVelocity(double var1, double var3, double var5) {
        this.velocityX = var1;
        this.velocityY = var3;
        this.velocityZ = var5;
        if (this.lastPitch == 0.0F && this.lastYaw == 0.0F) {
            float var7 = MathHelper.sqrt(var1 * var1 + var5 * var5);
            this.lastYaw = this.yaw = (float)(Math.atan2(var1, var5) * 180.0 / (float) Math.PI);
            this.lastPitch = this.pitch = (float)(Math.atan2(var3, var7) * 180.0 / (float) Math.PI);
        }
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        super.tick();
        this.x = this.x + this.velocityX;
        this.y = this.y + this.velocityY;
        this.z = this.z + this.velocityZ;
        float var1 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        this.yaw = (float)(Math.atan2(this.velocityX, this.velocityZ) * 180.0 / (float) Math.PI);
        this.pitch = (float)(Math.atan2(this.velocityY, var1) * 180.0 / (float) Math.PI);

        while (this.pitch - this.lastPitch < -180.0F) {
            this.lastPitch -= 360.0F;
        }

        while (this.pitch - this.lastPitch >= 180.0F) {
            this.lastPitch += 360.0F;
        }

        while (this.yaw - this.lastYaw < -180.0F) {
            this.lastYaw -= 360.0F;
        }

        while (this.yaw - this.lastYaw >= 180.0F) {
            this.lastYaw += 360.0F;
        }

        this.pitch = this.lastPitch + (this.pitch - this.lastPitch) * 0.2F;
        this.yaw = this.lastYaw + (this.yaw - this.lastYaw) * 0.2F;
        if (!this.world.isMultiplayer) {
            double var2 = this.targetX - this.x;
            double var4 = this.targetZ - this.z;
            float var6 = (float)Math.sqrt(var2 * var2 + var4 * var4);
            float var7 = (float)Math.atan2(var4, var2);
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
        if (this.isInWater()) {
            for (int var3 = 0; var3 < 4; var3++) {
                this.world
                    .addParticle(
                        "bubble",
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
                    "portal",
                    this.x - this.velocityX * var10 + this.random.nextDouble() * 0.6 - 0.3,
                    this.y - this.velocityY * var10 - 0.5,
                    this.z - this.velocityZ * var10 + this.random.nextDouble() * 0.6 - 0.3,
                    this.velocityX,
                    this.velocityY,
                    this.velocityZ
                );
        }

        if (!this.world.isMultiplayer) {
            this.setPosition(this.x, this.y, this.z);
            this.lifespan++;
            if (this.lifespan > 80 && !this.world.isMultiplayer) {
                this.remove();
                if (this.dropsItem) {
                    this.world.addEntity(new ItemEntity(this.world, this.x, this.y, this.z, new ItemStack(Item.EYE_OF_ENDER)));
                } else {
                    this.world.doEvent(2003, (int)Math.round(this.x), (int)Math.round(this.y), (int)Math.round(this.z), 0);
                }
            }
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
    }

    @Override
    public float getBrightness(float var1) {
        return 1.0F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getShadowHeightOffset() {
        return 0.0F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightLevel(float var1) {
        return 15728880;
    }

    @Override
    public boolean canBePunched() {
        return false;
    }
}

