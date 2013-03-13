package net.minecraft.entity.projectile;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.stat.Stats;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class FishingBobberEntity extends Entity {
    private int posX = -1;
    private int posY = -1;
    private int posZ = -1;
    private int field_4067 = 0;
    private boolean inGround = false;
    public int shake = 0;
    public PlayerEntity thrower;
    private int removalTimer;
    private int field_4070 = 0;
    private int field_4052 = 0;
    public Entity caughtEntity = null;
    private int field_4053;
    private double field_4054;
    private double field_4055;
    private double field_4056;
    private double field_4057;
    private double field_4058;
    @Environment(EnvType.CLIENT)
    private double field_4059;
    @Environment(EnvType.CLIENT)
    private double field_4060;
    @Environment(EnvType.CLIENT)
    private double field_4061;

    public FishingBobberEntity(World var1) {
        super(var1);
        this.setBounds(0.25F, 0.25F);
        this.ignoreCameraFrustum = true;
    }

    @Environment(EnvType.CLIENT)
    public FishingBobberEntity(World var1, double var2, double var4, double var6, PlayerEntity var8) {
        this(var1);
        this.updatePosition(var2, var4, var6);
        this.ignoreCameraFrustum = true;
        this.thrower = var8;
        var8.fishHook = this;
    }

    public FishingBobberEntity(World var1, PlayerEntity var2) {
        super(var1);
        this.ignoreCameraFrustum = true;
        this.thrower = var2;
        this.thrower.fishHook = this;
        this.setBounds(0.25F, 0.25F);
        this.refreshPositionAndAngles(var2.x, var2.y + 1.62 - var2.heightOffset, var2.z, var2.yaw, var2.pitch);
        this.x = this.x - MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * 0.16F;
        this.y -= 0.1F;
        this.z = this.z - MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * 0.16F;
        this.updatePosition(this.x, this.y, this.z);
        this.heightOffset = 0.0F;
        float var3 = 0.4F;
        this.velocityX = -MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI) * var3;
        this.velocityZ = MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI) * var3;
        this.velocityY = -MathHelper.sin(this.pitch / 180.0F * (float) Math.PI) * var3;
        this.method_3230(this.velocityX, this.velocityY, this.velocityZ, 1.5F, 1.0F);
    }

    @Override
    protected void initDataTracker() {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double var1) {
        double var3 = this.boundingBox.getAverage() * 4.0;
        var3 *= 64.0;
        return var1 < var3 * var3;
    }

    public void method_3230(double var1, double var3, double var5, float var7, float var8) {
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
        this.prevYaw = this.yaw = (float)(Math.atan2(var1, var5) * 180.0 / (float) Math.PI);
        this.prevPitch = this.pitch = (float)(Math.atan2(var3, var10) * 180.0 / (float) Math.PI);
        this.removalTimer = 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.field_4053 > 0) {
            double var22 = this.x + (this.field_4054 - this.x) / this.field_4053;
            double var24 = this.y + (this.field_4055 - this.y) / this.field_4053;
            double var25 = this.z + (this.field_4056 - this.z) / this.field_4053;
            double var7 = MathHelper.wrapDegrees(this.field_4057 - this.yaw);
            this.yaw = (float)(this.yaw + var7 / this.field_4053);
            this.pitch = (float)(this.pitch + (this.field_4058 - this.pitch) / this.field_4053);
            this.field_4053--;
            this.updatePosition(var22, var24, var25);
            this.setRotation(this.yaw, this.pitch);
        } else {
            if (!this.world.isClient) {
                ItemStack var1 = this.thrower.getMainHandStack();
                if (this.thrower.removed
                    || !this.thrower.isAlive()
                    || var1 == null
                    || var1.getItem() != Item.FISHING_ROD
                    || this.squaredDistanceTo(this.thrower) > 1024.0) {
                    this.remove();
                    this.thrower.fishHook = null;
                    return;
                }

                if (this.caughtEntity != null) {
                    if (!this.caughtEntity.removed) {
                        this.x = this.caughtEntity.x;
                        this.y = this.caughtEntity.boundingBox.minY + this.caughtEntity.height * 0.8;
                        this.z = this.caughtEntity.z;
                        return;
                    }

                    this.caughtEntity = null;
                }
            }

            if (this.shake > 0) {
                this.shake--;
            }

            if (this.inGround) {
                int var19 = this.world.getBlock(this.posX, this.posY, this.posZ);
                if (var19 == this.field_4067) {
                    this.removalTimer++;
                    if (this.removalTimer == 1200) {
                        this.remove();
                    }

                    return;
                }

                this.inGround = false;
                this.velocityX = this.velocityX * (this.random.nextFloat() * 0.2F);
                this.velocityY = this.velocityY * (this.random.nextFloat() * 0.2F);
                this.velocityZ = this.velocityZ * (this.random.nextFloat() * 0.2F);
                this.removalTimer = 0;
                this.field_4070 = 0;
            } else {
                this.field_4070++;
            }

            Vec3d var20 = this.world.getVectorPool().getOrCreate(this.x, this.y, this.z);
            Vec3d var2 = this.world.getVectorPool().getOrCreate(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            BlockHitResult var3 = this.world.rayTrace(var20, var2);
            var20 = this.world.getVectorPool().getOrCreate(this.x, this.y, this.z);
            var2 = this.world.getVectorPool().getOrCreate(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            if (var3 != null) {
                var2 = this.world.getVectorPool().getOrCreate(var3.pos.x, var3.pos.y, var3.pos.z);
            }

            Entity var4 = null;
            List var5 = this.world.getEntitiesIn(this, this.boundingBox.stretch(this.velocityX, this.velocityY, this.velocityZ).expand(1.0, 1.0, 1.0));
            double var6 = 0.0;

            for (int var8 = 0; var8 < var5.size(); var8++) {
                Entity var9 = (Entity)var5.get(var8);
                if (var9.collides() && (var9 != this.thrower || this.field_4070 >= 5)) {
                    float var10 = 0.3F;
                    Box var11 = var9.boundingBox.expand(var10, var10, var10);
                    BlockHitResult var12 = var11.method_585(var20, var2);
                    if (var12 != null) {
                        double var13 = var20.distanceTo(var12.pos);
                        if (var13 < var6 || var6 == 0.0) {
                            var4 = var9;
                            var6 = var13;
                        }
                    }
                }
            }

            if (var4 != null) {
                var3 = new BlockHitResult(var4);
            }

            if (var3 != null) {
                if (var3.entity != null) {
                    if (var3.entity.damage(DamageSource.thrownProjectile(this, this.thrower), 0)) {
                        this.caughtEntity = var3.entity;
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
                float var27 = 0.92F;
                if (this.onGround || this.horizontalCollision) {
                    var27 = 0.5F;
                }

                byte var28 = 5;
                double var29 = 0.0;

                for (int var30 = 0; var30 < var28; var30++) {
                    double var14 = this.boundingBox.minY + (this.boundingBox.maxY - this.boundingBox.minY) * (var30 + 0) / var28 - 0.125 + 0.125;
                    double var16 = this.boundingBox.minY + (this.boundingBox.maxY - this.boundingBox.minY) * (var30 + 1) / var28 - 0.125 + 0.125;
                    Box var18 = Box.getLocalPool()
                        .getOrCreate(this.boundingBox.minX, var14, this.boundingBox.minZ, this.boundingBox.maxX, var16, this.boundingBox.maxZ);
                    if (this.world.containsBlockWithMaterial(var18, Material.WATER)) {
                        var29 += 1.0 / var28;
                    }
                }

                if (var29 > 0.0) {
                    if (this.field_4052 > 0) {
                        this.field_4052--;
                    } else {
                        short var31 = 500;
                        if (this.world.isBeingRainedOn(MathHelper.floor(this.x), MathHelper.floor(this.y) + 1, MathHelper.floor(this.z))) {
                            var31 = 300;
                        }

                        if (this.random.nextInt(var31) == 0) {
                            this.field_4052 = this.random.nextInt(30) + 10;
                            this.velocityY -= 0.2F;
                            this.playSound("random.splash", 0.25F, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                            float var33 = MathHelper.floor(this.boundingBox.minY);

                            for (int var15 = 0; var15 < 1.0F + this.width * 20.0F; var15++) {
                                float var35 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width;
                                float var17 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width;
                                this.world
                                    .spawnParticle(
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
                                this.world
                                    .spawnParticle("splash", this.x + var36, var33 + 1.0F, this.z + var37, this.velocityX, this.velocityY, this.velocityZ);
                            }
                        }
                    }
                }

                if (this.field_4052 > 0) {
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
                this.updatePosition(this.x, this.y, this.z);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void method_2488(double var1, double var3, double var5, float var7, float var8, int var9) {
        this.field_4054 = var1;
        this.field_4055 = var3;
        this.field_4056 = var5;
        this.field_4057 = var7;
        this.field_4058 = var8;
        this.field_4053 = var9;
        this.velocityX = this.field_4059;
        this.velocityY = this.field_4060;
        this.velocityZ = this.field_4061;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setVelocityClient(double var1, double var3, double var5) {
        this.field_4059 = this.velocityX = var1;
        this.field_4060 = this.velocityY = var3;
        this.field_4061 = this.velocityZ = var5;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        var1.putShort("xTile", (short)this.posX);
        var1.putShort("yTile", (short)this.posY);
        var1.putShort("zTile", (short)this.posZ);
        var1.putByte("inTile", (byte)this.field_4067);
        var1.putByte("shake", (byte)this.shake);
        var1.putByte("inGround", (byte)(this.inGround ? 1 : 0));
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        this.posX = var1.getShort("xTile");
        this.posY = var1.getShort("yTile");
        this.posZ = var1.getShort("zTile");
        this.field_4067 = var1.getByte("inTile") & 255;
        this.shake = var1.getByte("shake") & 255;
        this.inGround = var1.getByte("inGround") == 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float method_2475() {
        return 0.0F;
    }

    public int retract() {
        if (this.world.isClient) {
            return 0;
        }

        byte var1 = 0;
        if (this.caughtEntity != null) {
            double var2 = this.thrower.x - this.x;
            double var4 = this.thrower.y - this.y;
            double var6 = this.thrower.z - this.z;
            double var8 = MathHelper.sqrt(var2 * var2 + var4 * var4 + var6 * var6);
            double var10 = 0.1;
            this.caughtEntity.velocityX += var2 * var10;
            this.caughtEntity.velocityY = this.caughtEntity.velocityY + (var4 * var10 + MathHelper.sqrt(var8) * 0.08);
            this.caughtEntity.velocityZ += var6 * var10;
            var1 = 3;
        } else if (this.field_4052 > 0) {
            ItemEntity var13 = new ItemEntity(this.world, this.x, this.y, this.z, new ItemStack(Item.FISH));
            double var3 = this.thrower.x - this.x;
            double var5 = this.thrower.y - this.y;
            double var7 = this.thrower.z - this.z;
            double var9 = MathHelper.sqrt(var3 * var3 + var5 * var5 + var7 * var7);
            double var11 = 0.1;
            var13.velocityX = var3 * var11;
            var13.velocityY = var5 * var11 + MathHelper.sqrt(var9) * 0.08;
            var13.velocityZ = var7 * var11;
            this.world.spawnEntity(var13);
            this.thrower.incrementStat(Stats.FISH_CAUGHT, 1);
            this.thrower
                .world
                .spawnEntity(
                    new ExperienceOrbEntity(this.thrower.world, this.thrower.x, this.thrower.y + 0.5, this.thrower.z + 0.5, this.random.nextInt(6) + 1)
                );
            var1 = 1;
        }

        if (this.inGround) {
            var1 = 2;
        }

        this.remove();
        this.thrower.fishHook = null;
        return var1;
    }

    @Override
    public void remove() {
        super.remove();
        if (this.thrower != null) {
            this.thrower.fishHook = null;
        }
    }
}

