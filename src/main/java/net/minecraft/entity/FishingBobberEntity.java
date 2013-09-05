package net.minecraft.entity;

import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.FishItem__Type;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stats;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class FishingBobberEntity extends Entity {
    private static final List JUNK_LOOT = Arrays.asList(
        new FishingLootEntry(new ItemStack(Items.LEATHER_BOOTS), 10).setDamage(0.9F),
        new FishingLootEntry(new ItemStack(Items.LEATHER), 10),
        new FishingLootEntry(new ItemStack(Items.BONE), 10),
        new FishingLootEntry(new ItemStack(Items.POTION), 10),
        new FishingLootEntry(new ItemStack(Items.STRING), 5),
        new FishingLootEntry(new ItemStack(Items.FISHING_ROD), 2).setDamage(0.9F),
        new FishingLootEntry(new ItemStack(Items.BOWL), 10),
        new FishingLootEntry(new ItemStack(Items.STICK), 5),
        new FishingLootEntry(new ItemStack(Items.DYE, 10, 0), 1),
        new FishingLootEntry(new ItemStack(Blocks.TRIPWIRE_HOOK), 10),
        new FishingLootEntry(new ItemStack(Items.ROTTEN_FLESH), 10)
    );
    private static final List TREASURE_LOOT = Arrays.asList(
        new FishingLootEntry(new ItemStack(Blocks.LILY_PAD), 1),
        new FishingLootEntry(new ItemStack(Items.NAME_TAG), 1),
        new FishingLootEntry(new ItemStack(Items.SADDLE), 1),
        new FishingLootEntry(new ItemStack(Items.BOW), 1).setDamage(0.25F).setEnchantable(),
        new FishingLootEntry(new ItemStack(Items.FISHING_ROD), 1).setDamage(0.25F).setEnchantable(),
        new FishingLootEntry(new ItemStack(Items.BOOK), 1).setEnchantable()
    );
    private static final List FISH_LOOT = Arrays.asList(
        new FishingLootEntry(new ItemStack(Items.FISH, 1, FishItem__Type.COD.getId()), 60),
        new FishingLootEntry(new ItemStack(Items.FISH, 1, FishItem__Type.SALMON.getId()), 25),
        new FishingLootEntry(new ItemStack(Items.FISH, 1, FishItem__Type.CLOWNFISH.getId()), 2),
        new FishingLootEntry(new ItemStack(Items.FISH, 1, FishItem__Type.PUFFERFISH.getId()), 13)
    );
    private int blockX = -1;
    private int blockY = -1;
    private int blockZ = -1;
    private Block inBlock;
    private boolean inGround;
    public int shake;
    public PlayerEntity thrower;
    private int inBlockTicks;
    private int inAirTicks;
    private int selfHitTimer;
    private int catchTimer;
    private int fishTravelTimer;
    private float fishAngle;
    public Entity hookedEntity;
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
            double var28 = this.x + (this.lerpX - this.x) / this.lerpSteps;
            double var30 = this.y + (this.lerpY - this.y) / this.lerpSteps;
            double var31 = this.z + (this.lerpZ - this.z) / this.lerpSteps;
            double var7 = MathHelper.wrapDegrees(this.lerpYaw - this.yaw);
            this.yaw = (float)(this.yaw + var7 / this.lerpSteps);
            this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
            this.lerpSteps--;
            this.setPosition(var28, var30, var31);
            this.setRotation(this.yaw, this.pitch);
        } else {
            if (!this.world.isMultiplayer) {
                ItemStack var1 = this.thrower.getItemInHand();
                if (this.thrower.removed
                    || !this.thrower.isAlive()
                    || var1 == null
                    || var1.getItem() != Items.FISHING_ROD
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
                if (this.world.getBlock(this.blockX, this.blockY, this.blockZ) == this.inBlock) {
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

            Vec3d var26 = this.world.getVec3dPool().create(this.x, this.y, this.z);
            Vec3d var2 = this.world.getVec3dPool().create(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            HitResult var3 = this.world.rayTrace(var26, var2);
            var26 = this.world.getVec3dPool().create(this.x, this.y, this.z);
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
                    HitResult var12 = var11.clip(var26, var2);
                    if (var12 != null) {
                        double var13 = var26.distanceTo(var12.facePos);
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
                float var32 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
                this.yaw = (float)(Math.atan2(this.velocityX, this.velocityZ) * 180.0 / (float) Math.PI);
                this.pitch = (float)(Math.atan2(this.velocityY, var32) * 180.0 / (float) Math.PI);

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
                float var33 = 0.92F;
                if (this.onGround || this.collidingHorizontally) {
                    var33 = 0.5F;
                }

                byte var34 = 5;
                double var35 = 0.0;

                for (int var36 = 0; var36 < var34; var36++) {
                    double var14 = this.shape.minY + (this.shape.maxY - this.shape.minY) * (var36 + 0) / var34 - 0.125 + 0.125;
                    double var16 = this.shape.minY + (this.shape.maxY - this.shape.minY) * (var36 + 1) / var34 - 0.125 + 0.125;
                    Box var18 = Box.getPool().create(this.shape.minX, var14, this.shape.minZ, this.shape.maxX, var16, this.shape.maxZ);
                    if (this.world.containsLiquid(var18, Material.WATER)) {
                        var35 += 1.0 / var34;
                    }
                }

                if (!this.world.isMultiplayer && var35 > 0.0) {
                    ServerWorld var37 = (ServerWorld)this.world;
                    int var39 = 1;
                    if (this.random.nextFloat() < 0.25F
                        && this.world.isRaining(MathHelper.floor(this.x), MathHelper.floor(this.y) + 1, MathHelper.floor(this.z))) {
                        var39 = 2;
                    }

                    if (this.random.nextFloat() < 0.5F
                        && !this.world.hasSkyAccess(MathHelper.floor(this.x), MathHelper.floor(this.y) + 1, MathHelper.floor(this.z))) {
                        var39--;
                    }

                    if (this.selfHitTimer > 0) {
                        this.selfHitTimer--;
                        if (this.selfHitTimer <= 0) {
                            this.catchTimer = 0;
                            this.fishTravelTimer = 0;
                        }
                    } else if (this.fishTravelTimer > 0) {
                        this.fishTravelTimer -= var39;
                        if (this.fishTravelTimer <= 0) {
                            this.velocityY -= 0.2F;
                            this.playSound("random.splash", 0.25F, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                            float var15 = MathHelper.floor(this.shape.minY);
                            var37.addParticle("bubble", this.x, var15 + 1.0F, this.z, (int)(1.0F + this.width * 20.0F), this.width, 0.0, this.width, 0.2F);
                            var37.addParticle("wake", this.x, var15 + 1.0F, this.z, (int)(1.0F + this.width * 20.0F), this.width, 0.0, this.width, 0.2F);
                            this.selfHitTimer = MathHelper.nextInt(this.random, 10, 30);
                        } else {
                            this.fishAngle = (float)(this.fishAngle + this.random.nextGaussian() * 4.0);
                            float var40 = this.fishAngle * (float) (Math.PI / 180.0);
                            float var42 = MathHelper.sin(var40);
                            float var17 = MathHelper.cos(var40);
                            double var45 = this.x + var42 * this.fishTravelTimer * 0.1F;
                            double var20 = MathHelper.floor(this.shape.minY) + 1.0F;
                            double var22 = this.z + var17 * this.fishTravelTimer * 0.1F;
                            if (this.random.nextFloat() < 0.15F) {
                                var37.addParticle("bubble", var45, var20 - 0.1F, var22, 1, var42, 0.1, var17, 0.0);
                            }

                            float var24 = var42 * 0.04F;
                            float var25 = var17 * 0.04F;
                            var37.addParticle("wake", var45, var20, var22, 0, var25, 0.01, -var24, 1.0);
                            var37.addParticle("wake", var45, var20, var22, 0, -var25, 0.01, var24, 1.0);
                        }
                    } else if (this.catchTimer > 0) {
                        this.catchTimer -= var39;
                        float var41 = 0.15F;
                        if (this.catchTimer < 20) {
                            var41 = (float)(var41 + (20 - this.catchTimer) * 0.05);
                        } else if (this.catchTimer < 40) {
                            var41 = (float)(var41 + (40 - this.catchTimer) * 0.02);
                        } else if (this.catchTimer < 60) {
                            var41 = (float)(var41 + (60 - this.catchTimer) * 0.01);
                        }

                        if (this.random.nextFloat() < var41) {
                            float var43 = MathHelper.nextFloat(this.random, 0.0F, 360.0F) * (float) (Math.PI / 180.0);
                            float var44 = MathHelper.nextFloat(this.random, 25.0F, 60.0F);
                            double var46 = this.x + MathHelper.sin(var43) * var44 * 0.1F;
                            double var47 = MathHelper.floor(this.shape.minY) + 1.0F;
                            double var48 = this.z + MathHelper.cos(var43) * var44 * 0.1F;
                            var37.addParticle("splash", var46, var47, var48, 2 + this.random.nextInt(2), 0.1F, 0.0, 0.1F, 0.0);
                        }

                        if (this.catchTimer <= 0) {
                            this.fishAngle = MathHelper.nextFloat(this.random, 0.0F, 360.0F);
                            this.fishTravelTimer = MathHelper.nextInt(this.random, 20, 80);
                        }
                    } else {
                        this.catchTimer = MathHelper.nextInt(this.random, 100, 900);
                        this.catchTimer = this.catchTimer - EnchantmentHelper.getLureLevel(this.thrower) * 20 * 5;
                    }

                    if (this.selfHitTimer > 0) {
                        this.velocityY = this.velocityY - this.random.nextFloat() * this.random.nextFloat() * this.random.nextFloat() * 0.2;
                    }
                }

                double var38 = var35 * 2.0 - 1.0;
                this.velocityY += 0.04F * var38;
                if (var35 > 0.0) {
                    var33 = (float)(var33 * 0.9);
                    this.velocityY *= 0.8;
                }

                this.velocityX *= var33;
                this.velocityY *= var33;
                this.velocityZ *= var33;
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
        var1.putByte("inTile", (byte)Block.getId(this.inBlock));
        var1.putByte("shake", (byte)this.shake);
        var1.putByte("inGround", (byte)(this.inGround ? 1 : 0));
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        this.blockX = var1.getShort("xTile");
        this.blockY = var1.getShort("yTile");
        this.blockZ = var1.getShort("zTile");
        this.inBlock = Block.byId(var1.getByte("inTile") & 255);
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
        } else if (this.selfHitTimer > 0) {
            ItemEntity var13 = new ItemEntity(this.world, this.x, this.y, this.z, this.getResult());
            double var3 = this.thrower.x - this.x;
            double var5 = this.thrower.y - this.y;
            double var7 = this.thrower.z - this.z;
            double var9 = MathHelper.sqrt(var3 * var3 + var5 * var5 + var7 * var7);
            double var11 = 0.1;
            var13.velocityX = var3 * var11;
            var13.velocityY = var5 * var11 + MathHelper.sqrt(var9) * 0.08;
            var13.velocityZ = var7 * var11;
            this.world.addEntity(var13);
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

    private ItemStack getResult() {
        float var1 = this.world.random.nextFloat();
        int var2 = EnchantmentHelper.getLuckOfTheSeaLevel(this.thrower);
        int var3 = EnchantmentHelper.getLureLevel(this.thrower);
        float var4 = 0.1F - var2 * 0.025F - var3 * 0.01F;
        float var5 = 0.05F + var2 * 0.01F - var3 * 0.01F;
        var4 = MathHelper.clamp(var4, 0.0F, 1.0F);
        var5 = MathHelper.clamp(var5, 0.0F, 1.0F);
        if (var1 < var4) {
            this.thrower.incrementStat(Stats.JUNK_FISHED, 1);
            return ((FishingLootEntry)WeightedPicker.pick(this.random, JUNK_LOOT)).getItem(this.random);
        } else {
            var1 -= var4;
            if (var1 < var5) {
                this.thrower.incrementStat(Stats.TREASURE_FISHED, 1);
                return ((FishingLootEntry)WeightedPicker.pick(this.random, TREASURE_LOOT)).getItem(this.random);
            } else {
                var1 -= var5;
                this.thrower.incrementStat(Stats.FISH_CAUGHT, 1);
                return ((FishingLootEntry)WeightedPicker.pick(this.random, FISH_LOOT)).getItem(this.random);
            }
        }
    }

    @Override
    public void remove() {
        super.remove();
        if (this.thrower != null) {
            this.thrower.fishingBobber = null;
        }
    }
}

