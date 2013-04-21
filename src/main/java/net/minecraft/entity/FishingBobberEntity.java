package net.minecraft.entity;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class FishingBobberEntity extends Entity {
    private int blockX = -1;
    private int blockY = -1;
    private int blockZ = -1;
    private int block = 0;
    private boolean inGround = false;
    public int shake = 0;
    public PlayerEntity thrower;
    private int inBlockTicks;
    private int inAirTicks = 0;
    private int fishTravelTimer = 0;
    public Entity hookedEntity = null;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYaw;
    private double lerpPitch;
    @Environment(EnvType.CLIENT)
    private double lerpVelocityX;
    @Environment(EnvType.CLIENT)
    private double lerpVelocityY;
    @Environment(EnvType.CLIENT)
    private double lerpVelocityZ;

    public FishingBobberEntity(World var1) {
        super(var1);
        this.setSize(0.25F, 0.25F);
        this.ignoreCameraFrustum = true;
    }

    @Environment(EnvType.CLIENT)
    public FishingBobberEntity(World var1, double var2, double var4, double var6, PlayerEntity var8) {
        this(var1);
        this.setPosition(var2, var4, var6);
        this.ignoreCameraFrustum = true;
        this.thrower = var8;
        var8.fishingBobber = this;
    }

    public FishingBobberEntity(World var1, PlayerEntity var2) {
        super(var1);
        this.ignoreCameraFrustum = true;
        this.thrower = var2;
        this.thrower.fishingBobber = this;
        this.setSize(0.25F, 0.25F);
        this.setPositionAndAngles(var2.x, var2.y + 1.62 - var2.eyeHeight, var2.z, var2.yaw, var2.pitch);
        this.x = this.x - MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * 0.16F;
        this.y -= 0.1F;
        this.z = this.z - MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * 0.16F;
        this.setPosition(this.x, this.y, this.z);
        this.eyeHeight = 0.0F;
        float var3 = 0.4F;
        this.velocityX = -MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI) * var3;
        this.velocityZ = MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI) * var3;
        this.velocityY = -MathHelper.sin(this.pitch / 180.0F * (float) Math.PI) * var3;
        this.thrown(this.velocityX, this.velocityY, this.velocityZ, 1.5F, 1.0F);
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

    public void thrown(double var1, double var3, double var5, float var7, float var8) {
        float var9 = MathHelper.sqrt(var1 * var1 + var3 * var3 + var5 * var5);
        var1 /= var9;
        var3 /= var9;
        var5 /= var9;
        var1 += this.random.nextGaussian() * 0.0075F * var8;
        var3 += this.random.nextGaussian() * 0.0075F * var8;
        var5 += this.random.nextGaussian() * 0.0075F * var8;
        var1 *= var7;
        var3 *= var7;
        var5 *= var7;
        this.velocityX = var1;
        this.velocityY = var3;
        this.velocityZ = var5;
        float var10 = MathHelper.sqrt(var1 * var1 + var5 * var5);
        this.lastYaw = this.yaw = (float)(Math.atan2(var1, var5) * 180.0 / (float) Math.PI);
        this.lastPitch = this.pitch = (float)(Math.atan2(var3, var10) * 180.0 / (float) Math.PI);
        this.inBlockTicks = 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.lerpSteps > 0) {
            double var22 = this.x + (this.lerpX - this.x) / this.lerpSteps;
            double var24 = this.y + (this.lerpY - this.y) / this.lerpSteps;
            double var25 = this.z + (this.lerpZ - this.z) / this.lerpSteps;
            double var7 = MathHelper.wrapDegrees(this.lerpYaw - this.yaw);
            this.yaw = (float)(this.yaw + var7 / this.lerpSteps);
            this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
            this.lerpSteps--;
            this.setPosition(var22, var24, var25);
            this.setRotation(this.yaw, this.pitch);
        } else {
            if (!this.world.isMultiplayer) {
                ItemStack var1 = this.thrower.getItemInHand();
                if (this.thrower.removed
                    || !this.thrower.isAlive()
                    || var1 == null
                    || var1.getItem() != Item.FISHING_ROD
                    || this.squaredDistanceTo(this.thrower) > 1024.0) {
                    this.remove();
                    this.thrower.fishingBobber = null;
                    return;
                }

                if (this.hookedEntity != null) {
                    if (!this.hookedEntity.removed) {
                        this.x = this.hookedEntity.x;
                        this.y = this.hookedEntity.shape.minY + this.hookedEntity.height * 0.8;
                        this.z = this.hookedEntity.z;
                        return;
                    }

                    this.hookedEntity = null;
                }
            }

            if (this.shake > 0) {
                this.shake--;
            }

            if (this.inGround) {
                int var19 = this.world.getBlock(this.blockX, this.blockY, this.blockZ);
                if (var19 == this.block) {
                    this.inBlockTicks++;
                    if (this.inBlockTicks == 1200) {
                        this.remove();
                    }

                    return;
                }

                this.inGround = false;
                this.velocityX = this.velocityX * (this.random.nextFloat() * 0.2F);
                this.velocityY = this.velocityY * (this.random.nextFloat() * 0.2F);
                this.velocityZ = this.velocityZ * (this.random.nextFloat() * 0.2F);
                this.inBlockTicks = 0;
                this.inAirTicks = 0;
            } else {
                this.inAirTicks++;
            }

            Vec3d var20 = this.world.getVec3dPool().create(this.x, this.y, this.z);
            Vec3d var2 = this.world.getVec3dPool().create(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            HitResult var3 = this.world.rayTrace(var20, var2);
            var20 = this.world.getVec3dPool().create(this.x, this.y, this.z);
            var2 = this.world.getVec3dPool().create(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            if (var3 != null) {
                var2 = this.world.getVec3dPool().create(var3.facePos.x, var3.facePos.y, var3.facePos.z);
            }

            Entity var4 = null;
            List var5 = this.world.getEntities(this, this.shape.expanded(this.velocityX, this.velocityY, this.velocityZ).grown(1.0, 1.0, 1.0));
            double var6 = 0.0;

            for (int var8 = 0; var8 < var5.size(); var8++) {
                Entity var9 = (Entity)var5.get(var8);
                if (var9.hasCollision() && (var9 != this.thrower || this.inAirTicks >= 5)) {
                    float var10 = 0.3F;
                    Box var11 = var9.shape.grown(var10, var10, var10);
                    HitResult var12 = var11.clip(var20, var2);
                    if (var12 != null) {
                        double var13 = var20.distanceTo(var12.facePos);
                        if (var13 < var6 || var6 == 0.0) {
                            var4 = var9;
                            var6 = var13;
                        }
                    }
                }
            }

            if (var4 != null) {
                var3 = new HitResult(var4);
            }

            if (var3 != null) {
                if (var3.entity != null) {
                    if (var3.entity.takeDamage(DamageSource.thrown(this, this.thrower), 0.0F)) {
                        this.hookedEntity = var3.entity;
                    }
                } else {
                    this.inGround = true;
                }
            }

            if (!this.inGround) {
                this.move(this.velocityX, this.velocityY, this.velocityZ);
                float var26 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
                this.yaw = (float)(Math.atan2(this.velocityX, this.velocityZ) * 180.0 / (float) Math.PI);
                this.pitch = (float)(Math.atan2(this.velocityY, var26) * 180.0 / (float) Math.PI);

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
                float var27 = 0.92F;
                if (this.onGround || this.collidingHorizontally) {
                    var27 = 0.5F;
                }

                byte var28 = 5;
                double var29 = 0.0;

                for (int var30 = 0; var30 < var28; var30++) {
                    double var14 = this.shape.minY + (this.shape.maxY - this.shape.minY) * (var30 + 0) / var28 - 0.125 + 0.125;
                    double var16 = this.shape.minY + (this.shape.maxY - this.shape.minY) * (var30 + 1) / var28 - 0.125 + 0.125;
                    Box var18 = Box.getPool().create(this.shape.minX, var14, this.shape.minZ, this.shape.maxX, var16, this.shape.maxZ);
                    if (this.world.containsLiquid(var18, Material.WATER)) {
                        var29 += 1.0 / var28;
                    }
                }

                if (var29 > 0.0) {
                    if (this.fishTravelTimer > 0) {
                        this.fishTravelTimer--;
                    } else {
                        short var31 = 500;
                        if (this.world.isRaining(MathHelper.floor(this.x), MathHelper.floor(this.y) + 1, MathHelper.floor(this.z))) {
                            var31 = 300;
                        }

                        if (this.random.nextInt(var31) == 0) {
                            this.fishTravelTimer = this.random.nextInt(30) + 10;
                            this.velocityY -= 0.2F;
                            this.playSound("random.splash", 0.25F, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                            float var33 = MathHelper.floor(this.shape.minY);

                            for (int var15 = 0; var15 < 1.0F + this.width * 20.0F; var15++) {
                                float var35 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width;
                                float var17 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width;
                                this.world
                                    .addParticle(
                                        "bubble",
                                        this.x + var35,
                                        var33 + 1.0F,
                                        this.z + var17,
                                        this.velocityX,
                                        this.velocityY - this.random.nextFloat() * 0.2F,
                                        this.velocityZ
                                    );
                            }

                            for (int var34 = 0; var34 < 1.0F + this.width * 20.0F; var34++) {
                                float var36 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width;
                                float var37 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width;
                                this.world.addParticle("splash", this.x + var36, var33 + 1.0F, this.z + var37, this.velocityX, this.velocityY, this.velocityZ);
                            }
                        }
                    }
                }

                if (this.fishTravelTimer > 0) {
                    this.velocityY = this.velocityY - this.random.nextFloat() * this.random.nextFloat() * this.random.nextFloat() * 0.2;
                }

                double var32 = var29 * 2.0 - 1.0;
                this.velocityY += 0.04F * var32;
                if (var29 > 0.0) {
                    var27 = (float)(var27 * 0.9);
                    this.velocityY *= 0.8;
                }

                this.velocityX *= var27;
                this.velocityY *= var27;
                this.velocityZ *= var27;
                this.setPosition(this.x, this.y, this.z);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double var1, double var3, double var5, float var7, float var8, int var9) {
        this.lerpX = var1;
        this.lerpY = var3;
        this.lerpZ = var5;
        this.lerpYaw = var7;
        this.lerpPitch = var8;
        this.lerpSteps = var9;
        this.velocityX = this.lerpVelocityX;
        this.velocityY = this.lerpVelocityY;
        this.velocityZ = this.lerpVelocityZ;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpVelocity(double var1, double var3, double var5) {
        this.lerpVelocityX = this.velocityX = var1;
        this.lerpVelocityY = this.velocityY = var3;
        this.lerpVelocityZ = this.velocityZ = var5;
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        var1.putShort("xTile", (short)this.blockX);
        var1.putShort("yTile", (short)this.blockY);
        var1.putShort("zTile", (short)this.blockZ);
        var1.putByte("inTile", (byte)this.block);
        var1.putByte("shake", (byte)this.shake);
        var1.putByte("inGround", (byte)(this.inGround ? 1 : 0));
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        this.blockX = var1.getShort("xTile");
        this.blockY = var1.getShort("yTile");
        this.blockZ = var1.getShort("zTile");
        this.block = var1.getByte("inTile") & 255;
        this.shake = var1.getByte("shake") & 255;
        this.inGround = var1.getByte("inGround") == 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getShadowHeightOffset() {
        return 0.0F;
    }

    public int retrieve() {
        if (this.world.isMultiplayer) {
            return 0;
        }

        byte var1 = 0;
        if (this.hookedEntity != null) {
            double var2 = this.thrower.x - this.x;
            double var4 = this.thrower.y - this.y;
            double var6 = this.thrower.z - this.z;
            double var8 = MathHelper.sqrt(var2 * var2 + var4 * var4 + var6 * var6);
            double var10 = 0.1;
            this.hookedEntity.velocityX += var2 * var10;
            this.hookedEntity.velocityY = this.hookedEntity.velocityY + (var4 * var10 + MathHelper.sqrt(var8) * 0.08);
            this.hookedEntity.velocityZ += var6 * var10;
            var1 = 3;
        } else if (this.fishTravelTimer > 0) {
            ItemEntity var13 = new ItemEntity(this.world, this.x, this.y, this.z, new ItemStack(Item.FISH));
            double var3 = this.thrower.x - this.x;
            double var5 = this.thrower.y - this.y;
            double var7 = this.thrower.z - this.z;
            double var9 = MathHelper.sqrt(var3 * var3 + var5 * var5 + var7 * var7);
            double var11 = 0.1;
            var13.velocityX = var3 * var11;
            var13.velocityY = var5 * var11 + MathHelper.sqrt(var9) * 0.08;
            var13.velocityZ = var7 * var11;
            this.world.addEntity(var13);
            this.thrower.incrementStat(Stats.FISH_CAUGHT, 1);
            this.thrower
                .world
                .addEntity(new ExperienceOrbEntity(this.thrower.world, this.thrower.x, this.thrower.y + 0.5, this.thrower.z + 0.5, this.random.nextInt(6) + 1));
            var1 = 1;
        }

        if (this.inGround) {
            var1 = 2;
        }

        this.remove();
        this.thrower.fishingBobber = null;
        return var1;
    }

    @Override
    public void remove() {
        super.remove();
        if (this.thrower != null) {
            this.thrower.fishingBobber = null;
        }
    }
}

