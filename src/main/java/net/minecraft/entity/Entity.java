package net.minecraft.entity;

import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractFluidBlock;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.ProtectionEnchantment;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.EntityBoundaryEnum;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.crash.provider.world.EntityNameProvider;
import net.minecraft.util.crash.provider.world.EntityTypeProvider;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public abstract class Entity {
    private static int entityCount = 0;
    public int id = entityCount++;
    public double renderDistanceMultiplier = 1.0;
    public boolean inanimate = false;
    public Entity rider;
    public Entity vehicle;
    public boolean teleporting;
    public World world;
    public double prevX;
    public double prevY;
    public double prevZ;
    public double x;
    public double y;
    public double z;
    public double velocityX;
    public double velocityY;
    public double velocityZ;
    public float yaw;
    public float pitch;
    public float prevYaw;
    public float prevPitch;
    public final Box boundingBox = Box.of(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
    public boolean onGround = false;
    public boolean horizontalCollision;
    public boolean verticalCollision;
    public boolean colliding = false;
    public boolean velocityModified = false;
    protected boolean inWeb;
    public boolean field_3203 = true;
    public boolean removed = false;
    public float heightOffset = 0.0F;
    public float width = 0.6F;
    public float height = 1.8F;
    public float prevHorizontalSpeed = 0.0F;
    public float horizontalSpeed = 0.0F;
    public float distanceTraveled = 0.0F;
    public float fallDistance = 0.0F;
    private int field_3233 = 1;
    public double prevTickX;
    public double prevTickY;
    public double prevTickZ;
    public float field_3214 = 0.0F;
    public float stepHeight = 0.0F;
    public boolean noClip = false;
    public float pushSpeedReduction = 0.0F;
    protected Random random = new Random();
    public int ticksAlive = 0;
    public int fireResistance = 1;
    private int fireTicks = 0;
    protected boolean touchingWater = false;
    public int timeUntilRegen = 0;
    private boolean firstUpdate = true;
    @Environment(EnvType.CLIENT)
    public String skinUrl;
    @Environment(EnvType.CLIENT)
    public String field_3236;
    protected boolean isFireImmune = false;
    protected DataTracker dataTracker = new DataTracker();
    private double vehiclePitch;
    private double vehicleYaw;
    public boolean updateNeeded = false;
    public int chunkX;
    public int chunkY;
    public int chunkZ;
    @Environment(EnvType.CLIENT)
    public int trackedX;
    @Environment(EnvType.CLIENT)
    public int trackedY;
    @Environment(EnvType.CLIENT)
    public int trackedZ;
    public boolean ignoreCameraFrustum;
    public boolean velocityDirty;
    public int netherPortalCooldown;
    protected boolean changingDimension;
    protected int netherPortalTime;
    public int dimension;
    protected int lastNetherPortalAxis = 0;
    private boolean invulnerable = false;
    private UUID playerUuid = UUID.randomUUID();
    public EntityBoundaryEnum field_3232 = EntityBoundaryEnum.SIZE_2;

    public Entity(World var1) {
        this.world = var1;
        this.updatePosition(0.0, 0.0, 0.0);
        if (var1 != null) {
            this.dimension = var1.dimension.dimensionType;
        }

        this.dataTracker.track(0, (byte)0);
        this.dataTracker.track(1, (short)300);
        this.initDataTracker();
    }

    protected abstract void initDataTracker();

    public DataTracker getDataTracker() {
        return this.dataTracker;
    }

    @Override
    public boolean equals(Object var1) {
        return var1 instanceof Entity ? ((Entity)var1).id == this.id : false;
    }

    @Override
    public int hashCode() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    protected void afterSpawn() {
        if (this.world != null) {
            while (this.y > 0.0) {
                this.updatePosition(this.x, this.y, this.z);
                if (this.world.doesBoxCollide(this, this.boundingBox).isEmpty()) {
                    break;
                }

                this.y++;
            }

            this.velocityX = this.velocityY = this.velocityZ = 0.0;
            this.pitch = 0.0F;
        }
    }

    public void remove() {
        this.removed = true;
    }

    protected void setBounds(float var1, float var2) {
        if (var1 != this.width || var2 != this.height) {
            this.width = var1;
            this.height = var2;
            this.boundingBox.maxX = this.boundingBox.minX + this.width;
            this.boundingBox.maxZ = this.boundingBox.minZ + this.width;
            this.boundingBox.maxY = this.boundingBox.minY + this.height;
        }

        float var3 = var1 % 2.0F;
        if (var3 < 0.375) {
            this.field_3232 = EntityBoundaryEnum.SIZE_1;
        } else if (var3 < 0.75) {
            this.field_3232 = EntityBoundaryEnum.SIZE_2;
        } else if (var3 < 1.0) {
            this.field_3232 = EntityBoundaryEnum.SIZE_3;
        } else if (var3 < 1.375) {
            this.field_3232 = EntityBoundaryEnum.SIZE_4;
        } else if (var3 < 1.75) {
            this.field_3232 = EntityBoundaryEnum.SIZE_5;
        } else {
            this.field_3232 = EntityBoundaryEnum.SIZE_6;
        }
    }

    protected void setRotation(float var1, float var2) {
        this.yaw = var1 % 360.0F;
        this.pitch = var2 % 360.0F;
    }

    public void updatePosition(double var1, double var3, double var5) {
        this.x = var1;
        this.y = var3;
        this.z = var5;
        float var7 = this.width / 2.0F;
        float var8 = this.height;
        this.boundingBox
            .set(
                var1 - var7,
                var3 - this.heightOffset + this.field_3214,
                var5 - var7,
                var1 + var7,
                var3 - this.heightOffset + this.field_3214 + var8,
                var5 + var7
            );
    }

    @Environment(EnvType.CLIENT)
    public void increaseTransforms(float var1, float var2) {
        float var3 = this.pitch;
        float var4 = this.yaw;
        this.yaw = (float)(this.yaw + var1 * 0.15);
        this.pitch = (float)(this.pitch - var2 * 0.15);
        if (this.pitch < -90.0F) {
            this.pitch = -90.0F;
        }

        if (this.pitch > 90.0F) {
            this.pitch = 90.0F;
        }

        this.prevPitch = this.prevPitch + (this.pitch - var3);
        this.prevYaw = this.prevYaw + (this.yaw - var4);
    }

    public void tick() {
        this.baseTick();
    }

    public void baseTick() {
        this.world.profiler.push("entityBaseTick");
        if (this.vehicle != null && this.vehicle.removed) {
            this.vehicle = null;
        }

        this.prevHorizontalSpeed = this.horizontalSpeed;
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        this.prevPitch = this.pitch;
        this.prevYaw = this.yaw;
        if (!this.world.isClient && this.world instanceof ServerWorld) {
            this.world.profiler.push("portal");
            MinecraftServer var1 = ((ServerWorld)this.world).getServer();
            int var2 = this.getMaxNetherPortalTime();
            if (this.changingDimension) {
                if (var1.isNetherAllowed()) {
                    if (this.vehicle == null && this.netherPortalTime++ >= var2) {
                        this.netherPortalTime = var2;
                        this.netherPortalCooldown = this.getDefaultNetherPortalCooldown();
                        byte var3;
                        if (this.world.dimension.dimensionType == -1) {
                            var3 = 0;
                        } else {
                            var3 = -1;
                        }

                        this.teleportToDimension(var3);
                    }

                    this.changingDimension = false;
                }
            } else {
                if (this.netherPortalTime > 0) {
                    this.netherPortalTime -= 4;
                }

                if (this.netherPortalTime < 0) {
                    this.netherPortalTime = 0;
                }
            }

            if (this.netherPortalCooldown > 0) {
                this.netherPortalCooldown--;
            }

            this.world.profiler.pop();
        }

        if (this.isSprinting() && !this.isTouchingWater()) {
            int var5 = MathHelper.floor(this.x);
            int var6 = MathHelper.floor(this.y - 0.2F - this.heightOffset);
            int var7 = MathHelper.floor(this.z);
            int var4 = this.world.getBlock(var5, var6, var7);
            if (var4 > 0) {
                this.world
                    .spawnParticle(
                        "tilecrack_" + var4 + "_" + this.world.getBlockData(var5, var6, var7),
                        this.x + (this.random.nextFloat() - 0.5) * this.width,
                        this.boundingBox.minY + 0.1,
                        this.z + (this.random.nextFloat() - 0.5) * this.width,
                        -this.velocityX * 4.0,
                        1.5,
                        -this.velocityZ * 4.0
                    );
            }
        }

        this.updateWaterState();
        if (this.world.isClient) {
            this.fireTicks = 0;
        } else if (this.fireTicks > 0) {
            if (this.isFireImmune) {
                this.fireTicks -= 4;
                if (this.fireTicks < 0) {
                    this.fireTicks = 0;
                }
            } else {
                if (this.fireTicks % 20 == 0) {
                    this.damage(DamageSource.ON_FIRE, 1);
                }

                this.fireTicks--;
            }
        }

        if (this.method_2469()) {
            this.setOnFireFromLava();
            this.fallDistance *= 0.5F;
        }

        if (this.y < -64.0) {
            this.destroy();
        }

        if (!this.world.isClient) {
            this.setFlag(0, this.fireTicks > 0);
            this.setFlag(2, this.vehicle != null);
        }

        this.firstUpdate = false;
        this.world.profiler.pop();
    }

    public int getMaxNetherPortalTime() {
        return 0;
    }

    protected void setOnFireFromLava() {
        if (!this.isFireImmune) {
            this.damage(DamageSource.LAVA, 4);
            this.setOnFireFor(15);
        }
    }

    public void setOnFireFor(int var1) {
        int var2 = var1 * 20;
        var2 = ProtectionEnchantment.method_4659(this, var2);
        if (this.fireTicks < var2) {
            this.fireTicks = var2;
        }
    }

    public void extinguish() {
        this.fireTicks = 0;
    }

    protected void destroy() {
        this.remove();
    }

    public boolean doesNotCollide(double var1, double var3, double var5) {
        Box var7 = this.boundingBox.method_592(var1, var3, var5);
        List var8 = this.world.doesBoxCollide(this, var7);
        return !var8.isEmpty() ? false : !this.world.containsFluid(var7);
    }

    public void move(double var1, double var3, double var5) {
        if (this.noClip) {
            this.boundingBox.offset(var1, var3, var5);
            this.x = (this.boundingBox.minX + this.boundingBox.maxX) / 2.0;
            this.y = this.boundingBox.minY + this.heightOffset - this.field_3214;
            this.z = (this.boundingBox.minZ + this.boundingBox.maxZ) / 2.0;
        } else {
            this.world.profiler.push("move");
            this.field_3214 *= 0.4F;
            double var7 = this.x;
            double var9 = this.y;
            double var11 = this.z;
            if (this.inWeb) {
                this.inWeb = false;
                var1 *= 0.25;
                var3 *= 0.05F;
                var5 *= 0.25;
                this.velocityX = 0.0;
                this.velocityY = 0.0;
                this.velocityZ = 0.0;
            }

            double var13 = var1;
            double var15 = var3;
            double var17 = var5;
            Box var19 = this.boundingBox.method_591();
            boolean var20 = this.onGround && this.isSneaking() && this instanceof PlayerEntity;
            if (var20) {
                double var21 = 0.05;

                while (var1 != 0.0 && this.world.doesBoxCollide(this, this.boundingBox.method_592(var1, -1.0, 0.0)).isEmpty()) {
                    if (var1 < var21 && var1 >= -var21) {
                        var1 = 0.0;
                    } else if (var1 > 0.0) {
                        var1 -= var21;
                    } else {
                        var1 += var21;
                    }

                    var13 = var1;
                }

                for (; var5 != 0.0 && this.world.doesBoxCollide(this, this.boundingBox.method_592(0.0, -1.0, var5)).isEmpty(); var17 = var5) {
                    if (var5 < var21 && var5 >= -var21) {
                        var5 = 0.0;
                    } else if (var5 > 0.0) {
                        var5 -= var21;
                    } else {
                        var5 += var21;
                    }
                }

                while (var1 != 0.0 && var5 != 0.0 && this.world.doesBoxCollide(this, this.boundingBox.method_592(var1, -1.0, var5)).isEmpty()) {
                    if (var1 < var21 && var1 >= -var21) {
                        var1 = 0.0;
                    } else if (var1 > 0.0) {
                        var1 -= var21;
                    } else {
                        var1 += var21;
                    }

                    if (var5 < var21 && var5 >= -var21) {
                        var5 = 0.0;
                    } else if (var5 > 0.0) {
                        var5 -= var21;
                    } else {
                        var5 += var21;
                    }

                    var13 = var1;
                    var17 = var5;
                }
            }

            List var35 = this.world.doesBoxCollide(this, this.boundingBox.stretch(var1, var3, var5));

            for (int var22 = 0; var22 < var35.size(); var22++) {
                var3 = ((Box)var35.get(var22)).method_589(this.boundingBox, var3);
            }

            this.boundingBox.offset(0.0, var3, 0.0);
            if (!this.field_3203 && var15 != var3) {
                var5 = 0.0;
                var3 = 0.0;
                var1 = 0.0;
            }

            boolean var37 = this.onGround || var15 != var3 && var15 < 0.0;

            for (int var23 = 0; var23 < var35.size(); var23++) {
                var1 = ((Box)var35.get(var23)).method_583(this.boundingBox, var1);
            }

            this.boundingBox.offset(var1, 0.0, 0.0);
            if (!this.field_3203 && var13 != var1) {
                var5 = 0.0;
                var3 = 0.0;
                var1 = 0.0;
            }

            for (int var38 = 0; var38 < var35.size(); var38++) {
                var5 = ((Box)var35.get(var38)).method_594(this.boundingBox, var5);
            }

            this.boundingBox.offset(0.0, 0.0, var5);
            if (!this.field_3203 && var17 != var5) {
                var5 = 0.0;
                var3 = 0.0;
                var1 = 0.0;
            }

            if (this.stepHeight > 0.0F && var37 && (var20 || this.field_3214 < 0.05F) && (var13 != var1 || var17 != var5)) {
                double var39 = var1;
                double var25 = var3;
                double var27 = var5;
                var1 = var13;
                var3 = this.stepHeight;
                var5 = var17;
                Box var29 = this.boundingBox.method_591();
                this.boundingBox.copyFrom(var19);
                var35 = this.world.doesBoxCollide(this, this.boundingBox.stretch(var1, var3, var5));

                for (int var30 = 0; var30 < var35.size(); var30++) {
                    var3 = ((Box)var35.get(var30)).method_589(this.boundingBox, var3);
                }

                this.boundingBox.offset(0.0, var3, 0.0);
                if (!this.field_3203 && var15 != var3) {
                    var5 = 0.0;
                    var3 = 0.0;
                    var1 = 0.0;
                }

                for (int var45 = 0; var45 < var35.size(); var45++) {
                    var1 = ((Box)var35.get(var45)).method_583(this.boundingBox, var1);
                }

                this.boundingBox.offset(var1, 0.0, 0.0);
                if (!this.field_3203 && var13 != var1) {
                    var5 = 0.0;
                    var3 = 0.0;
                    var1 = 0.0;
                }

                for (int var46 = 0; var46 < var35.size(); var46++) {
                    var5 = ((Box)var35.get(var46)).method_594(this.boundingBox, var5);
                }

                this.boundingBox.offset(0.0, 0.0, var5);
                if (!this.field_3203 && var17 != var5) {
                    var5 = 0.0;
                    var3 = 0.0;
                    var1 = 0.0;
                }

                if (!this.field_3203 && var15 != var3) {
                    var5 = 0.0;
                    var3 = 0.0;
                    var1 = 0.0;
                } else {
                    var3 = -this.stepHeight;

                    for (int var47 = 0; var47 < var35.size(); var47++) {
                        var3 = ((Box)var35.get(var47)).method_589(this.boundingBox, var3);
                    }

                    this.boundingBox.offset(0.0, var3, 0.0);
                }

                if (var39 * var39 + var27 * var27 >= var1 * var1 + var5 * var5) {
                    var1 = var39;
                    var3 = var25;
                    var5 = var27;
                    this.boundingBox.copyFrom(var29);
                }
            }

            this.world.profiler.pop();
            this.world.profiler.push("rest");
            this.x = (this.boundingBox.minX + this.boundingBox.maxX) / 2.0;
            this.y = this.boundingBox.minY + this.heightOffset - this.field_3214;
            this.z = (this.boundingBox.minZ + this.boundingBox.maxZ) / 2.0;
            this.horizontalCollision = var13 != var1 || var17 != var5;
            this.verticalCollision = var15 != var3;
            this.onGround = var15 != var3 && var15 < 0.0;
            this.colliding = this.horizontalCollision || this.verticalCollision;
            this.method_2489(var3, this.onGround);
            if (var13 != var1) {
                this.velocityX = 0.0;
            }

            if (var15 != var3) {
                this.velocityY = 0.0;
            }

            if (var17 != var5) {
                this.velocityZ = 0.0;
            }

            double var40 = this.x - var7;
            double var41 = this.y - var9;
            double var42 = this.z - var11;
            if (this.canClimb() && !var20 && this.vehicle == null) {
                int var43 = MathHelper.floor(this.x);
                int var48 = MathHelper.floor(this.y - 0.2F - this.heightOffset);
                int var31 = MathHelper.floor(this.z);
                int var32 = this.world.getBlock(var43, var48, var31);
                if (var32 == 0) {
                    int var33 = this.world.getBlockType(var43, var48 - 1, var31);
                    if (var33 == 11 || var33 == 32 || var33 == 21) {
                        var32 = this.world.getBlock(var43, var48 - 1, var31);
                    }
                }

                if (var32 != Block.LADDER_BLOCK.id) {
                    var41 = 0.0;
                }

                this.horizontalSpeed = (float)(this.horizontalSpeed + MathHelper.sqrt(var40 * var40 + var42 * var42) * 0.6);
                this.distanceTraveled = (float)(this.distanceTraveled + MathHelper.sqrt(var40 * var40 + var41 * var41 + var42 * var42) * 0.6);
                if (this.distanceTraveled > this.field_3233 && var32 > 0) {
                    this.field_3233 = (int)this.distanceTraveled + 1;
                    if (this.isTouchingWater()) {
                        float var49 = MathHelper.sqrt(
                                this.velocityX * this.velocityX * 0.2F + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ * 0.2F
                            )
                            * 0.35F;
                        if (var49 > 1.0F) {
                            var49 = 1.0F;
                        }

                        this.playSound("liquid.swim", var49, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                    }

                    this.method_2494(var43, var48, var31, var32);
                    Block.BLOCKS[var32].method_437(this.world, var43, var48, var31, this);
                }
            }

            this.checkBlockCollision();
            boolean var44 = this.tickFire();
            if (this.world.containsFireSource(this.boundingBox.increment(0.001, 0.001, 0.001))) {
                this.burn(1);
                if (!var44) {
                    this.fireTicks++;
                    if (this.fireTicks == 0) {
                        this.setOnFireFor(8);
                    }
                }
            } else if (this.fireTicks <= 0) {
                this.fireTicks = -this.fireResistance;
            }

            if (var44 && this.fireTicks > 0) {
                this.playSound("random.fizz", 0.7F, 1.6F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                this.fireTicks = -this.fireResistance;
            }

            this.world.profiler.pop();
        }
    }

    protected void checkBlockCollision() {
        int var1 = MathHelper.floor(this.boundingBox.minX + 0.001);
        int var2 = MathHelper.floor(this.boundingBox.minY + 0.001);
        int var3 = MathHelper.floor(this.boundingBox.minZ + 0.001);
        int var4 = MathHelper.floor(this.boundingBox.maxX - 0.001);
        int var5 = MathHelper.floor(this.boundingBox.maxY - 0.001);
        int var6 = MathHelper.floor(this.boundingBox.maxZ - 0.001);
        if (this.world.isRegionLoaded(var1, var2, var3, var4, var5, var6)) {
            for (int var7 = var1; var7 <= var4; var7++) {
                for (int var8 = var2; var8 <= var5; var8++) {
                    for (int var9 = var3; var9 <= var6; var9++) {
                        int var10 = this.world.getBlock(var7, var8, var9);
                        if (var10 > 0) {
                            Block.BLOCKS[var10].onEntityCollision(this.world, var7, var8, var9, this);
                        }
                    }
                }
            }
        }
    }

    protected void method_2494(int var1, int var2, int var3, int var4) {
        BlockSoundGroup var5 = Block.BLOCKS[var4].soundGroup;
        if (this.world.getBlock(var1, var2 + 1, var3) == Block.SNOW_LAYER.id) {
            var5 = Block.SNOW_LAYER.soundGroup;
            this.playSound(var5.getStepId(), var5.getVolume() * 0.15F, var5.getPitch());
        } else if (!Block.BLOCKS[var4].material.isFluid()) {
            this.playSound(var5.getStepId(), var5.getVolume() * 0.15F, var5.getPitch());
        }
    }

    public void playSound(String var1, float var2, float var3) {
        this.world.playSound(this, var1, var2, var3);
    }

    protected boolean canClimb() {
        return true;
    }

    protected void method_2489(double var1, boolean var3) {
        if (var3) {
            if (this.fallDistance > 0.0F) {
                this.method_2490(this.fallDistance);
                this.fallDistance = 0.0F;
            }
        } else if (var1 < 0.0) {
            this.fallDistance = (float)(this.fallDistance - var1);
        }
    }

    public Box getBox() {
        return null;
    }

    protected void burn(int var1) {
        if (!this.isFireImmune) {
            this.damage(DamageSource.FIRE, var1);
        }
    }

    public final boolean isFireImmune() {
        return this.isFireImmune;
    }

    protected void method_2490(float var1) {
        if (this.rider != null) {
            this.rider.method_2490(var1);
        }
    }

    public boolean tickFire() {
        return this.touchingWater
            || this.world.isBeingRainedOn(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z))
            || this.world.isBeingRainedOn(MathHelper.floor(this.x), MathHelper.floor(this.y + this.height), MathHelper.floor(this.z));
    }

    /**
     * Returns whether this entity's hitbox is touching water fluid.
     */
    public boolean isTouchingWater() {
        return this.touchingWater;
    }

    public boolean updateWaterState() {
        if (this.world.method_3610(this.boundingBox.expand(0.0, -0.4F, 0.0).increment(0.001, 0.001, 0.001), Material.WATER, this)) {
            if (!this.touchingWater && !this.firstUpdate) {
                float var1 = MathHelper.sqrt(this.velocityX * this.velocityX * 0.2F + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ * 0.2F)
                    * 0.2F;
                if (var1 > 1.0F) {
                    var1 = 1.0F;
                }

                this.playSound("liquid.splash", var1, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                float var2 = MathHelper.floor(this.boundingBox.minY);

                for (int var3 = 0; var3 < 1.0F + this.width * 20.0F; var3++) {
                    float var4 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width;
                    float var5 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width;
                    this.world
                        .spawnParticle(
                            "bubble",
                            this.x + var4,
                            var2 + 1.0F,
                            this.z + var5,
                            this.velocityX,
                            this.velocityY - this.random.nextFloat() * 0.2F,
                            this.velocityZ
                        );
                }

                for (int var6 = 0; var6 < 1.0F + this.width * 20.0F; var6++) {
                    float var7 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width;
                    float var8 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width;
                    this.world.spawnParticle("splash", this.x + var7, var2 + 1.0F, this.z + var8, this.velocityX, this.velocityY, this.velocityZ);
                }
            }

            this.fallDistance = 0.0F;
            this.touchingWater = true;
            this.fireTicks = 0;
        } else {
            this.touchingWater = false;
        }

        return this.touchingWater;
    }

    public boolean isSubmergedIn(Material var1) {
        double var2 = this.y + this.getEyeHeight();
        int var4 = MathHelper.floor(this.x);
        int var5 = MathHelper.floor(MathHelper.floor(var2));
        int var6 = MathHelper.floor(this.z);
        int var7 = this.world.getBlock(var4, var5, var6);
        if (var7 != 0 && Block.BLOCKS[var7].material == var1) {
            float var8 = AbstractFluidBlock.getHeightPercent(this.world.getBlockData(var4, var5, var6)) - 0.11111111F;
            float var9 = var5 + 1 - var8;
            return var2 < var9;
        } else {
            return false;
        }
    }

    public float getEyeHeight() {
        return 0.0F;
    }

    public boolean method_2469() {
        return this.world.containsMaterial(this.boundingBox.expand(-0.1F, -0.4F, -0.1F), Material.LAVA);
    }

    public void updateVelocity(float var1, float var2, float var3) {
        float var4 = var1 * var1 + var2 * var2;
        if (!(var4 < 1.0E-4F)) {
            var4 = MathHelper.sqrt(var4);
            if (var4 < 1.0F) {
                var4 = 1.0F;
            }

            var4 = var3 / var4;
            var1 *= var4;
            var2 *= var4;
            float var5 = MathHelper.sin(this.yaw * (float) Math.PI / 180.0F);
            float var6 = MathHelper.cos(this.yaw * (float) Math.PI / 180.0F);
            this.velocityX += var1 * var6 - var2 * var5;
            this.velocityZ += var2 * var6 + var1 * var5;
        }
    }

    public float getBrightnessAtEyes(float var1) {
        int var2 = MathHelper.floor(this.x);
        int var3 = MathHelper.floor(this.z);
        if (this.world.isPosLoaded(var2, 0, var3)) {
            double var4 = (this.boundingBox.maxY - this.boundingBox.minY) * 0.66;
            int var6 = MathHelper.floor(this.y - this.heightOffset + var4);
            return this.world.getBrightness(var2, var6, var3);
        } else {
            return 0.0F;
        }
    }

    @Environment(EnvType.CLIENT)
    public int getLightmapCoordinates(float var1) {
        int var2 = MathHelper.floor(this.x);
        int var3 = MathHelper.floor(this.z);
        if (this.world.isPosLoaded(var2, 0, var3)) {
            double var4 = (this.boundingBox.maxY - this.boundingBox.minY) * 0.66;
            int var6 = MathHelper.floor(this.y - this.heightOffset + var4);
            return this.world.getLightmapCoordinates(var2, var6, var3, 0);
        } else {
            return 0;
        }
    }

    public void setWorld(World var1) {
        this.world = var1;
    }

    public void updatePositionAndAngles(double var1, double var3, double var5, float var7, float var8) {
        this.prevX = this.x = var1;
        this.prevY = this.y = var3;
        this.prevZ = this.z = var5;
        this.prevYaw = this.yaw = var7;
        this.prevPitch = this.pitch = var8;
        this.field_3214 = 0.0F;
        double var9 = this.prevYaw - var7;
        if (var9 < -180.0) {
            this.prevYaw += 360.0F;
        }

        if (var9 >= 180.0) {
            this.prevYaw -= 360.0F;
        }

        this.updatePosition(this.x, this.y, this.z);
        this.setRotation(var7, var8);
    }

    public void refreshPositionAndAngles(double var1, double var3, double var5, float var7, float var8) {
        this.prevTickX = this.prevX = this.x = var1;
        this.prevTickY = this.prevY = this.y = var3 + this.heightOffset;
        this.prevTickZ = this.prevZ = this.z = var5;
        this.yaw = var7;
        this.pitch = var8;
        this.updatePosition(this.x, this.y, this.z);
    }

    public float distanceTo(Entity var1) {
        float var2 = (float)(this.x - var1.x);
        float var3 = (float)(this.y - var1.y);
        float var4 = (float)(this.z - var1.z);
        return MathHelper.sqrt(var2 * var2 + var3 * var3 + var4 * var4);
    }

    public double squaredDistanceTo(double var1, double var3, double var5) {
        double var7 = this.x - var1;
        double var9 = this.y - var3;
        double var11 = this.z - var5;
        return var7 * var7 + var9 * var9 + var11 * var11;
    }

    public double distanceTo(double var1, double var3, double var5) {
        double var7 = this.x - var1;
        double var9 = this.y - var3;
        double var11 = this.z - var5;
        return MathHelper.sqrt(var7 * var7 + var9 * var9 + var11 * var11);
    }

    public double squaredDistanceTo(Entity var1) {
        double var2 = this.x - var1.x;
        double var4 = this.y - var1.y;
        double var6 = this.z - var1.z;
        return var2 * var2 + var4 * var4 + var6 * var6;
    }

    public void onPlayerCollision(PlayerEntity var1) {
    }

    public void pushAwayFrom(Entity var1) {
        if (var1.rider != this && var1.vehicle != this) {
            double var2 = var1.x - this.x;
            double var4 = var1.z - this.z;
            double var6 = MathHelper.absMax(var2, var4);
            if (var6 >= 0.01F) {
                var6 = MathHelper.sqrt(var6);
                var2 /= var6;
                var4 /= var6;
                double var8 = 1.0 / var6;
                if (var8 > 1.0) {
                    var8 = 1.0;
                }

                var2 *= var8;
                var4 *= var8;
                var2 *= 0.05F;
                var4 *= 0.05F;
                var2 *= 1.0F - this.pushSpeedReduction;
                var4 *= 1.0F - this.pushSpeedReduction;
                this.addVelocity(-var2, 0.0, -var4);
                var1.addVelocity(var2, 0.0, var4);
            }
        }
    }

    public void addVelocity(double var1, double var3, double var5) {
        this.velocityX += var1;
        this.velocityY += var3;
        this.velocityZ += var5;
        this.velocityDirty = true;
    }

    protected void scheduleVelocityUpdate() {
        this.velocityModified = true;
    }

    public boolean damage(DamageSource var1, int var2) {
        if (this.method_4447()) {
            return false;
        }

        this.scheduleVelocityUpdate();
        return false;
    }

    public boolean collides() {
        return false;
    }

    public boolean isPushable() {
        return false;
    }

    public void updateKilledAdvancementCriterion(Entity var1, int var2) {
    }

    public boolean saveSelfToNbt(NbtCompound var1) {
        String var2 = this.getSavedEntityId();
        if (!this.removed && var2 != null) {
            var1.putString("id", var2);
            this.writePlayerData(var1);
            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldRender(Vec3d var1) {
        double var2 = this.x - var1.x;
        double var4 = this.y - var1.y;
        double var6 = this.z - var1.z;
        double var8 = var2 * var2 + var4 * var4 + var6 * var6;
        return this.shouldRender(var8);
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldRender(double var1) {
        double var3 = this.boundingBox.getAverage();
        var3 *= 64.0 * this.renderDistanceMultiplier;
        return var1 < var3 * var3;
    }

    @Environment(EnvType.CLIENT)
    public String getTexture() {
        return null;
    }

    public boolean saveToNbt(NbtCompound var1) {
        String var2 = this.getSavedEntityId();
        if (!this.removed && var2 != null && this.rider == null) {
            var1.putString("id", var2);
            this.writePlayerData(var1);
            return true;
        } else {
            return false;
        }
    }

    public void writePlayerData(NbtCompound var1) {
        try {
            var1.put("Pos", this.toListNbt(this.x, this.y + this.field_3214, this.z));
            var1.put("Motion", this.toListNbt(this.velocityX, this.velocityY, this.velocityZ));
            var1.put("Rotation", this.toListNbt(this.yaw, this.pitch));
            var1.putFloat("FallDistance", this.fallDistance);
            var1.putShort("Fire", (short)this.fireTicks);
            var1.putShort("Air", (short)this.getAir());
            var1.putBoolean("OnGround", this.onGround);
            var1.putInt("Dimension", this.dimension);
            var1.putBoolean("Invulnerable", this.invulnerable);
            var1.putInt("PortalCooldown", this.netherPortalCooldown);
            var1.putLong("UUIDMost", this.playerUuid.getMostSignificantBits());
            var1.putLong("UUIDLeast", this.playerUuid.getLeastSignificantBits());
            this.writeCustomDataToNbt(var1);
            if (this.vehicle != null) {
                NbtCompound var2 = new NbtCompound("Riding");
                if (this.vehicle.saveSelfToNbt(var2)) {
                    var1.put("Riding", (NbtElement)var2);
                }
            }
        } catch (Throwable var5) {
            CrashReport var3 = CrashReport.create(var5, "Saving entity NBT");
            CrashReportSection var4 = var3.addElement("Entity being saved");
            this.populateCrashReport(var4);
            throw new CrashException(var3);
        }
    }

    public void fromNbt(NbtCompound var1) {
        try {
            NbtList var2 = var1.getList("Pos");
            NbtList var6 = var1.getList("Motion");
            NbtList var7 = var1.getList("Rotation");
            this.velocityX = ((NbtDouble)var6.getItem(0)).value;
            this.velocityY = ((NbtDouble)var6.getItem(1)).value;
            this.velocityZ = ((NbtDouble)var6.getItem(2)).value;
            if (Math.abs(this.velocityX) > 10.0) {
                this.velocityX = 0.0;
            }

            if (Math.abs(this.velocityY) > 10.0) {
                this.velocityY = 0.0;
            }

            if (Math.abs(this.velocityZ) > 10.0) {
                this.velocityZ = 0.0;
            }

            this.prevX = this.prevTickX = this.x = ((NbtDouble)var2.getItem(0)).value;
            this.prevY = this.prevTickY = this.y = ((NbtDouble)var2.getItem(1)).value;
            this.prevZ = this.prevTickZ = this.z = ((NbtDouble)var2.getItem(2)).value;
            this.prevYaw = this.yaw = ((NbtFloat)var7.getItem(0)).value;
            this.prevPitch = this.pitch = ((NbtFloat)var7.getItem(1)).value;
            this.fallDistance = var1.getFloat("FallDistance");
            this.fireTicks = var1.getShort("Fire");
            this.setAir(var1.getShort("Air"));
            this.onGround = var1.getBoolean("OnGround");
            this.dimension = var1.getInt("Dimension");
            this.invulnerable = var1.getBoolean("Invulnerable");
            this.netherPortalCooldown = var1.getInt("PortalCooldown");
            if (var1.contains("UUIDMost") && var1.contains("UUIDLeast")) {
                this.playerUuid = new UUID(var1.getLong("UUIDMost"), var1.getLong("UUIDLeast"));
            }

            this.updatePosition(this.x, this.y, this.z);
            this.setRotation(this.yaw, this.pitch);
            this.readCustomDataFromNbt(var1);
        } catch (Throwable var5) {
            CrashReport var3 = CrashReport.create(var5, "Loading entity NBT");
            CrashReportSection var4 = var3.addElement("Entity being loaded");
            this.populateCrashReport(var4);
            throw new CrashException(var3);
        }
    }

    protected final String getSavedEntityId() {
        return EntityType.getEntityName(this);
    }

    protected abstract void readCustomDataFromNbt(NbtCompound nbt);

    protected abstract void writeCustomDataToNbt(NbtCompound nbt);

    protected NbtList toListNbt(double... var1) {
        NbtList var2 = new NbtList();

        for (double var6 : var1) {
            var2.addItem(new NbtDouble(null, var6));
        }

        return var2;
    }

    protected NbtList toListNbt(float... var1) {
        NbtList var2 = new NbtList();

        for (float var6 : var1) {
            var2.addItem(new NbtFloat(null, var6));
        }

        return var2;
    }

    @Environment(EnvType.CLIENT)
    public float method_2475() {
        return this.height / 2.0F;
    }

    public ItemEntity method_2526(int var1, int var2) {
        return this.method_2493(var1, var2, 0.0F);
    }

    public ItemEntity method_2493(int var1, int var2, float var3) {
        return this.dropItem(new ItemStack(var1, var2, 0), var3);
    }

    public ItemEntity dropItem(ItemStack var1, float var2) {
        ItemEntity var3 = new ItemEntity(this.world, this.x, this.y + var2, this.z, var1);
        var3.pickupDelay = 10;
        this.world.spawnEntity(var3);
        return var3;
    }

    public boolean isAlive() {
        return !this.removed;
    }

    public boolean isInsideWall() {
        for (int var1 = 0; var1 < 8; var1++) {
            float var2 = ((var1 >> 0) % 2 - 0.5F) * this.width * 0.8F;
            float var3 = ((var1 >> 1) % 2 - 0.5F) * 0.1F;
            float var4 = ((var1 >> 2) % 2 - 0.5F) * this.width * 0.8F;
            int var5 = MathHelper.floor(this.x + var2);
            int var6 = MathHelper.floor(this.y + this.getEyeHeight() + var3);
            int var7 = MathHelper.floor(this.z + var4);
            if (this.world.isBlockSolid(var5, var6, var7)) {
                return true;
            }
        }

        return false;
    }

    public boolean method_2537(PlayerEntity var1) {
        return false;
    }

    public Box getHardCollisionBox(Entity var1) {
        return null;
    }

    public void tickRiding() {
        if (this.vehicle.removed) {
            this.vehicle = null;
        } else {
            this.velocityX = 0.0;
            this.velocityY = 0.0;
            this.velocityZ = 0.0;
            this.tick();
            if (this.vehicle != null) {
                this.vehicle.updatePassengerPosition();
                this.vehicleYaw = this.vehicleYaw + (this.vehicle.yaw - this.vehicle.prevYaw);
                this.vehiclePitch = this.vehiclePitch + (this.vehicle.pitch - this.vehicle.prevPitch);

                while (this.vehicleYaw >= 180.0) {
                    this.vehicleYaw -= 360.0;
                }

                while (this.vehicleYaw < -180.0) {
                    this.vehicleYaw += 360.0;
                }

                while (this.vehiclePitch >= 180.0) {
                    this.vehiclePitch -= 360.0;
                }

                while (this.vehiclePitch < -180.0) {
                    this.vehiclePitch += 360.0;
                }

                double var1 = this.vehicleYaw * 0.5;
                double var3 = this.vehiclePitch * 0.5;
                float var5 = 10.0F;
                if (var1 > var5) {
                    var1 = var5;
                }

                if (var1 < -var5) {
                    var1 = -var5;
                }

                if (var3 > var5) {
                    var3 = var5;
                }

                if (var3 < -var5) {
                    var3 = -var5;
                }

                this.vehicleYaw -= var1;
                this.vehiclePitch -= var3;
                this.yaw = (float)(this.yaw + var1);
                this.pitch = (float)(this.pitch + var3);
            }
        }
    }

    public void updatePassengerPosition() {
        if (this.rider != null) {
            if (!(this.rider instanceof PlayerEntity) || !((PlayerEntity)this.rider).method_3182()) {
                this.rider.prevTickX = this.prevTickX;
                this.rider.prevTickY = this.prevTickY + this.getMountedHeightOffset() + this.rider.getHeightOffset();
                this.rider.prevTickZ = this.prevTickZ;
            }

            this.rider.updatePosition(this.x, this.y + this.getMountedHeightOffset() + this.rider.getHeightOffset(), this.z);
        }
    }

    public double getHeightOffset() {
        return this.heightOffset;
    }

    public double getMountedHeightOffset() {
        return this.height * 0.75;
    }

    public void startRiding(Entity var1) {
        this.vehiclePitch = 0.0;
        this.vehicleYaw = 0.0;
        if (var1 == null) {
            if (this.vehicle != null) {
                this.refreshPositionAndAngles(this.vehicle.x, this.vehicle.boundingBox.minY + this.vehicle.height, this.vehicle.z, this.yaw, this.pitch);
                this.vehicle.rider = null;
            }

            this.vehicle = null;
        } else {
            if (this.vehicle != null) {
                this.vehicle.rider = null;
            }

            this.vehicle = var1;
            var1.rider = this;
        }
    }

    public void method_2557(Entity var1) {
        double var3 = this.x;
        double var5 = this.y;
        double var7 = this.z;
        if (var1 != null) {
            var3 = var1.x;
            var5 = var1.boundingBox.minY + var1.height;
            var7 = var1.z;
        }

        for (double var9 = -1.5; var9 < 2.0; var9 += 1.5) {
            for (double var11 = -1.5; var11 < 2.0; var11 += 1.5) {
                if (var9 != 0.0 || var11 != 0.0) {
                    int var13 = (int)(this.x + var9);
                    int var14 = (int)(this.z + var11);
                    Box var2 = this.boundingBox.method_592(var9, 1.0, var11);
                    if (this.world.method_3608(var2).isEmpty()) {
                        if (this.world.isTopSolid(var13, (int)this.y, var14)) {
                            this.refreshPositionAndAngles(this.x + var9, this.y + 1.0, this.z + var11, this.yaw, this.pitch);
                            return;
                        }

                        if (this.world.isTopSolid(var13, (int)this.y - 1, var14) || this.world.getMaterial(var13, (int)this.y - 1, var14) == Material.WATER) {
                            var3 = this.x + var9;
                            var5 = this.y + 1.0;
                            var7 = this.z + var11;
                        }
                    }
                }
            }
        }

        this.refreshPositionAndAngles(var3, var5, var7, this.yaw, this.pitch);
    }

    public float getTargetingMargin() {
        return 0.1F;
    }

    @Environment(EnvType.CLIENT)
    public void method_2488(double var1, double var3, double var5, float var7, float var8, int var9) {
        this.updatePosition(var1, var3, var5);
        this.setRotation(var7, var8);
        List var10 = this.world.doesBoxCollide(this, this.boundingBox.increment(0.03125, 0.0, 0.03125));
        if (!var10.isEmpty()) {
            double var11 = 0.0;

            for (int var13 = 0; var13 < var10.size(); var13++) {
                Box var14 = (Box)var10.get(var13);
                if (var14.maxY > var11) {
                    var11 = var14.maxY;
                }
            }

            var3 += var11 - this.boundingBox.minY;
            this.updatePosition(var1, var3, var5);
        }
    }

    public Vec3d getRotation() {
        return null;
    }

    public void enterNetherPortal() {
        if (this.netherPortalCooldown > 0) {
            this.netherPortalCooldown = this.getDefaultNetherPortalCooldown();
        } else {
            double var1 = this.prevX - this.x;
            double var3 = this.prevZ - this.z;
            if (!this.world.isClient && !this.changingDimension) {
                this.lastNetherPortalAxis = Axis.getPrimaryAxis(var1, var3);
            }

            this.changingDimension = true;
        }
    }

    public int getDefaultNetherPortalCooldown() {
        return 900;
    }

    public ItemStack[] getArmorStacks() {
        return null;
    }

    @Environment(EnvType.CLIENT)
    public void setVelocityClient(double var1, double var3, double var5) {
        this.velocityX = var1;
        this.velocityY = var3;
        this.velocityZ = var5;
    }

    @Environment(EnvType.CLIENT)
    public void handleStatus(byte var1) {
    }

    @Environment(EnvType.CLIENT)
    public void animateDamage() {
    }

    @Environment(EnvType.CLIENT)
    public void method_2510() {
    }

    public void setArmorSlot(int var1, ItemStack var2) {
    }

    public boolean isOnFire() {
        return this.fireTicks > 0 || this.getFlag(0);
    }

    public boolean hasVehicle() {
        return this.vehicle != null || this.getFlag(2);
    }

    public boolean isSneaking() {
        return this.getFlag(1);
    }

    public void setSneaking(boolean var1) {
        this.setFlag(1, var1);
    }

    public boolean isSprinting() {
        return this.getFlag(3);
    }

    public void setSprinting(boolean var1) {
        this.setFlag(3, var1);
    }

    public boolean isInvisible() {
        return this.getFlag(5);
    }

    @Environment(EnvType.CLIENT)
    public boolean isInvisibleTo(PlayerEntity var1) {
        return this.isInvisible();
    }

    public void setInvisible(boolean var1) {
        this.setFlag(5, var1);
    }

    public void setSwimming(boolean var1) {
        this.setFlag(4, var1);
    }

    @Environment(EnvType.CLIENT)
    public boolean isSwimming() {
        return this.getFlag(4);
    }

    protected boolean getFlag(int var1) {
        return (this.dataTracker.getByte(0) & 1 << var1) != 0;
    }

    protected void setFlag(int var1, boolean var2) {
        byte var3 = this.dataTracker.getByte(0);
        if (var2) {
            this.dataTracker.setProperty(0, (byte)(var3 | 1 << var1));
        } else {
            this.dataTracker.setProperty(0, (byte)(var3 & ~(1 << var1)));
        }
    }

    public int getAir() {
        return this.dataTracker.getShort(1);
    }

    public void setAir(int var1) {
        this.dataTracker.setProperty(1, (short)var1);
    }

    public void onLightningStrike(LightningBoltEntity var1) {
        this.burn(5);
        this.fireTicks++;
        if (this.fireTicks == 0) {
            this.setOnFireFor(8);
        }
    }

    public void method_2501(MobEntity var1) {
    }

    protected boolean pushOutOfBlocks(double var1, double var3, double var5) {
        int var7 = MathHelper.floor(var1);
        int var8 = MathHelper.floor(var3);
        int var9 = MathHelper.floor(var5);
        double var10 = var1 - var7;
        double var12 = var3 - var8;
        double var14 = var5 - var9;
        List var16 = this.world.method_3608(this.boundingBox);
        if (var16.isEmpty() && !this.world.isLargerThanFullCube(var7, var8, var9)) {
            return false;
        }

        boolean var17 = !this.world.isLargerThanFullCube(var7 - 1, var8, var9);
        boolean var18 = !this.world.isLargerThanFullCube(var7 + 1, var8, var9);
        boolean var19 = !this.world.isLargerThanFullCube(var7, var8 - 1, var9);
        boolean var20 = !this.world.isLargerThanFullCube(var7, var8 + 1, var9);
        boolean var21 = !this.world.isLargerThanFullCube(var7, var8, var9 - 1);
        boolean var22 = !this.world.isLargerThanFullCube(var7, var8, var9 + 1);
        byte var23 = 3;
        double var24 = 9999.0;
        if (var17 && var10 < var24) {
            var24 = var10;
            var23 = 0;
        }

        if (var18 && 1.0 - var10 < var24) {
            var24 = 1.0 - var10;
            var23 = 1;
        }

        if (var20 && 1.0 - var12 < var24) {
            var24 = 1.0 - var12;
            var23 = 3;
        }

        if (var21 && var14 < var24) {
            var24 = var14;
            var23 = 4;
        }

        if (var22 && 1.0 - var14 < var24) {
            var24 = 1.0 - var14;
            var23 = 5;
        }

        float var26 = this.random.nextFloat() * 0.2F + 0.1F;
        if (var23 == 0) {
            this.velocityX = -var26;
        }

        if (var23 == 1) {
            this.velocityX = var26;
        }

        if (var23 == 2) {
            this.velocityY = -var26;
        }

        if (var23 == 3) {
            this.velocityY = var26;
        }

        if (var23 == 4) {
            this.velocityZ = -var26;
        }

        if (var23 == 5) {
            this.velocityZ = var26;
        }

        return true;
    }

    public void setInWeb() {
        this.inWeb = true;
        this.fallDistance = 0.0F;
    }

    public String getTranslationKey() {
        String var1 = EntityType.getEntityName(this);
        if (var1 == null) {
            var1 = "generic";
        }

        return CommonI18n.translate("entity." + var1 + ".name");
    }

    public Entity[] getParts() {
        return null;
    }

    public boolean isPartOf(Entity var1) {
        return this == var1;
    }

    public float getHeadRotation() {
        return 0.0F;
    }

    @Environment(EnvType.CLIENT)
    public void setHeadYaw(float var1) {
    }

    public boolean isAttackable() {
        return true;
    }

    public boolean handleAttack(Entity var1) {
        return false;
    }

    @Override
    public String toString() {
        return String.format(
            "%s['%s'/%d, l='%s', x=%.2f, y=%.2f, z=%.2f]",
            this.getClass().getSimpleName(),
            this.getTranslationKey(),
            this.id,
            this.world == null ? "~NULL~" : this.world.getLevelProperties().getLevelName(),
            this.x,
            this.y,
            this.z
        );
    }

    public boolean method_4447() {
        return this.invulnerable;
    }

    public void copyPosition(Entity var1) {
        this.refreshPositionAndAngles(var1.x, var1.y, var1.z, var1.yaw, var1.pitch);
    }

    public void copyFrom(Entity var1, boolean var2) {
        NbtCompound var3 = new NbtCompound();
        var1.writePlayerData(var3);
        this.fromNbt(var3);
        this.netherPortalCooldown = var1.netherPortalCooldown;
        this.lastNetherPortalAxis = var1.lastNetherPortalAxis;
    }

    public void teleportToDimension(int var1) {
        if (!this.world.isClient && !this.removed) {
            this.world.profiler.push("changeDimension");
            MinecraftServer var2 = MinecraftServer.getServer();
            int var3 = this.dimension;
            ServerWorld var4 = var2.getWorld(var3);
            ServerWorld var5 = var2.getWorld(var1);
            this.dimension = var1;
            this.world.removeEntity(this);
            this.removed = false;
            this.world.profiler.push("reposition");
            var2.getPlayerManager().method_4399(this, var3, var4, var5);
            this.world.profiler.swap("reloading");
            Entity var6 = EntityType.createInstanceFromName(EntityType.getEntityName(this), var5);
            if (var6 != null) {
                var6.copyFrom(this, true);
                var5.spawnEntity(var6);
            }

            this.removed = true;
            this.world.profiler.pop();
            var4.resetIdleTimeout();
            var5.resetIdleTimeout();
            this.world.profiler.pop();
        }
    }

    public float method_4444(Explosion var1, World var2, int var3, int var4, int var5, Block var6) {
        return var6.getBlastResistance(this);
    }

    public boolean method_5379(Explosion var1, World var2, int var3, int var4, int var5, int var6, float var7) {
        return true;
    }

    public int getSafeFallDistance() {
        return 3;
    }

    public int getLastNetherPortalAxis() {
        return this.lastNetherPortalAxis;
    }

    public boolean canAvoidTraps() {
        return false;
    }

    public void populateCrashReport(CrashReportSection var1) {
        var1.add("Entity Type", new EntityTypeProvider(this));
        var1.add("Entity ID", this.id);
        var1.add("Entity Name", new EntityNameProvider(this));
        var1.add("Entity's Exact location", String.format("%.2f, %.2f, %.2f", this.x, this.y, this.z));
        var1.add(
            "Entity's Block location", CrashReportSection.createPositionStringInt(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z))
        );
        var1.add("Entity's Momentum", String.format("%.2f, %.2f, %.2f", this.velocityX, this.velocityY, this.velocityZ));
    }

    public boolean canFly() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public boolean doesRenderOnFire() {
        return this.isOnFire();
    }

    public String getLocalizationKey() {
        return this.getTranslationKey();
    }
}

