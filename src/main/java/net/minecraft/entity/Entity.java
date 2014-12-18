package net.minecraft.entity;

import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2238;
import net.minecraft.class_2558;
import net.minecraft.class_2559;
import net.minecraft.class_2599;
import net.minecraft.class_4976;
import net.minecraft.class_4977;
import net.minecraft.class_4978;
import net.minecraft.class_4979;
import net.minecraft.block.AbstractFluidBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.command.CommandSource;
import net.minecraft.command.CommandStats;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.ProtectionEnchantment;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.HoverEventAction;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public abstract class Entity implements CommandSource {
    private static final Box HITBOX = new Box(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
    private static int entityCount;
    private int entityId;
    public double renderDistanceMultiplier;
    public boolean inanimate;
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
    private Box boundingBox;
    public boolean onGround;
    public boolean horizontalCollision;
    public boolean verticalCollision;
    public boolean colliding;
    public boolean velocityModified;
    protected boolean inWeb;
    private boolean outsideWorldBorder;
    public boolean removed;
    public float width;
    public float height;
    public float prevHorizontalSpeed;
    public float horizontalSpeed;
    public float distanceTraveled;
    public float fallDistance;
    private int field_3233;
    public double prevTickX;
    public double prevTickY;
    public double prevTickZ;
    public float stepHeight;
    public boolean noClip;
    public float pushSpeedReduction;
    protected Random random;
    public int ticksAlive;
    public int fireResistance;
    private int fireTicks;
    protected boolean touchingWater;
    public int timeUntilRegen;
    protected boolean firstUpdate;
    protected boolean isFireImmune;
    protected DataTracker dataTracker;
    private double vehiclePitch;
    private double vehicleYaw;
    public boolean updateNeeded;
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
    protected BlockPos lastPortalBlockPos;
    protected Vec3d lastPortalVec3d;
    protected Direction teleportDirection;
    private boolean invulnerable;
    protected UUID playerUuid;
    private final CommandStats commandStats;

    public int getEntityId() {
        return this.entityId;
    }

    public void setEntityId(int var1) {
        this.entityId = var1;
    }

    public void kill() {
        this.remove();
    }

    public Entity(World var1) {
        this.entityId = entityCount++;
        this.renderDistanceMultiplier = 1.0;
        this.boundingBox = HITBOX;
        this.width = 0.6F;
        this.height = 1.8F;
        this.field_3233 = 1;
        this.random = new Random();
        this.fireResistance = 1;
        this.firstUpdate = true;
        this.playerUuid = MathHelper.randomUuid(this.random);
        this.commandStats = new CommandStats();
        this.world = var1;
        this.updatePosition(0.0, 0.0, 0.0);
        if (var1 != null) {
            this.dimension = var1.dimension.getType();
        }

        this.dataTracker = new DataTracker(this);
        this.dataTracker.track(0, (byte)0);
        this.dataTracker.track(1, (short)300);
        this.dataTracker.track(3, (byte)0);
        this.dataTracker.track(2, "");
        this.dataTracker.track(4, (byte)0);
        this.initDataTracker();
    }

    protected abstract void initDataTracker();

    public DataTracker getDataTracker() {
        return this.dataTracker;
    }

    @Override
    public boolean equals(Object var1) {
        return var1 instanceof Entity ? ((Entity)var1).entityId == this.entityId : false;
    }

    @Override
    public int hashCode() {
        return this.entityId;
    }

    @Environment(EnvType.CLIENT)
    protected void afterSpawn() {
        if (this.world != null) {
            while (this.y > 0.0 && this.y < 256.0) {
                this.updatePosition(this.x, this.y, this.z);
                if (this.world.doesBoxCollide(this, this.getBoundingBox()).isEmpty()) {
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
            float var3 = this.width;
            this.width = var1;
            this.height = var2;
            this.setBoundingBox(
                new Box(
                    this.getBoundingBox().minX,
                    this.getBoundingBox().minY,
                    this.getBoundingBox().minZ,
                    this.getBoundingBox().minX + this.width,
                    this.getBoundingBox().minY + this.height,
                    this.getBoundingBox().minZ + this.width
                )
            );
            if (this.width > var3 && !this.firstUpdate && !this.world.isClient) {
                this.move(var3 - this.width, 0.0, var3 - this.width);
            }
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
        this.setBoundingBox(new Box(var1 - var7, var3, var5 - var7, var1 + var7, var3 + var8, var5 + var7));
    }

    @Environment(EnvType.CLIENT)
    public void increaseTransforms(float var1, float var2) {
        float var3 = this.pitch;
        float var4 = this.yaw;
        this.yaw = (float)(this.yaw + var1 * 0.15);
        this.pitch = (float)(this.pitch - var2 * 0.15);
        this.pitch = MathHelper.clamp(this.pitch, -90.0F, 90.0F);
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
                        if (this.world.dimension.getType() == -1) {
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

        this.attemptSprintingParticles();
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
                    this.damage(DamageSource.ON_FIRE, 1.0F);
                }

                this.fireTicks--;
            }
        }

        if (this.isTouchingLava()) {
            this.setOnFireFromLava();
            this.fallDistance *= 0.5F;
        }

        if (this.y < -64.0) {
            this.destroy();
        }

        if (!this.world.isClient) {
            this.setFlag(0, this.fireTicks > 0);
        }

        this.firstUpdate = false;
        this.world.profiler.pop();
    }

    public int getMaxNetherPortalTime() {
        return 0;
    }

    protected void setOnFireFromLava() {
        if (!this.isFireImmune) {
            this.damage(DamageSource.LAVA, 4.0F);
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
        Box var7 = this.getBoundingBox().offset(var1, var3, var5);
        return this.doesNotCollide(var7);
    }

    private boolean doesNotCollide(Box var1) {
        return this.world.doesBoxCollide(this, var1).isEmpty() && !this.world.containsFluid(var1);
    }

    public void move(double var1, double var3, double var5) {
        if (this.noClip) {
            this.setBoundingBox(this.getBoundingBox().offset(var1, var3, var5));
            this.updateSubmergedInWaterState();
        } else {
            this.world.profiler.push("move");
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
            boolean var19 = this.onGround && this.isSneaking() && this instanceof PlayerEntity;
            if (var19) {
                double var20 = 0.05;

                while (var1 != 0.0 && this.world.doesBoxCollide(this, this.getBoundingBox().offset(var1, -1.0, 0.0)).isEmpty()) {
                    if (var1 < var20 && var1 >= -var20) {
                        var1 = 0.0;
                    } else if (var1 > 0.0) {
                        var1 -= var20;
                    } else {
                        var1 += var20;
                    }

                    var13 = var1;
                }

                for (; var5 != 0.0 && this.world.doesBoxCollide(this, this.getBoundingBox().offset(0.0, -1.0, var5)).isEmpty(); var17 = var5) {
                    if (var5 < var20 && var5 >= -var20) {
                        var5 = 0.0;
                    } else if (var5 > 0.0) {
                        var5 -= var20;
                    } else {
                        var5 += var20;
                    }
                }

                for (; var1 != 0.0 && var5 != 0.0 && this.world.doesBoxCollide(this, this.getBoundingBox().offset(var1, -1.0, var5)).isEmpty(); var17 = var5) {
                    if (var1 < var20 && var1 >= -var20) {
                        var1 = 0.0;
                    } else if (var1 > 0.0) {
                        var1 -= var20;
                    } else {
                        var1 += var20;
                    }

                    var13 = var1;
                    if (var5 < var20 && var5 >= -var20) {
                        var5 = 0.0;
                    } else if (var5 > 0.0) {
                        var5 -= var20;
                    } else {
                        var5 += var20;
                    }
                }
            }

            List var56 = this.world.doesBoxCollide(this, this.getBoundingBox().stretch(var1, var3, var5));
            Box var21 = this.getBoundingBox();

            for (Box var23 : var56) {
                var3 = var23.method_589(this.getBoundingBox(), var3);
            }

            this.setBoundingBox(this.getBoundingBox().offset(0.0, var3, 0.0));
            boolean var57 = this.onGround || var15 != var3 && var15 < 0.0;

            for (Box var24 : var56) {
                var1 = var24.method_583(this.getBoundingBox(), var1);
            }

            this.setBoundingBox(this.getBoundingBox().offset(var1, 0.0, 0.0));

            for (Box var62 : var56) {
                var5 = var62.method_594(this.getBoundingBox(), var5);
            }

            this.setBoundingBox(this.getBoundingBox().offset(0.0, 0.0, var5));
            if (this.stepHeight > 0.0F && var57 && (var13 != var1 || var17 != var5)) {
                double var60 = var1;
                double var25 = var3;
                double var27 = var5;
                Box var29 = this.getBoundingBox();
                this.setBoundingBox(var21);
                var1 = var13;
                var3 = this.stepHeight;
                var5 = var17;
                List var30 = this.world.doesBoxCollide(this, this.getBoundingBox().stretch(var1, var3, var5));
                Box var31 = this.getBoundingBox();
                Box var32 = var31.stretch(var1, 0.0, var5);
                double var33 = var3;

                for (Box var36 : var30) {
                    var33 = var36.method_589(var32, var33);
                }

                var31 = var31.offset(0.0, var33, 0.0);
                double var75 = var1;

                for (Box var38 : var30) {
                    var75 = var38.method_583(var31, var75);
                }

                var31 = var31.offset(var75, 0.0, 0.0);
                double var76 = var5;

                for (Box var40 : var30) {
                    var76 = var40.method_594(var31, var76);
                }

                var31 = var31.offset(0.0, 0.0, var76);
                Box var77 = this.getBoundingBox();
                double var81 = var3;

                for (Box var43 : var30) {
                    var81 = var43.method_589(var77, var81);
                }

                var77 = var77.offset(0.0, var81, 0.0);
                double var82 = var1;

                for (Box var45 : var30) {
                    var82 = var45.method_583(var77, var82);
                }

                var77 = var77.offset(var82, 0.0, 0.0);
                double var83 = var5;

                for (Box var47 : var30) {
                    var83 = var47.method_594(var77, var83);
                }

                var77 = var77.offset(0.0, 0.0, var83);
                double var84 = var75 * var75 + var76 * var76;
                double var48 = var82 * var82 + var83 * var83;
                if (var84 > var48) {
                    var1 = var75;
                    var5 = var76;
                    var3 = -var33;
                    this.setBoundingBox(var31);
                } else {
                    var1 = var82;
                    var5 = var83;
                    var3 = -var81;
                    this.setBoundingBox(var77);
                }

                for (Box var51 : var30) {
                    var3 = var51.method_589(this.getBoundingBox(), var3);
                }

                this.setBoundingBox(this.getBoundingBox().offset(0.0, var3, 0.0));
                if (var60 * var60 + var27 * var27 >= var1 * var1 + var5 * var5) {
                    var1 = var60;
                    var3 = var25;
                    var5 = var27;
                    this.setBoundingBox(var29);
                }
            }

            this.world.profiler.pop();
            this.world.profiler.push("rest");
            this.updateSubmergedInWaterState();
            this.horizontalCollision = var13 != var1 || var17 != var5;
            this.verticalCollision = var15 != var3;
            this.onGround = this.verticalCollision && var15 < 0.0;
            this.colliding = this.horizontalCollision || this.verticalCollision;
            int var61 = MathHelper.floor(this.x);
            int var63 = MathHelper.floor(this.y - 0.2F);
            int var64 = MathHelper.floor(this.z);
            BlockPos var26 = new BlockPos(var61, var63, var64);
            Block var65 = this.world.getBlockState(var26).getBlock();
            if (var65.getMaterial() == Material.AIR) {
                Block var28 = this.world.getBlockState(var26.down()).getBlock();
                if (var28 instanceof FenceBlock || var28 instanceof WallBlock || var28 instanceof FenceGateBlock) {
                    var65 = var28;
                    var26 = var26.down();
                }
            }

            this.fall(var3, this.onGround, var65, var26);
            if (var13 != var1) {
                this.velocityX = 0.0;
            }

            if (var17 != var5) {
                this.velocityZ = 0.0;
            }

            if (var15 != var3) {
                var65.setEntityVelocity(this.world, this);
            }

            if (this.canClimb() && !var19 && this.vehicle == null) {
                double var66 = this.x - var7;
                double var69 = this.y - var9;
                double var74 = this.z - var11;
                if (var65 != Blocks.LADDER) {
                    var69 = 0.0;
                }

                if (var65 != null && this.onGround) {
                    var65.onSteppedOn(this.world, var26, this);
                }

                this.horizontalSpeed = (float)(this.horizontalSpeed + MathHelper.sqrt(var66 * var66 + var74 * var74) * 0.6);
                this.distanceTraveled = (float)(this.distanceTraveled + MathHelper.sqrt(var66 * var66 + var69 * var69 + var74 * var74) * 0.6);
                if (this.distanceTraveled > this.field_3233 && var65.getMaterial() != Material.AIR) {
                    this.field_3233 = (int)this.distanceTraveled + 1;
                    if (this.isTouchingWater()) {
                        float var34 = MathHelper.sqrt(
                                this.velocityX * this.velocityX * 0.2F + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ * 0.2F
                            )
                            * 0.35F;
                        if (var34 > 1.0F) {
                            var34 = 1.0F;
                        }

                        this.playSound(this.getSwimSound(), var34, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                    }

                    this.playStepSound(var26, var65);
                }
            }

            try {
                this.checkBlockCollision();
            } catch (Throwable var52) {
                CrashReport var68 = CrashReport.create(var52, "Checking entity block collision");
                CrashReportSection var70 = var68.addElement("Entity being checked for collision");
                this.populateCrashReport(var70);
                throw new CrashException(var68);
            }

            boolean var67 = this.tickFire();
            if (this.world.containsFireSource(this.getBoundingBox().increment(0.001, 0.001, 0.001))) {
                this.burn(1);
                if (!var67) {
                    this.fireTicks++;
                    if (this.fireTicks == 0) {
                        this.setOnFireFor(8);
                    }
                }
            } else if (this.fireTicks <= 0) {
                this.fireTicks = -this.fireResistance;
            }

            if (var67 && this.fireTicks > 0) {
                this.playSound("random.fizz", 0.7F, 1.6F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                this.fireTicks = -this.fireResistance;
            }

            this.world.profiler.pop();
        }
    }

    private void updateSubmergedInWaterState() {
        this.x = (this.getBoundingBox().minX + this.getBoundingBox().maxX) / 2.0;
        this.y = this.getBoundingBox().minY;
        this.z = (this.getBoundingBox().minZ + this.getBoundingBox().maxZ) / 2.0;
    }

    protected String getSwimSound() {
        return "game.neutral.swim";
    }

    protected void checkBlockCollision() {
        BlockPos var1 = new BlockPos(this.getBoundingBox().minX + 0.001, this.getBoundingBox().minY + 0.001, this.getBoundingBox().minZ + 0.001);
        BlockPos var2 = new BlockPos(this.getBoundingBox().maxX - 0.001, this.getBoundingBox().maxY - 0.001, this.getBoundingBox().maxZ - 0.001);
        if (this.world.isRegionLoaded(var1, var2)) {
            for (int var3 = var1.getX(); var3 <= var2.getX(); var3++) {
                for (int var4 = var1.getY(); var4 <= var2.getY(); var4++) {
                    for (int var5 = var1.getZ(); var5 <= var2.getZ(); var5++) {
                        BlockPos var6 = new BlockPos(var3, var4, var5);
                        BlockState var7 = this.world.getBlockState(var6);

                        try {
                            var7.getBlock().onEntityCollision(this.world, var6, var7, this);
                        } catch (Throwable var11) {
                            CrashReport var9 = CrashReport.create(var11, "Colliding entity with block");
                            CrashReportSection var10 = var9.addElement("Block being collided with");
                            CrashReportSection.addBlockInfo(var10, var6, var7);
                            throw new CrashException(var9);
                        }
                    }
                }
            }
        }
    }

    protected void playStepSound(BlockPos var1, Block var2) {
        BlockSoundGroup var3 = var2.soundGroup;
        if (this.world.getBlockState(var1.up()).getBlock() == Blocks.SNOW_LAYER) {
            var3 = Blocks.SNOW_LAYER.soundGroup;
            this.playSound(var3.getStepId(), var3.getVolume() * 0.15F, var3.getPitch());
        } else if (!var2.getMaterial().isFluid()) {
            this.playSound(var3.getStepId(), var3.getVolume() * 0.15F, var3.getPitch());
        }
    }

    public void playSound(String var1, float var2, float var3) {
        if (!this.isSilent()) {
            this.world.playSound(this, var1, var2, var3);
        }
    }

    public boolean isSilent() {
        return this.dataTracker.getByte(4) == 1;
    }

    public void setSilent(boolean var1) {
        this.dataTracker.setProperty(4, Byte.valueOf((byte)(var1 ? 1 : 0)));
    }

    protected boolean canClimb() {
        return true;
    }

    protected void fall(double var1, boolean var3, Block var4, BlockPos var5) {
        if (var3) {
            if (this.fallDistance > 0.0F) {
                if (var4 != null) {
                    var4.onLandedUpon(this.world, var5, this, this.fallDistance);
                } else {
                    this.handleFallDamage(this.fallDistance, 1.0F);
                }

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

    public void handleFallDamage(float var1, float var2) {
        if (this.rider != null) {
            this.rider.handleFallDamage(var1, var2);
        }
    }

    public boolean tickFire() {
        return this.touchingWater
            || this.world.hasRain(new BlockPos(this.x, this.y, this.z))
            || this.world.hasRain(new BlockPos(this.x, this.y + this.height, this.z));
    }

    /**
     * Returns whether this entity's hitbox is touching water fluid.
     */
    public boolean isTouchingWater() {
        return this.touchingWater;
    }

    public boolean updateWaterState() {
        if (this.world.method_3610(this.getBoundingBox().expand(0.0, -0.4F, 0.0).increment(0.001, 0.001, 0.001), Material.WATER, this)) {
            if (!this.touchingWater && !this.firstUpdate) {
                this.onSwimmingStart();
            }

            this.fallDistance = 0.0F;
            this.touchingWater = true;
            this.fireTicks = 0;
        } else {
            this.touchingWater = false;
        }

        return this.touchingWater;
    }

    protected void onSwimmingStart() {
        float var1 = MathHelper.sqrt(this.velocityX * this.velocityX * 0.2F + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ * 0.2F) * 0.2F;
        if (var1 > 1.0F) {
            var1 = 1.0F;
        }

        this.playSound(this.getSplashSound(), var1, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
        float var2 = MathHelper.floor(this.getBoundingBox().minY);

        for (int var3 = 0; var3 < 1.0F + this.width * 20.0F; var3++) {
            float var4 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width;
            float var5 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width;
            this.world
                .addParticle(
                    ParticleType.BUBBLE,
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
            this.world.addParticle(ParticleType.WATER, this.x + var7, var2 + 1.0F, this.z + var8, this.velocityX, this.velocityY, this.velocityZ);
        }
    }

    public void attemptSprintingParticles() {
        if (this.isSprinting() && !this.isTouchingWater()) {
            this.spawnSprintingParticles();
        }
    }

    protected void spawnSprintingParticles() {
        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.y - 0.2F);
        int var3 = MathHelper.floor(this.z);
        BlockPos var4 = new BlockPos(var1, var2, var3);
        BlockState var5 = this.world.getBlockState(var4);
        Block var6 = var5.getBlock();
        if (var6.getBlockType() != -1) {
            this.world
                .addParticle(
                    ParticleType.BLOCK_CRACK,
                    this.x + (this.random.nextFloat() - 0.5) * this.width,
                    this.getBoundingBox().minY + 0.1,
                    this.z + (this.random.nextFloat() - 0.5) * this.width,
                    -this.velocityX * 4.0,
                    1.5,
                    -this.velocityZ * 4.0,
                    Block.getByBlockState(var5)
                );
        }
    }

    protected String getSplashSound() {
        return "game.neutral.swim.splash";
    }

    public boolean isSubmergedIn(Material var1) {
        double var2 = this.y + this.getEyeHeight();
        BlockPos var4 = new BlockPos(this.x, var2, this.z);
        BlockState var5 = this.world.getBlockState(var4);
        Block var6 = var5.getBlock();
        if (var6.getMaterial() == var1) {
            float var7 = AbstractFluidBlock.getHeightPercent(var5.getBlock().getData(var5)) - 0.11111111F;
            float var8 = var4.getY() + 1 - var7;
            boolean var9 = var2 < var8;
            return !var9 && this instanceof PlayerEntity ? false : var9;
        } else {
            return false;
        }
    }

    public boolean isTouchingLava() {
        return this.world.containsMaterial(this.getBoundingBox().expand(-0.1F, -0.4F, -0.1F), Material.LAVA);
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
        BlockPos var2 = new BlockPos(this.x, 0.0, this.z);
        if (this.world.blockExists(var2)) {
            double var3 = (this.getBoundingBox().maxY - this.getBoundingBox().minY) * 0.66;
            int var5 = MathHelper.floor(this.y + var3);
            return this.world.getBrightness(var2.up(var5));
        } else {
            return 0.0F;
        }
    }

    @Environment(EnvType.CLIENT)
    public int getLightmapCoordinates(float var1) {
        BlockPos var2 = new BlockPos(this.x, 0.0, this.z);
        if (this.world.blockExists(var2)) {
            double var3 = (this.getBoundingBox().maxY - this.getBoundingBox().minY) * 0.66;
            int var5 = MathHelper.floor(this.y + var3);
            return this.world.getLight(var2.up(var5), 0);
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

    public void refreshPositionAndAngles(BlockPos var1, float var2, float var3) {
        this.refreshPositionAndAngles(var1.getX() + 0.5, var1.getY(), var1.getZ() + 0.5, var2, var3);
    }

    public void refreshPositionAndAngles(double var1, double var3, double var5, float var7, float var8) {
        this.prevTickX = this.prevX = this.x = var1;
        this.prevTickY = this.prevY = this.y = var3;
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

    public double squaredDistanceTo(BlockPos var1) {
        return var1.squaredDistanceTo(this.x, this.y, this.z);
    }

    public double squaredDistanceToCenter(BlockPos var1) {
        return var1.squaredDistanceToCenter(this.x, this.y, this.z);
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
            if (!var1.noClip && !this.noClip) {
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
                    if (this.rider == null) {
                        this.addVelocity(-var2, 0.0, -var4);
                    }

                    if (var1.rider == null) {
                        var1.addVelocity(var2, 0.0, var4);
                    }
                }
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

    public boolean damage(DamageSource var1, float var2) {
        if (this.isInvulnerableTo(var1)) {
            return false;
        }

        this.scheduleVelocityUpdate();
        return false;
    }

    public Vec3d getRotationVector(float var1) {
        if (var1 == 1.0F) {
            return this.getRotationVector(this.pitch, this.yaw);
        }

        float var2 = this.prevPitch + (this.pitch - this.prevPitch) * var1;
        float var3 = this.prevYaw + (this.yaw - this.prevYaw) * var1;
        return this.getRotationVector(var2, var3);
    }

    protected final Vec3d getRotationVector(float var1, float var2) {
        float var3 = MathHelper.cos(-var2 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var4 = MathHelper.sin(-var2 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var5 = -MathHelper.cos(-var1 * (float) (Math.PI / 180.0));
        float var6 = MathHelper.sin(-var1 * (float) (Math.PI / 180.0));
        return new Vec3d(var4 * var5, var6, var3 * var5);
    }

    public boolean collides() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public Vec3d getCameraPosVec(float var1) {
        if (var1 == 1.0F) {
            return new Vec3d(this.x, this.y + this.getEyeHeight(), this.z);
        }

        double var2 = this.prevX + (this.x - this.prevX) * var1;
        double var4 = this.prevY + (this.y - this.prevY) * var1 + this.getEyeHeight();
        double var6 = this.prevZ + (this.z - this.prevZ) * var1;
        return new Vec3d(var2, var4, var6);
    }

    @Environment(EnvType.CLIENT)
    public BlockHitResult rayTrace(double var1, float var3) {
        Vec3d var4 = this.getCameraPosVec(var3);
        Vec3d var5 = this.getRotationVector(var3);
        Vec3d var6 = var4.add(var5.x * var1, var5.y * var1, var5.z * var1);
        return this.world.rayTrace(var4, var6, false, false, true);
    }

    public boolean isPushable() {
        return false;
    }

    public void updateKilledAdvancementCriterion(Entity var1, int var2) {
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldRender(double var1, double var3, double var5) {
        double var7 = this.x - var1;
        double var9 = this.y - var3;
        double var11 = this.z - var5;
        double var13 = var7 * var7 + var9 * var9 + var11 * var11;
        return this.shouldRender(var13);
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldRender(double var1) {
        double var3 = this.getBoundingBox().getAverage();
        if (Double.isNaN(var3)) {
            var3 = 1.0;
        }

        var3 *= 64.0 * this.renderDistanceMultiplier;
        return var1 < var3 * var3;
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
            var1.put("Pos", this.toListNbt(this.x, this.y, this.z));
            var1.put("Motion", this.toListNbt(this.velocityX, this.velocityY, this.velocityZ));
            var1.put("Rotation", this.toListNbt(this.yaw, this.pitch));
            var1.putFloat("FallDistance", this.fallDistance);
            var1.putShort("Fire", (short)this.fireTicks);
            var1.putShort("Air", (short)this.getAir());
            var1.putBoolean("OnGround", this.onGround);
            var1.putInt("Dimension", this.dimension);
            var1.putBoolean("Invulnerable", this.invulnerable);
            var1.putInt("PortalCooldown", this.netherPortalCooldown);
            var1.putLong("UUIDMost", this.getUuid().getMostSignificantBits());
            var1.putLong("UUIDLeast", this.getUuid().getLeastSignificantBits());
            if (this.getCustomName() != null && this.getCustomName().length() > 0) {
                var1.putString("CustomName", this.getCustomName());
                var1.putBoolean("CustomNameVisible", this.isCustomNameVisible());
            }

            this.commandStats.toNbt(var1);
            if (this.isSilent()) {
                var1.putBoolean("Silent", this.isSilent());
            }

            this.writeCustomDataToNbt(var1);
            if (this.vehicle != null) {
                NbtCompound var2 = new NbtCompound();
                if (this.vehicle.saveSelfToNbt(var2)) {
                    var1.put("Riding", var2);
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
            NbtList var2 = var1.getList("Pos", 6);
            NbtList var6 = var1.getList("Motion", 6);
            NbtList var7 = var1.getList("Rotation", 5);
            this.velocityX = var6.getDouble(0);
            this.velocityY = var6.getDouble(1);
            this.velocityZ = var6.getDouble(2);
            if (Math.abs(this.velocityX) > 10.0) {
                this.velocityX = 0.0;
            }

            if (Math.abs(this.velocityY) > 10.0) {
                this.velocityY = 0.0;
            }

            if (Math.abs(this.velocityZ) > 10.0) {
                this.velocityZ = 0.0;
            }

            this.prevX = this.prevTickX = this.x = var2.getDouble(0);
            this.prevY = this.prevTickY = this.y = var2.getDouble(1);
            this.prevZ = this.prevTickZ = this.z = var2.getDouble(2);
            this.prevYaw = this.yaw = var7.getFloat(0);
            this.prevPitch = this.pitch = var7.getFloat(1);
            this.setHeadYaw(this.yaw);
            this.setYaw(this.yaw);
            this.fallDistance = var1.getFloat("FallDistance");
            this.fireTicks = var1.getShort("Fire");
            this.setAir(var1.getShort("Air"));
            this.onGround = var1.getBoolean("OnGround");
            this.dimension = var1.getInt("Dimension");
            this.invulnerable = var1.getBoolean("Invulnerable");
            this.netherPortalCooldown = var1.getInt("PortalCooldown");
            if (var1.contains("UUIDMost", 4) && var1.contains("UUIDLeast", 4)) {
                this.playerUuid = new UUID(var1.getLong("UUIDMost"), var1.getLong("UUIDLeast"));
            } else if (var1.contains("UUID", 8)) {
                this.playerUuid = UUID.fromString(var1.getString("UUID"));
            }

            this.updatePosition(this.x, this.y, this.z);
            this.setRotation(this.yaw, this.pitch);
            if (var1.contains("CustomName", 8) && var1.getString("CustomName").length() > 0) {
                this.setCustomName(var1.getString("CustomName"));
            }

            this.setCustomNameVisible(var1.getBoolean("CustomNameVisible"));
            this.commandStats.fromNbt(var1);
            this.setSilent(var1.getBoolean("Silent"));
            this.readCustomDataFromNbt(var1);
            if (this.shouldSetPositionOnLoad()) {
                this.updatePosition(this.x, this.y, this.z);
            }
        } catch (Throwable var5) {
            CrashReport var3 = CrashReport.create(var5, "Loading entity NBT");
            CrashReportSection var4 = var3.addElement("Entity being loaded");
            this.populateCrashReport(var4);
            throw new CrashException(var3);
        }
    }

    protected boolean shouldSetPositionOnLoad() {
        return true;
    }

    protected final String getSavedEntityId() {
        return EntityType.getEntityName(this);
    }

    protected abstract void readCustomDataFromNbt(NbtCompound nbt);

    protected abstract void writeCustomDataToNbt(NbtCompound nbt);

    public void method_6097() {
    }

    protected NbtList toListNbt(double... var1) {
        NbtList var2 = new NbtList();

        for (double var6 : var1) {
            var2.add(new NbtDouble(var6));
        }

        return var2;
    }

    protected NbtList toListNbt(float... var1) {
        NbtList var2 = new NbtList();

        for (float var6 : var1) {
            var2.add(new NbtFloat(var6));
        }

        return var2;
    }

    public ItemEntity dropItem(Item var1, int var2) {
        return this.dropItem(var1, var2, 0.0F);
    }

    public ItemEntity dropItem(Item var1, int var2, float var3) {
        return this.dropItem(new ItemStack(var1, var2, 0), var3);
    }

    public ItemEntity dropItem(ItemStack var1, float var2) {
        if (var1.count != 0 && var1.getItem() != null) {
            ItemEntity var3 = new ItemEntity(this.world, this.x, this.y + var2, this.z, var1);
            var3.setToDefaultPickupDelay();
            this.world.spawnEntity(var3);
            return var3;
        } else {
            return null;
        }
    }

    public boolean isAlive() {
        return !this.removed;
    }

    public boolean isInsideWall() {
        if (this.noClip) {
            return false;
        }

        for (int var1 = 0; var1 < 8; var1++) {
            double var2 = this.x + ((var1 >> 0) % 2 - 0.5F) * this.width * 0.8F;
            double var4 = this.y + ((var1 >> 1) % 2 - 0.5F) * 0.1F;
            double var6 = this.z + ((var1 >> 2) % 2 - 0.5F) * this.width * 0.8F;
            if (this.world.getBlockState(new BlockPos(var2, var4 + this.getEyeHeight(), var6)).getBlock().isLeafBlock()) {
                return true;
            }
        }

        return false;
    }

    public boolean openInventory(PlayerEntity var1) {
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
            }
        }
    }

    public void updatePassengerPosition() {
        if (this.rider != null) {
            this.rider.updatePosition(this.x, this.y + this.getMountedHeightOffset() + this.rider.getHeightOffset(), this.z);
        }
    }

    public double getHeightOffset() {
        return 0.0;
    }

    public double getMountedHeightOffset() {
        return this.height * 0.75;
    }

    public void startRiding(Entity var1) {
        this.vehiclePitch = 0.0;
        this.vehicleYaw = 0.0;
        if (var1 == null) {
            if (this.vehicle != null) {
                this.refreshPositionAndAngles(this.vehicle.x, this.vehicle.getBoundingBox().minY + this.vehicle.height, this.vehicle.z, this.yaw, this.pitch);
                this.vehicle.rider = null;
            }

            this.vehicle = null;
        } else {
            if (this.vehicle != null) {
                this.vehicle.rider = null;
            }

            if (var1 != null) {
                for (Entity var2 = var1.vehicle; var2 != null; var2 = var2.vehicle) {
                    if (var2 == this) {
                        return;
                    }
                }
            }

            this.vehicle = var1;
            var1.rider = this;
        }
    }

    public float getTargetingMargin() {
        return 0.1F;
    }

    @Environment(EnvType.CLIENT)
    public void updateTrackedPositionAndAngles(double var1, double var3, double var5, float var7, float var8, int var9, boolean var10) {
        this.updatePosition(var1, var3, var5);
        this.setRotation(var7, var8);
        List var11 = this.world.doesBoxCollide(this, this.getBoundingBox().increment(0.03125, 0.0, 0.03125));
        if (!var11.isEmpty()) {
            double var12 = 0.0;

            for (Box var15 : var11) {
                if (var15.maxY > var12) {
                    var12 = var15.maxY;
                }
            }

            var3 += var12 - this.getBoundingBox().minY;
            this.updatePosition(var1, var3, var5);
        }
    }

    public Vec3d getRotation() {
        return null;
    }

    public void setInNetherPortal(BlockPos var1) {
        if (this.netherPortalCooldown > 0) {
            this.netherPortalCooldown = this.getDefaultNetherPortalCooldown();
        } else {
            if (!this.world.isClient && !var1.equals(this.lastPortalBlockPos)) {
                this.lastPortalBlockPos = var1;
                class_2238 var2 = Blocks.NETHER_PORTAL.method_8848(this.world, var1);
                double var3 = var2.method_9052().method_10538() == class_2558.X ? var2.method_9050().getZ() : var2.method_9050().getX();
                double var5 = var2.method_9052().method_10538() == class_2558.X ? this.z : this.x;
                var5 = Math.abs(
                    MathHelper.minusDiv(
                        var5 - (var2.method_9052().rotateYClockwise().method_10533() == class_2559.NEGATIVE ? 1 : 0), var3, var3 - var2.method_9054()
                    )
                );
                double var7 = MathHelper.minusDiv(this.y - 1.0, var2.method_9050().getY(), var2.method_9050().getY() - var2.method_9055());
                this.lastPortalVec3d = new Vec3d(var5, var7, 0.0);
                this.teleportDirection = var2.method_9052();
            }

            this.changingDimension = true;
        }
    }

    public int getDefaultNetherPortalCooldown() {
        return 300;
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

    public void setArmorSlot(int var1, ItemStack var2) {
    }

    public boolean isOnFire() {
        boolean var1 = this.world != null && this.world.isClient;
        return !this.isFireImmune && (this.fireTicks > 0 || var1 && this.getFlag(0));
    }

    public boolean hasVehicle() {
        return this.vehicle != null;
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
        return var1.isSpectator() ? false : this.isInvisible();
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
        this.damage(DamageSource.LIGHTNING_BOLT, 5.0F);
        this.fireTicks++;
        if (this.fireTicks == 0) {
            this.setOnFireFor(8);
        }
    }

    public void onKilledOther(LivingEntity var1) {
    }

    protected boolean pushOutOfBlocks(double var1, double var3, double var5) {
        BlockPos var7 = new BlockPos(var1, var3, var5);
        double var8 = var1 - var7.getX();
        double var10 = var3 - var7.getY();
        double var12 = var5 - var7.getZ();
        List var14 = this.world.method_3608(this.getBoundingBox());
        if (var14.isEmpty() && !this.world.method_8565(var7)) {
            return false;
        }

        byte var15 = 3;
        double var16 = 9999.0;
        if (!this.world.method_8565(var7.west()) && var8 < var16) {
            var16 = var8;
            var15 = 0;
        }

        if (!this.world.method_8565(var7.east()) && 1.0 - var8 < var16) {
            var16 = 1.0 - var8;
            var15 = 1;
        }

        if (!this.world.method_8565(var7.up()) && 1.0 - var10 < var16) {
            var16 = 1.0 - var10;
            var15 = 3;
        }

        if (!this.world.method_8565(var7.north()) && var12 < var16) {
            var16 = var12;
            var15 = 4;
        }

        if (!this.world.method_8565(var7.south()) && 1.0 - var12 < var16) {
            var16 = 1.0 - var12;
            var15 = 5;
        }

        float var18 = this.random.nextFloat() * 0.2F + 0.1F;
        if (var15 == 0) {
            this.velocityX = -var18;
        }

        if (var15 == 1) {
            this.velocityX = var18;
        }

        if (var15 == 3) {
            this.velocityY = var18;
        }

        if (var15 == 4) {
            this.velocityZ = -var18;
        }

        if (var15 == 5) {
            this.velocityZ = var18;
        }

        return true;
    }

    public void setInWeb() {
        this.inWeb = true;
        this.fallDistance = 0.0F;
    }

    @Override
    public String getTranslationKey() {
        if (this.hasCustomName()) {
            return this.getCustomName();
        }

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

    public void setHeadYaw(float var1) {
    }

    public void setYaw(float var1) {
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
            this.entityId,
            this.world == null ? "~NULL~" : this.world.getLevelProperties().getLevelName(),
            this.x,
            this.y,
            this.z
        );
    }

    public boolean isInvulnerableTo(DamageSource var1) {
        return this.invulnerable && var1 != DamageSource.OUT_OF_WORLD && !var1.isSourceCreativePlayer();
    }

    public void copyPosition(Entity var1) {
        this.refreshPositionAndAngles(var1.x, var1.y, var1.z, var1.yaw, var1.pitch);
    }

    public void copyPortalInfo(Entity var1) {
        NbtCompound var2 = new NbtCompound();
        var1.writePlayerData(var2);
        this.fromNbt(var2);
        this.netherPortalCooldown = var1.netherPortalCooldown;
        this.lastPortalBlockPos = var1.lastPortalBlockPos;
        this.lastPortalVec3d = var1.lastPortalVec3d;
        this.teleportDirection = var1.teleportDirection;
    }

    public void teleportToDimension(int var1) {
        if (!this.world.isClient && !this.removed) {
            this.world.profiler.push("changeDimension");
            MinecraftServer var2 = MinecraftServer.getServer();
            int var3 = this.dimension;
            ServerWorld var4 = var2.getWorld(var3);
            ServerWorld var5 = var2.getWorld(var1);
            this.dimension = var1;
            if (var3 == 1 && var1 == 1) {
                var5 = var2.getWorld(0);
                this.dimension = 0;
            }

            this.world.removeEntity(this);
            this.removed = false;
            this.world.profiler.push("reposition");
            var2.getPlayerManager().method_4399(this, var3, var4, var5);
            this.world.profiler.swap("reloading");
            Entity var6 = EntityType.createInstanceFromName(EntityType.getEntityName(this), var5);
            if (var6 != null) {
                var6.copyPortalInfo(this);
                if (var3 == 1 && var1 == 1) {
                    BlockPos var7 = this.world.getTopPosition(var5.getSpawnPos());
                    var6.refreshPositionAndAngles(var7, var6.yaw, var6.pitch);
                }

                var5.spawnEntity(var6);
            }

            this.removed = true;
            this.world.profiler.pop();
            var4.resetIdleTimeout();
            var5.resetIdleTimeout();
            this.world.profiler.pop();
        }
    }

    public float getBlastResistance(Explosion var1, World var2, BlockPos var3, BlockState var4) {
        return var4.getBlock().getBlastResistance(this);
    }

    public boolean canExplosionDestroyBlock(Explosion var1, World var2, BlockPos var3, BlockState var4, float var5) {
        return true;
    }

    public int getSafeFallDistance() {
        return 3;
    }

    public Vec3d getLastNetherPortalDirectionVector() {
        return this.lastPortalVec3d;
    }

    public Direction getLastNetherPortalDirection() {
        return this.teleportDirection;
    }

    public boolean canAvoidTraps() {
        return false;
    }

    public void populateCrashReport(CrashReportSection var1) {
        var1.add("Entity Type", new class_4976(this));
        var1.add("Entity ID", this.entityId);
        var1.add("Entity Name", new class_4977(this));
        var1.add("Entity's Exact location", String.format("%.2f, %.2f, %.2f", this.x, this.y, this.z));
        var1.add(
            "Entity's Block location", CrashReportSection.createPositionString(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z))
        );
        var1.add("Entity's Momentum", String.format("%.2f, %.2f, %.2f", this.velocityX, this.velocityY, this.velocityZ));
        var1.add("Entity's Rider", new class_4978(this));
        var1.add("Entity's Vehicle", new class_4979(this));
    }

    @Environment(EnvType.CLIENT)
    public boolean doesRenderOnFire() {
        return this.isOnFire();
    }

    public UUID getUuid() {
        return this.playerUuid;
    }

    public boolean canFly() {
        return true;
    }

    @Override
    public Text getName() {
        LiteralText var1 = new LiteralText(this.getTranslationKey());
        var1.getStyle().setHoverEvent(this.getHoverEvent());
        var1.getStyle().setInsertion(this.getUuid().toString());
        return var1;
    }

    public void setCustomName(String var1) {
        this.dataTracker.setProperty(2, var1);
    }

    public String getCustomName() {
        return this.dataTracker.getString(2);
    }

    public boolean hasCustomName() {
        return this.dataTracker.getString(2).length() > 0;
    }

    public void setCustomNameVisible(boolean var1) {
        this.dataTracker.setProperty(3, Byte.valueOf((byte)(var1 ? 1 : 0)));
    }

    public boolean isCustomNameVisible() {
        return this.dataTracker.getByte(3) == 1;
    }

    public void refreshPositionAfterTeleport(double var1, double var3, double var5) {
        this.refreshPositionAndAngles(var1, var3, var5, this.yaw, this.pitch);
    }

    public void method_8364(int var1) {
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldRenderName() {
        return this.isCustomNameVisible();
    }

    public Direction getHorizontalDirection() {
        return Direction.fromHorizontal(MathHelper.floor(this.yaw * 4.0F / 360.0F + 0.5) & 3);
    }

    protected HoverEvent getHoverEvent() {
        NbtCompound var1 = new NbtCompound();
        String var2 = EntityType.getEntityName(this);
        var1.putString("id", this.getUuid().toString());
        if (var2 != null) {
            var1.putString("type", var2);
        }

        var1.putString("name", this.getTranslationKey());
        return new HoverEvent(HoverEventAction.SHOW_ENTITY, new LiteralText(var1.toString()));
    }

    public boolean isSpectatedBy(ServerPlayerEntity var1) {
        return true;
    }

    public Box getBoundingBox() {
        return this.boundingBox;
    }

    public void setBoundingBox(Box var1) {
        this.boundingBox = var1;
    }

    public float getEyeHeight() {
        return this.height * 0.85F;
    }

    public boolean isOutsideWorldBorder() {
        return this.outsideWorldBorder;
    }

    public void setOutsideWorldBorder(boolean var1) {
        this.outsideWorldBorder = var1;
    }

    public boolean equip(int var1, ItemStack var2) {
        return false;
    }

    @Override
    public void sendMessage(Text var1) {
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return true;
    }

    @Override
    public BlockPos getBlockPos() {
        return new BlockPos(this.x, this.y + 0.5, this.z);
    }

    @Override
    public Vec3d getPos() {
        return new Vec3d(this.x, this.y, this.z);
    }

    @Override
    public World getWorld() {
        return this.world;
    }

    @Override
    public Entity getEntity() {
        return this;
    }

    @Override
    public boolean sendCommandFeedback() {
        return false;
    }

    @Override
    public void method_10786(class_2599 var1, int var2) {
        this.commandStats.method_10792(this, var1, var2);
    }

    public CommandStats getCommandStats() {
        return this.commandStats;
    }

    public void method_10965(Entity var1) {
        this.commandStats.setAllStats(var1.getCommandStats());
    }

    public NbtCompound method_10948() {
        return null;
    }

    @Environment(EnvType.CLIENT)
    public void fromClientNbt(NbtCompound var1) {
    }

    public boolean interactAt(PlayerEntity var1, Vec3d var2) {
        return false;
    }

    public boolean isImmuneToExplosion() {
        return false;
    }

    protected void dealDamage(LivingEntity var1, Entity var2) {
        if (var2 instanceof LivingEntity) {
            EnchantmentHelper.onUserDamaged((LivingEntity)var2, var1);
        }

        EnchantmentHelper.onTargetDamaged(var1, var2);
    }
}

