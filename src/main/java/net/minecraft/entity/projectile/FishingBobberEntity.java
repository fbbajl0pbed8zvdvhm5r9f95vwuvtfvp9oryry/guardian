package net.minecraft.entity.projectile;

import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stats;
import net.minecraft.util.DyeColor;
import net.minecraft.util.FishType;
import net.minecraft.util.Identifier;
import net.minecraft.util.WeightedRandomFishingLoot;
import net.minecraft.util.collection.Weighting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class FishingBobberEntity extends Entity {
    private static final List JUNK_LOOT = Arrays.asList(
        new WeightedRandomFishingLoot(new ItemStack(Items.LEATHER_BOOTS), 10).setDamagePercent(0.9F),
        new WeightedRandomFishingLoot(new ItemStack(Items.LEATHER), 10),
        new WeightedRandomFishingLoot(new ItemStack(Items.BONE), 10),
        new WeightedRandomFishingLoot(new ItemStack(Items.POTION), 10),
        new WeightedRandomFishingLoot(new ItemStack(Items.STRING), 5),
        new WeightedRandomFishingLoot(new ItemStack(Items.FISHING_ROD), 2).setDamagePercent(0.9F),
        new WeightedRandomFishingLoot(new ItemStack(Items.BOWL), 10),
        new WeightedRandomFishingLoot(new ItemStack(Items.STICK), 5),
        new WeightedRandomFishingLoot(new ItemStack(Items.DYE, 10, DyeColor.BLACK.getSwappedId()), 1),
        new WeightedRandomFishingLoot(new ItemStack(Blocks.TRIPWIRE_HOOK), 10),
        new WeightedRandomFishingLoot(new ItemStack(Items.ROTTEN_FLESH), 10)
    );
    private static final List TREASURE_LOOT = Arrays.asList(
        new WeightedRandomFishingLoot(new ItemStack(Blocks.LILY_PAD), 1),
        new WeightedRandomFishingLoot(new ItemStack(Items.NAME_TAG), 1),
        new WeightedRandomFishingLoot(new ItemStack(Items.SADDLE), 1),
        new WeightedRandomFishingLoot(new ItemStack(Items.BOW), 1).setDamagePercent(0.25F).setEnchantable(),
        new WeightedRandomFishingLoot(new ItemStack(Items.FISHING_ROD), 1).setDamagePercent(0.25F).setEnchantable(),
        new WeightedRandomFishingLoot(new ItemStack(Items.BOOK), 1).setEnchantable()
    );
    private static final List FISHING_LOOT = Arrays.asList(
        new WeightedRandomFishingLoot(new ItemStack(Items.RAW_FISH, 1, FishType.COD.getMeta()), 60),
        new WeightedRandomFishingLoot(new ItemStack(Items.RAW_FISH, 1, FishType.SALMON.getMeta()), 25),
        new WeightedRandomFishingLoot(new ItemStack(Items.RAW_FISH, 1, FishType.CLOWNFISH.getMeta()), 2),
        new WeightedRandomFishingLoot(new ItemStack(Items.RAW_FISH, 1, FishType.PUFFERFISH.getMeta()), 13)
    );
    private int posX = -1;
    private int posY = -1;
    private int posZ = -1;
    private Block inBlock;
    private boolean inGround;
    public int shake;
    public PlayerEntity thrower;
    private int removalTimer;
    private int field_4070;
    private int hookCountdown;
    private int waitCountdown;
    private int fishTravelCountdown;
    private float fishAngle;
    public Entity caughtEntity;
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

    public static List getFishingLoot() {
        return FISHING_LOOT;
    }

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
        this.refreshPositionAndAngles(var2.x, var2.y + var2.getEyeHeight(), var2.z, var2.yaw, var2.pitch);
        this.x = this.x - MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * 0.16F;
        this.y -= 0.1F;
        this.z = this.z - MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * 0.16F;
        this.updatePosition(this.x, this.y, this.z);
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
        double var3 = this.getBoundingBox().getAverage() * 4.0;
        if (Double.isNaN(var3)) {
            var3 = 4.0;
        }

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
        this.prevYaw = this.yaw = (float)(MathHelper.atan2(var1, var5) * 180.0 / (float) Math.PI);
        this.prevPitch = this.pitch = (float)(MathHelper.atan2(var3, var10) * 180.0 / (float) Math.PI);
        this.removalTimer = 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.field_4053 > 0) {
            double var29 = this.x + (this.field_4054 - this.x) / this.field_4053;
            double var31 = this.y + (this.field_4055 - this.y) / this.field_4053;
            double var32 = this.z + (this.field_4056 - this.z) / this.field_4053;
            double var7 = MathHelper.wrapDegrees(this.field_4057 - this.yaw);
            this.yaw = (float)(this.yaw + var7 / this.field_4053);
            this.pitch = (float)(this.pitch + (this.field_4058 - this.pitch) / this.field_4053);
            this.field_4053--;
            this.updatePosition(var29, var31, var32);
            this.setRotation(this.yaw, this.pitch);
        } else {
            if (!this.world.isClient) {
                ItemStack var1 = this.thrower.getMainHandStack();
                if (this.thrower.removed
                    || !this.thrower.isAlive()
                    || var1 == null
                    || var1.getItem() != Items.FISHING_ROD
                    || this.squaredDistanceTo(this.thrower) > 1024.0) {
                    this.remove();
                    this.thrower.fishHook = null;
                    return;
                }

                if (this.caughtEntity != null) {
                    if (!this.caughtEntity.removed) {
                        this.x = this.caughtEntity.x;
                        double var10002 = this.caughtEntity.height;
                        this.y = this.caughtEntity.getBoundingBox().minY + var10002 * 0.8;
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
                if (this.world.getBlockState(new BlockPos(this.posX, this.posY, this.posZ)).getBlock() == this.inBlock) {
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

            Vec3d var27 = new Vec3d(this.x, this.y, this.z);
            Vec3d var2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            BlockHitResult var3 = this.world.rayTrace(var27, var2);
            var27 = new Vec3d(this.x, this.y, this.z);
            var2 = new Vec3d(this.x + this.velocityX, this.y + this.velocityY, this.z + this.velocityZ);
            if (var3 != null) {
                var2 = new Vec3d(var3.pos.x, var3.pos.y, var3.pos.z);
            }

            Entity var4 = null;
            List var5 = this.world.getEntitiesIn(this, this.getBoundingBox().stretch(this.velocityX, this.velocityY, this.velocityZ).expand(1.0, 1.0, 1.0));
            double var6 = 0.0;

            for (int var8 = 0; var8 < var5.size(); var8++) {
                Entity var9 = (Entity)var5.get(var8);
                if (var9.collides() && (var9 != this.thrower || this.field_4070 >= 5)) {
                    float var10 = 0.3F;
                    Box var11 = var9.getBoundingBox().expand(var10, var10, var10);
                    BlockHitResult var12 = var11.method_585(var27, var2);
                    if (var12 != null) {
                        double var13 = var27.squaredDistanceTo(var12.pos);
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
                    if (var3.entity.damage(DamageSource.thrownProjectile(this, this.thrower), 0.0F)) {
                        this.caughtEntity = var3.entity;
                    }
                } else {
                    this.inGround = true;
                }
            }

            if (!this.inGround) {
                this.move(this.velocityX, this.velocityY, this.velocityZ);
                float var33 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
                this.yaw = (float)(MathHelper.atan2(this.velocityX, this.velocityZ) * 180.0 / (float) Math.PI);
                this.pitch = (float)(MathHelper.atan2(this.velocityY, var33) * 180.0 / (float) Math.PI);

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
                float var34 = 0.92F;
                if (this.onGround || this.horizontalCollision) {
                    var34 = 0.5F;
                }

                byte var35 = 5;
                double var36 = 0.0;

                for (int var37 = 0; var37 < var35; var37++) {
                    Box var14 = this.getBoundingBox();
                    double var15 = var14.maxY - var14.minY;
                    double var17 = var14.minY + var15 * var37 / var35;
                    double var19 = var14.minY + var15 * (var37 + 1) / var35;
                    Box var21 = new Box(var14.minX, var17, var14.minZ, var14.maxX, var19, var14.maxZ);
                    if (this.world.containsBlockWithMaterial(var21, Material.WATER)) {
                        var36 += 1.0 / var35;
                    }
                }

                if (!this.world.isClient && var36 > 0.0) {
                    ServerWorld var38 = (ServerWorld)this.world;
                    int var40 = 1;
                    BlockPos var41 = new BlockPos(this).up();
                    if (this.random.nextFloat() < 0.25F && this.world.hasRain(var41)) {
                        var40 = 2;
                    }

                    if (this.random.nextFloat() < 0.5F && !this.world.hasDirectSunlight(var41)) {
                        var40--;
                    }

                    if (this.hookCountdown > 0) {
                        this.hookCountdown--;
                        if (this.hookCountdown <= 0) {
                            this.waitCountdown = 0;
                            this.fishTravelCountdown = 0;
                        }
                    } else if (this.fishTravelCountdown > 0) {
                        this.fishTravelCountdown -= var40;
                        if (this.fishTravelCountdown <= 0) {
                            this.velocityY -= 0.2F;
                            this.playSound("random.splash", 0.25F, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                            float var16 = MathHelper.floor(this.getBoundingBox().minY);
                            var38.addParticle(
                                ParticleType.BUBBLE, this.x, var16 + 1.0F, this.z, (int)(1.0F + this.width * 20.0F), this.width, 0.0, this.width, 0.2F
                            );
                            var38.addParticle(
                                ParticleType.WATER_WAKE, this.x, var16 + 1.0F, this.z, (int)(1.0F + this.width * 20.0F), this.width, 0.0, this.width, 0.2F
                            );
                            this.hookCountdown = MathHelper.nextInt(this.random, 10, 30);
                        } else {
                            this.fishAngle = (float)(this.fishAngle + this.random.nextGaussian() * 4.0);
                            float var42 = this.fishAngle * (float) (Math.PI / 180.0);
                            float var44 = MathHelper.sin(var42);
                            float var18 = MathHelper.cos(var42);
                            double var47 = this.x + var44 * this.fishTravelCountdown * 0.1F;
                            double var49 = MathHelper.floor(this.getBoundingBox().minY) + 1.0F;
                            double var23 = this.z + var18 * this.fishTravelCountdown * 0.1F;
                            if (this.random.nextFloat() < 0.15F) {
                                var38.addParticle(ParticleType.BUBBLE, var47, var49 - 0.1F, var23, 1, var44, 0.1, var18, 0.0);
                            }

                            float var25 = var44 * 0.04F;
                            float var26 = var18 * 0.04F;
                            var38.addParticle(ParticleType.WATER_WAKE, var47, var49, var23, 0, var26, 0.01, -var25, 1.0);
                            var38.addParticle(ParticleType.WATER_WAKE, var47, var49, var23, 0, -var26, 0.01, var25, 1.0);
                        }
                    } else if (this.waitCountdown > 0) {
                        this.waitCountdown -= var40;
                        float var43 = 0.15F;
                        if (this.waitCountdown < 20) {
                            var43 = (float)(var43 + (20 - this.waitCountdown) * 0.05);
                        } else if (this.waitCountdown < 40) {
                            var43 = (float)(var43 + (40 - this.waitCountdown) * 0.02);
                        } else if (this.waitCountdown < 60) {
                            var43 = (float)(var43 + (60 - this.waitCountdown) * 0.01);
                        }

                        if (this.random.nextFloat() < var43) {
                            float var45 = MathHelper.nextFloat(this.random, 0.0F, 360.0F) * (float) (Math.PI / 180.0);
                            float var46 = MathHelper.nextFloat(this.random, 25.0F, 60.0F);
                            double var48 = this.x + MathHelper.sin(var45) * var46 * 0.1F;
                            double var50 = MathHelper.floor(this.getBoundingBox().minY) + 1.0F;
                            double var51 = this.z + MathHelper.cos(var45) * var46 * 0.1F;
                            var38.addParticle(ParticleType.WATER, var48, var50, var51, 2 + this.random.nextInt(2), 0.1F, 0.0, 0.1F, 0.0);
                        }

                        if (this.waitCountdown <= 0) {
                            this.fishAngle = MathHelper.nextFloat(this.random, 0.0F, 360.0F);
                            this.fishTravelCountdown = MathHelper.nextInt(this.random, 20, 80);
                        }
                    } else {
                        this.waitCountdown = MathHelper.nextInt(this.random, 100, 900);
                        this.waitCountdown = this.waitCountdown - EnchantmentHelper.getLure(this.thrower) * 20 * 5;
                    }

                    if (this.hookCountdown > 0) {
                        this.velocityY = this.velocityY - this.random.nextFloat() * this.random.nextFloat() * this.random.nextFloat() * 0.2;
                    }
                }

                double var39 = var36 * 2.0 - 1.0;
                this.velocityY += 0.04F * var39;
                if (var36 > 0.0) {
                    var34 = (float)(var34 * 0.9);
                    this.velocityY *= 0.8;
                }

                this.velocityX *= var34;
                this.velocityY *= var34;
                this.velocityZ *= var34;
                this.updatePosition(this.x, this.y, this.z);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void updateTrackedPositionAndAngles(double var1, double var3, double var5, float var7, float var8, int var9, boolean var10) {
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
        Identifier var2 = (Identifier)Block.REGISTRY.getIdentifier(this.inBlock);
        var1.putString("inTile", var2 == null ? "" : var2.toString());
        var1.putByte("shake", (byte)this.shake);
        var1.putByte("inGround", (byte)(this.inGround ? 1 : 0));
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        this.posX = var1.getShort("xTile");
        this.posY = var1.getShort("yTile");
        this.posZ = var1.getShort("zTile");
        if (var1.contains("inTile", 8)) {
            this.inBlock = Block.get(var1.getString("inTile"));
        } else {
            this.inBlock = Block.getById(var1.getByte("inTile") & 255);
        }

        this.shake = var1.getByte("shake") & 255;
        this.inGround = var1.getByte("inGround") == 1;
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
        } else if (this.hookCountdown > 0) {
            ItemEntity var13 = new ItemEntity(this.world, this.x, this.y, this.z, this.getResult());
            double var3 = this.thrower.x - this.x;
            double var5 = this.thrower.y - this.y;
            double var7 = this.thrower.z - this.z;
            double var9 = MathHelper.sqrt(var3 * var3 + var5 * var5 + var7 * var7);
            double var11 = 0.1;
            var13.velocityX = var3 * var11;
            var13.velocityY = var5 * var11 + MathHelper.sqrt(var9) * 0.08;
            var13.velocityZ = var7 * var11;
            this.world.spawnEntity(var13);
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

    private ItemStack getResult() {
        float var1 = this.world.random.nextFloat();
        int var2 = EnchantmentHelper.getLuckOfTheSea(this.thrower);
        int var3 = EnchantmentHelper.getLure(this.thrower);
        float var4 = 0.1F - var2 * 0.025F - var3 * 0.01F;
        float var5 = 0.05F + var2 * 0.01F - var3 * 0.01F;
        var4 = MathHelper.clamp(var4, 0.0F, 1.0F);
        var5 = MathHelper.clamp(var5, 0.0F, 1.0F);
        if (var1 < var4) {
            this.thrower.incrementStat(Stats.JUNK_FISHED);
            return ((WeightedRandomFishingLoot)Weighting.method_10887(this.random, JUNK_LOOT)).getItemStack(this.random);
        } else {
            var1 -= var4;
            if (var1 < var5) {
                this.thrower.incrementStat(Stats.TREASURE_FISHED);
                return ((WeightedRandomFishingLoot)Weighting.method_10887(this.random, TREASURE_LOOT)).getItemStack(this.random);
            } else {
                var1 -= var5;
                this.thrower.incrementStat(Stats.FISH_CAUGHT);
                return ((WeightedRandomFishingLoot)Weighting.method_10887(this.random, FISHING_LOOT)).getItemStack(this.random);
            }
        }
    }

    @Override
    public void remove() {
        super.remove();
        if (this.thrower != null) {
            this.thrower.fishHook = null;
        }
    }
}

