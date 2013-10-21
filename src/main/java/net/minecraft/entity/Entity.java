package net.minecraft.entity;

import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Block__Sounds;
import net.minecraft.block.Blocks;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.ProtectionEnchantment;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Facings;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public abstract class Entity {
    private static int nextNetworkId;
    private int networkId;
    public double viewDistanceScaling;
    public boolean blocksBuilding;
    public Entity rider;
    public Entity vehicle;
    public boolean teleporting;
    public World world;
    public double lastX;
    public double lastY;
    public double lastZ;
    public double x;
    public double y;
    public double z;
    public double velocityX;
    public double velocityY;
    public double velocityZ;
    public float yaw;
    public float pitch;
    public float lastYaw;
    public float lastPitch;
    public final Box shape;
    public boolean onGround;
    public boolean collidingHorizontally;
    public boolean collidingVertically;
    public boolean colliding;
    public boolean damaged;
    protected boolean inCobweb;
    public boolean immovable;
    public boolean removed;
    public float eyeHeight;
    public float width;
    public float height;
    public float lastWalkDistance;
    public float walkDistance;
    public float distanceMoved;
    public float fallDistance;
    private int blocksWalkedOn;
    public double prevX;
    public double prevY;
    public double prevZ;
    public float eyeHeightSneakOffset;
    public float stepHeight;
    public boolean noClip;
    public float pushSpeedReduction;
    protected Random random;
    public int ticks;
    public int safeOnFireTime;
    private int onFireTimer;
    protected boolean inWater;
    public int invulnerableTimer;
    private boolean firstTick;
    protected boolean immuneToFire;
    protected SyncedData syncedData;
    private double ridingEntityPitchDelta;
    private double ridingEntityYawDelta;
    public boolean inChunk;
    public int chunkX;
    public int chunkY;
    public int chunkZ;
    @Environment(EnvType.CLIENT)
    public int lastKnownX;
    @Environment(EnvType.CLIENT)
    public int lastKnownY;
    @Environment(EnvType.CLIENT)
    public int lastKnownZ;
    public boolean ignoreCameraFrustum;
    public boolean velocityDirty;
    public int portalCooldown;
    protected boolean inPortal;
    protected int portalTime;
    public int dimension;
    protected int facing;
    private boolean invulnerable;
    protected UUID uuid;
    public Entity__Size size;

    public int getNetworkId() {
        return this.networkId;
    }

    public void setNetworkId(int var1) {
        this.networkId = var1;
    }

    public Entity(World var1) {
        this.networkId = nextNetworkId++;
        this.viewDistanceScaling = 1.0;
        this.shape = Box.of(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
        this.immovable = true;
        this.width = 0.6F;
        this.height = 1.8F;
        this.blocksWalkedOn = 1;
        this.random = new Random();
        this.safeOnFireTime = 1;
        this.firstTick = true;
        this.uuid = UUID.randomUUID();
        this.size = Entity__Size.SIZE_2;
        this.world = var1;
        this.setPosition(0.0, 0.0, 0.0);
        if (var1 != null) {
            this.dimension = var1.dimension.id;
        }

        this.syncedData = new SyncedData(this);
        this.syncedData.register(0, (byte)0);
        this.syncedData.register(1, (short)300);
        this.registerSyncedData();
    }

    protected abstract void registerSyncedData();

    public SyncedData getSyncedData() {
        return this.syncedData;
    }

    @Override
    public boolean equals(Object var1) {
        return var1 instanceof Entity ? ((Entity)var1).networkId == this.networkId : false;
    }

    @Override
    public int hashCode() {
        return this.networkId;
    }

    @Environment(EnvType.CLIENT)
    protected void resetPos() {
        if (this.world != null) {
            while (this.y > 0.0) {
                this.setPosition(this.x, this.y, this.z);
                if (this.world.getCollisions(this, this.shape).isEmpty()) {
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

    protected void setSize(float var1, float var2) {
        if (var1 != this.width || var2 != this.height) {
            float var3 = this.width;
            this.width = var1;
            this.height = var2;
            this.shape.maxX = this.shape.minX + this.width;
            this.shape.maxZ = this.shape.minZ + this.width;
            this.shape.maxY = this.shape.minY + this.height;
            if (this.width > var3 && !this.firstTick && !this.world.isMultiplayer) {
                this.move(var3 - this.width, 0.0, var3 - this.width);
            }
        }

        float var4 = var1 % 2.0F;
        if (var4 < 0.375) {
            this.size = Entity__Size.SIZE_1;
        } else if (var4 < 0.75) {
            this.size = Entity__Size.SIZE_2;
        } else if (var4 < 1.0) {
            this.size = Entity__Size.SIZE_3;
        } else if (var4 < 1.375) {
            this.size = Entity__Size.SIZE_4;
        } else if (var4 < 1.75) {
            this.size = Entity__Size.SIZE_5;
        } else {
            this.size = Entity__Size.SIZE_6;
        }
    }

    protected void setRotation(float var1, float var2) {
        this.yaw = var1 % 360.0F;
        this.pitch = var2 % 360.0F;
    }

    public void setPosition(double var1, double var3, double var5) {
        this.x = var1;
        this.y = var3;
        this.z = var5;
        float var7 = this.width / 2.0F;
        float var8 = this.height;
        this.shape
            .set(
                var1 - var7,
                var3 - this.eyeHeight + this.eyeHeightSneakOffset,
                var5 - var7,
                var1 + var7,
                var3 - this.eyeHeight + this.eyeHeightSneakOffset + var8,
                var5 + var7
            );
    }

    @Environment(EnvType.CLIENT)
    public void updateLocalPlayerCamera(float var1, float var2) {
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

        this.lastPitch = this.lastPitch + (this.pitch - var3);
        this.lastYaw = this.lastYaw + (this.yaw - var4);
    }

    public void tick() {
        this.baseTick();
    }

    public void baseTick() {
        this.world.profiler.push("entityBaseTick");
        if (this.vehicle != null && this.vehicle.removed) {
            this.vehicle = null;
        }

        this.lastWalkDistance = this.walkDistance;
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.lastPitch = this.pitch;
        this.lastYaw = this.yaw;
        if (!this.world.isMultiplayer && this.world instanceof ServerWorld) {
            this.world.profiler.push("portal");
            MinecraftServer var1 = ((ServerWorld)this.world).getServer();
            int var2 = this.getMaxNetherPortalTime();
            if (this.inPortal) {
                if (var1.isNetherAllowed()) {
                    if (this.vehicle == null && this.portalTime++ >= var2) {
                        this.portalTime = var2;
                        this.portalCooldown = this.getPortalCooldown();
                        byte var3;
                        if (this.world.dimension.id == -1) {
                            var3 = 0;
                        } else {
                            var3 = -1;
                        }

                        this.changeDimension(var3);
                    }

                    this.inPortal = false;
                }
            } else {
                if (this.portalTime > 0) {
                    this.portalTime -= 4;
                }

                if (this.portalTime < 0) {
                    this.portalTime = 0;
                }
            }

            if (this.portalCooldown > 0) {
                this.portalCooldown--;
            }

            this.world.profiler.pop();
        }

        if (this.isSprinting() && !this.isInWater()) {
            int var5 = MathHelper.floor(this.x);
            int var6 = MathHelper.floor(this.y - 0.2F - this.eyeHeight);
            int var7 = MathHelper.floor(this.z);
            Block var4 = this.world.getBlock(var5, var6, var7);
            if (var4.getMaterial() != Material.AIR) {
                this.world
                    .addParticle(
                        "blockcrack_" + Block.getId(var4) + "_" + this.world.getBlockMetadata(var5, var6, var7),
                        this.x + (this.random.nextFloat() - 0.5) * this.width,
                        this.shape.minY + 0.1,
                        this.z + (this.random.nextFloat() - 0.5) * this.width,
                        -this.velocityX * 4.0,
                        1.5,
                        -this.velocityZ * 4.0
                    );
            }
        }

        this.checkWaterCollisions();
        if (this.world.isMultiplayer) {
            this.onFireTimer = 0;
        } else if (this.onFireTimer > 0) {
            if (this.immuneToFire) {
                this.onFireTimer -= 4;
                if (this.onFireTimer < 0) {
                    this.onFireTimer = 0;
                }
            } else {
                if (this.onFireTimer % 20 == 0) {
                    this.takeDamage(DamageSource.ON_FIRE, 1.0F);
                }

                this.onFireTimer--;
            }
        }

        if (this.isInLava()) {
            this.takeLavaDamage();
            this.fallDistance *= 0.5F;
        }

        if (this.y < -64.0) {
            this.voidTick();
        }

        if (!this.world.isMultiplayer) {
            this.setFlag(0, this.onFireTimer > 0);
        }

        this.firstTick = false;
        this.world.profiler.pop();
    }

    public int getMaxNetherPortalTime() {
        return 0;
    }

    protected void takeLavaDamage() {
        if (!this.immuneToFire) {
            this.takeDamage(DamageSource.LAVA, 4.0F);
            this.setOnFireFor(15);
        }
    }

    public void setOnFireFor(int var1) {
        int var2 = var1 * 20;
        var2 = ProtectionEnchantment.modifyOnFireTimer(this, var2);
        if (this.onFireTimer < var2) {
            this.onFireTimer = var2;
        }
    }

    public void extinguish() {
        this.onFireTimer = 0;
    }

    protected void voidTick() {
        this.remove();
    }

    public boolean canMove(double var1, double var3, double var5) {
        Box var7 = this.shape.moved(var1, var3, var5);
        List var8 = this.world.getCollisions(this, var7);
        return !var8.isEmpty() ? false : !this.world.containsLiquid(var7);
    }

    public void move(double var1, double var3, double var5) {
        if (this.noClip) {
            this.shape.move(var1, var3, var5);
            this.x = (this.shape.minX + this.shape.maxX) / 2.0;
            this.y = this.shape.minY + this.eyeHeight - this.eyeHeightSneakOffset;
            this.z = (this.shape.minZ + this.shape.maxZ) / 2.0;
        } else {
            this.world.profiler.push("move");
            this.eyeHeightSneakOffset *= 0.4F;
            double var7 = this.x;
            double var9 = this.y;
            double var11 = this.z;
            if (this.inCobweb) {
                this.inCobweb = false;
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
            Box var19 = this.shape.copy();
            boolean var20 = this.onGround && this.isSneaking() && this instanceof PlayerEntity;
            if (var20) {
                double var21 = 0.05;

                while (var1 != 0.0 && this.world.getCollisions(this, this.shape.moved(var1, -1.0, 0.0)).isEmpty()) {
                    if (var1 < var21 && var1 >= -var21) {
                        var1 = 0.0;
                    } else if (var1 > 0.0) {
                        var1 -= var21;
                    } else {
                        var1 += var21;
                    }

                    var13 = var1;
                }

                for (; var5 != 0.0 && this.world.getCollisions(this, this.shape.moved(0.0, -1.0, var5)).isEmpty(); var17 = var5) {
                    if (var5 < var21 && var5 >= -var21) {
                        var5 = 0.0;
                    } else if (var5 > 0.0) {
                        var5 -= var21;
                    } else {
                        var5 += var21;
                    }
                }

                while (var1 != 0.0 && var5 != 0.0 && this.world.getCollisions(this, this.shape.moved(var1, -1.0, var5)).isEmpty()) {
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

            List var37 = this.world.getCollisions(this, this.shape.expanded(var1, var3, var5));

            for (int var22 = 0; var22 < var37.size(); var22++) {
                var3 = ((Box)var37.get(var22)).intersectY(this.shape, var3);
            }

            this.shape.move(0.0, var3, 0.0);
            if (!this.immovable && var15 != var3) {
                var5 = 0.0;
                var3 = 0.0;
                var1 = 0.0;
            }

            boolean var39 = this.onGround || var15 != var3 && var15 < 0.0;

            for (int var23 = 0; var23 < var37.size(); var23++) {
                var1 = ((Box)var37.get(var23)).intersectX(this.shape, var1);
            }

            this.shape.move(var1, 0.0, 0.0);
            if (!this.immovable && var13 != var1) {
                var5 = 0.0;
                var3 = 0.0;
                var1 = 0.0;
            }

            for (int var40 = 0; var40 < var37.size(); var40++) {
                var5 = ((Box)var37.get(var40)).intersectZ(this.shape, var5);
            }

            this.shape.move(0.0, 0.0, var5);
            if (!this.immovable && var17 != var5) {
                var5 = 0.0;
                var3 = 0.0;
                var1 = 0.0;
            }

            if (this.stepHeight > 0.0F && var39 && (var20 || this.eyeHeightSneakOffset < 0.05F) && (var13 != var1 || var17 != var5)) {
                double var41 = var1;
                double var25 = var3;
                double var27 = var5;
                var1 = var13;
                var3 = this.stepHeight;
                var5 = var17;
                Box var29 = this.shape.copy();
                this.shape.set(var19);
                var37 = this.world.getCollisions(this, this.shape.expanded(var1, var3, var5));

                for (int var30 = 0; var30 < var37.size(); var30++) {
                    var3 = ((Box)var37.get(var30)).intersectY(this.shape, var3);
                }

                this.shape.move(0.0, var3, 0.0);
                if (!this.immovable && var15 != var3) {
                    var5 = 0.0;
                    var3 = 0.0;
                    var1 = 0.0;
                }

                for (int var47 = 0; var47 < var37.size(); var47++) {
                    var1 = ((Box)var37.get(var47)).intersectX(this.shape, var1);
                }

                this.shape.move(var1, 0.0, 0.0);
                if (!this.immovable && var13 != var1) {
                    var5 = 0.0;
                    var3 = 0.0;
                    var1 = 0.0;
                }

                for (int var48 = 0; var48 < var37.size(); var48++) {
                    var5 = ((Box)var37.get(var48)).intersectZ(this.shape, var5);
                }

                this.shape.move(0.0, 0.0, var5);
                if (!this.immovable && var17 != var5) {
                    var5 = 0.0;
                    var3 = 0.0;
                    var1 = 0.0;
                }

                if (!this.immovable && var15 != var3) {
                    var5 = 0.0;
                    var3 = 0.0;
                    var1 = 0.0;
                } else {
                    var3 = -this.stepHeight;

                    for (int var49 = 0; var49 < var37.size(); var49++) {
                        var3 = ((Box)var37.get(var49)).intersectY(this.shape, var3);
                    }

                    this.shape.move(0.0, var3, 0.0);
                }

                if (var41 * var41 + var27 * var27 >= var1 * var1 + var5 * var5) {
                    var1 = var41;
                    var3 = var25;
                    var5 = var27;
                    this.shape.set(var29);
                }
            }

            this.world.profiler.pop();
            this.world.profiler.push("rest");
            this.x = (this.shape.minX + this.shape.maxX) / 2.0;
            this.y = this.shape.minY + this.eyeHeight - this.eyeHeightSneakOffset;
            this.z = (this.shape.minZ + this.shape.maxZ) / 2.0;
            this.collidingHorizontally = var13 != var1 || var17 != var5;
            this.collidingVertically = var15 != var3;
            this.onGround = var15 != var3 && var15 < 0.0;
            this.colliding = this.collidingHorizontally || this.collidingVertically;
            this.checkFallDamage(var3, this.onGround);
            if (var13 != var1) {
                this.velocityX = 0.0;
            }

            if (var15 != var3) {
                this.velocityY = 0.0;
            }

            if (var17 != var5) {
                this.velocityZ = 0.0;
            }

            double var42 = this.x - var7;
            double var43 = this.y - var9;
            double var44 = this.z - var11;
            if (this.makesSteps() && !var20 && this.vehicle == null) {
                int var45 = MathHelper.floor(this.x);
                int var50 = MathHelper.floor(this.y - 0.2F - this.eyeHeight);
                int var31 = MathHelper.floor(this.z);
                Block var32 = this.world.getBlock(var45, var50, var31);
                int var33 = this.world.getBlock(var45, var50 - 1, var31).getRenderType();
                if (var33 == 11 || var33 == 32 || var33 == 21) {
                    var32 = this.world.getBlock(var45, var50 - 1, var31);
                }

                if (var32 != Blocks.LADDER) {
                    var43 = 0.0;
                }

                this.walkDistance = (float)(this.walkDistance + MathHelper.sqrt(var42 * var42 + var44 * var44) * 0.6);
                this.distanceMoved = (float)(this.distanceMoved + MathHelper.sqrt(var42 * var42 + var43 * var43 + var44 * var44) * 0.6);
                if (this.distanceMoved > this.blocksWalkedOn && var32.getMaterial() != Material.AIR) {
                    this.blocksWalkedOn = (int)this.distanceMoved + 1;
                    if (this.isInWater()) {
                        float var34 = MathHelper.sqrt(
                                this.velocityX * this.velocityX * 0.2F + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ * 0.2F
                            )
                            * 0.35F;
                        if (var34 > 1.0F) {
                            var34 = 1.0F;
                        }

                        this.playSound(this.getSwimSound(), var34, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                    }

                    this.playStepSound(var45, var50, var31, var32);
                    var32.onSteppedOn(this.world, var45, var50, var31, this);
                }
            }

            try {
                this.checkBlockCollisions();
            } catch (Throwable var35) {
                CrashReport var51 = CrashReport.of(var35, "Checking entity block collision");
                CrashReportCategory var52 = var51.addCategory("Entity being checked for collision");
                this.populateCrashReport(var52);
                throw new CrashException(var51);
            }

            boolean var46 = this.isInWaterOrRain();
            if (this.world.containsFireSource(this.shape.contract(0.001, 0.001, 0.001))) {
                this.takeFireDamage(1);
                if (!var46) {
                    this.onFireTimer++;
                    if (this.onFireTimer == 0) {
                        this.setOnFireFor(8);
                    }
                }
            } else if (this.onFireTimer <= 0) {
                this.onFireTimer = -this.safeOnFireTime;
            }

            if (var46 && this.onFireTimer > 0) {
                this.playSound("random.fizz", 0.7F, 1.6F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                this.onFireTimer = -this.safeOnFireTime;
            }

            this.world.profiler.pop();
        }
    }

    protected String getSwimSound() {
        return "game.neutral.swim";
    }

    protected void checkBlockCollisions() {
        int var1 = MathHelper.floor(this.shape.minX + 0.001);
        int var2 = MathHelper.floor(this.shape.minY + 0.001);
        int var3 = MathHelper.floor(this.shape.minZ + 0.001);
        int var4 = MathHelper.floor(this.shape.maxX - 0.001);
        int var5 = MathHelper.floor(this.shape.maxY - 0.001);
        int var6 = MathHelper.floor(this.shape.maxZ - 0.001);
        if (this.world.isAreaLoaded(var1, var2, var3, var4, var5, var6)) {
            for (int var7 = var1; var7 <= var4; var7++) {
                for (int var8 = var2; var8 <= var5; var8++) {
                    for (int var9 = var3; var9 <= var6; var9++) {
                        Block var10 = this.world.getBlock(var7, var8, var9);

                        try {
                            var10.onEntityCollision(this.world, var7, var8, var9, this);
                        } catch (Throwable var14) {
                            CrashReport var12 = CrashReport.of(var14, "Colliding entity with block");
                            CrashReportCategory var13 = var12.addCategory("Block being collided with");
                            CrashReportCategory.addBlockDetails(var13, var7, var8, var9, var10, this.world.getBlockMetadata(var7, var8, var9));
                            throw new CrashException(var12);
                        }
                    }
                }
            }
        }
    }

    protected void playStepSound(int var1, int var2, int var3, Block var4) {
        Block__Sounds var5 = var4.sounds;
        if (this.world.getBlock(var1, var2 + 1, var3) == Blocks.SNOW_LAYER) {
            var5 = Blocks.SNOW_LAYER.sounds;
            this.playSound(var5.getStepping(), var5.getVolume() * 0.15F, var5.getPitch());
        } else if (!var4.getMaterial().isLiquid()) {
            this.playSound(var5.getStepping(), var5.getVolume() * 0.15F, var5.getPitch());
        }
    }

    public void playSound(String var1, float var2, float var3) {
        this.world.playSound(this, var1, var2, var3);
    }

    protected boolean makesSteps() {
        return true;
    }

    protected void checkFallDamage(double var1, boolean var3) {
        if (var3) {
            if (this.fallDistance > 0.0F) {
                this.takeFallDamage(this.fallDistance);
                this.fallDistance = 0.0F;
            }
        } else if (var1 < 0.0) {
            this.fallDistance = (float)(this.fallDistance - var1);
        }
    }

    public Box getCollisionShape() {
        return null;
    }

    protected void takeFireDamage(int var1) {
        if (!this.immuneToFire) {
            this.takeDamage(DamageSource.FIRE, var1);
        }
    }

    public final boolean isImmuneToFire() {
        return this.immuneToFire;
    }

    protected void takeFallDamage(float var1) {
        if (this.rider != null) {
            this.rider.takeFallDamage(var1);
        }
    }

    public boolean isInWaterOrRain() {
        return this.inWater
            || this.world.isRaining(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z))
            || this.world.isRaining(MathHelper.floor(this.x), MathHelper.floor(this.y + this.height), MathHelper.floor(this.z));
    }

    public boolean isInWater() {
        return this.inWater;
    }

    public boolean checkWaterCollisions() {
        if (this.world.applyLiquidDrag(this.shape.grown(0.0, -0.4F, 0.0).contract(0.001, 0.001, 0.001), Material.WATER, this)) {
            if (!this.inWater && !this.firstTick) {
                float var1 = MathHelper.sqrt(this.velocityX * this.velocityX * 0.2F + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ * 0.2F)
                    * 0.2F;
                if (var1 > 1.0F) {
                    var1 = 1.0F;
                }

                this.playSound(this.getSplashSound(), var1, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                float var2 = MathHelper.floor(this.shape.minY);

                for (int var3 = 0; var3 < 1.0F + this.width * 20.0F; var3++) {
                    float var4 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width;
                    float var5 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width;
                    this.world
                        .addParticle(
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
                    this.world.addParticle("splash", this.x + var7, var2 + 1.0F, this.z + var8, this.velocityX, this.velocityY, this.velocityZ);
                }
            }

            this.fallDistance = 0.0F;
            this.inWater = true;
            this.onFireTimer = 0;
        } else {
            this.inWater = false;
        }

        return this.inWater;
    }

    protected String getSplashSound() {
        return "game.neutral.swim.splash";
    }

    public boolean isSubmergedIn(Material var1) {
        double var2 = this.y + this.getEyeHeight();
        int var4 = MathHelper.floor(this.x);
        int var5 = MathHelper.floor(MathHelper.floor(var2));
        int var6 = MathHelper.floor(this.z);
        Block var7 = this.world.getBlock(var4, var5, var6);
        if (var7.getMaterial() == var1) {
            float var8 = LiquidBlock.getHeightLoss(this.world.getBlockMetadata(var4, var5, var6)) - 0.11111111F;
            float var9 = var5 + 1 - var8;
            return var2 < var9;
        } else {
            return false;
        }
    }

    public float getEyeHeight() {
        return 0.0F;
    }

    public boolean isInLava() {
        return this.world.containsMaterial(this.shape.grown(-0.1F, -0.4F, -0.1F), Material.LAVA);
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

    public float getBrightness(float var1) {
        int var2 = MathHelper.floor(this.x);
        int var3 = MathHelper.floor(this.z);
        if (this.world.isChunkLoaded(var2, 0, var3)) {
            double var4 = (this.shape.maxY - this.shape.minY) * 0.66;
            int var6 = MathHelper.floor(this.y - this.eyeHeight + var4);
            return this.world.getBrightness(var2, var6, var3);
        } else {
            return 0.0F;
        }
    }

    @Environment(EnvType.CLIENT)
    public int getLightLevel(float var1) {
        int var2 = MathHelper.floor(this.x);
        int var3 = MathHelper.floor(this.z);
        if (this.world.isChunkLoaded(var2, 0, var3)) {
            double var4 = (this.shape.maxY - this.shape.minY) * 0.66;
            int var6 = MathHelper.floor(this.y - this.eyeHeight + var4);
            return this.world.getLightColor(var2, var6, var3, 0);
        } else {
            return 0;
        }
    }

    public void setWorld(World var1) {
        this.world = var1;
    }

    public void updatePositionAndAngles(double var1, double var3, double var5, float var7, float var8) {
        this.lastX = this.x = var1;
        this.lastY = this.y = var3;
        this.lastZ = this.z = var5;
        this.lastYaw = this.yaw = var7;
        this.lastPitch = this.pitch = var8;
        this.eyeHeightSneakOffset = 0.0F;
        double var9 = this.lastYaw - var7;
        if (var9 < -180.0) {
            this.lastYaw += 360.0F;
        }

        if (var9 >= 180.0) {
            this.lastYaw -= 360.0F;
        }

        this.setPosition(this.x, this.y, this.z);
        this.setRotation(var7, var8);
    }

    public void setPositionAndAngles(double var1, double var3, double var5, float var7, float var8) {
        this.prevX = this.lastX = this.x = var1;
        this.prevY = this.lastY = this.y = var3 + this.eyeHeight;
        this.prevZ = this.lastZ = this.z = var5;
        this.yaw = var7;
        this.pitch = var8;
        this.setPosition(this.x, this.y, this.z);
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

    public void push(Entity var1) {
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

    protected void markDamaged() {
        this.damaged = true;
    }

    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable()) {
            return false;
        }

        this.markDamaged();
        return false;
    }

    public boolean hasCollision() {
        return false;
    }

    public boolean isPushable() {
        return false;
    }

    public void takeKillScore(Entity var1, int var2) {
    }

    public boolean writeNbt(NbtCompound var1) {
        String var2 = this.getTypeId();
        if (!this.removed && var2 != null) {
            var1.putString("id", var2);
            this.writeNbtWithoutId(var1);
            return true;
        } else {
            return false;
        }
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
        double var3 = this.shape.getAverageSideLength();
        var3 *= 64.0 * this.viewDistanceScaling;
        return var1 < var3 * var3;
    }

    public boolean writeNbtIfNotMount(NbtCompound var1) {
        String var2 = this.getTypeId();
        if (!this.removed && var2 != null && this.rider == null) {
            var1.putString("id", var2);
            this.writeNbtWithoutId(var1);
            return true;
        } else {
            return false;
        }
    }

    public void writeNbtWithoutId(NbtCompound var1) {
        try {
            var1.put("Pos", this.toNbtList(this.x, this.y + this.eyeHeightSneakOffset, this.z));
            var1.put("Motion", this.toNbtList(this.velocityX, this.velocityY, this.velocityZ));
            var1.put("Rotation", this.toNbtList(this.yaw, this.pitch));
            var1.putFloat("FallDistance", this.fallDistance);
            var1.putShort("Fire", (short)this.onFireTimer);
            var1.putShort("Air", (short)this.getBreath());
            var1.putBoolean("OnGround", this.onGround);
            var1.putInt("Dimension", this.dimension);
            var1.putBoolean("Invulnerable", this.invulnerable);
            var1.putInt("PortalCooldown", this.portalCooldown);
            var1.putLong("UUIDMost", this.getUuid().getMostSignificantBits());
            var1.putLong("UUIDLeast", this.getUuid().getLeastSignificantBits());
            this.writeCustomNbt(var1);
            if (this.vehicle != null) {
                NbtCompound var2 = new NbtCompound();
                if (this.vehicle.writeNbt(var2)) {
                    var1.put("Riding", var2);
                }
            }
        } catch (Throwable var5) {
            CrashReport var3 = CrashReport.of(var5, "Saving entity NBT");
            CrashReportCategory var4 = var3.addCategory("Entity being saved");
            this.populateCrashReport(var4);
            throw new CrashException(var3);
        }
    }

    public void readNbt(NbtCompound var1) {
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

            this.lastX = this.prevX = this.x = var2.getDouble(0);
            this.lastY = this.prevY = this.y = var2.getDouble(1);
            this.lastZ = this.prevZ = this.z = var2.getDouble(2);
            this.lastYaw = this.yaw = var7.getFloat(0);
            this.lastPitch = this.pitch = var7.getFloat(1);
            this.fallDistance = var1.getFloat("FallDistance");
            this.onFireTimer = var1.getShort("Fire");
            this.setBreath(var1.getShort("Air"));
            this.onGround = var1.getBoolean("OnGround");
            this.dimension = var1.getInt("Dimension");
            this.invulnerable = var1.getBoolean("Invulnerable");
            this.portalCooldown = var1.getInt("PortalCooldown");
            if (var1.contains("UUIDMost", 4) && var1.contains("UUIDLeast", 4)) {
                this.uuid = new UUID(var1.getLong("UUIDMost"), var1.getLong("UUIDLeast"));
            }

            this.setPosition(this.x, this.y, this.z);
            this.setRotation(this.yaw, this.pitch);
            this.readCustomNbt(var1);
            if (this.shouldSetPositionOnLoad()) {
                this.setPosition(this.x, this.y, this.z);
            }
        } catch (Throwable var5) {
            CrashReport var3 = CrashReport.of(var5, "Loading entity NBT");
            CrashReportCategory var4 = var3.addCategory("Entity being loaded");
            this.populateCrashReport(var4);
            throw new CrashException(var3);
        }
    }

    protected boolean shouldSetPositionOnLoad() {
        return true;
    }

    protected final String getTypeId() {
        return Entities.getKey(this);
    }

    protected abstract void readCustomNbt(NbtCompound nbtCompound);

    protected abstract void writeCustomNbt(NbtCompound nbtCompound);

    public void load() {
    }

    protected NbtList toNbtList(double... var1) {
        NbtList var2 = new NbtList();

        for (double var6 : var1) {
            var2.addElement(new NbtDouble(var6));
        }

        return var2;
    }

    protected NbtList toNbtList(float... var1) {
        NbtList var2 = new NbtList();

        for (float var6 : var1) {
            var2.addElement(new NbtFloat(var6));
        }

        return var2;
    }

    @Environment(EnvType.CLIENT)
    public float getShadowHeightOffset() {
        return this.height / 2.0F;
    }

    public ItemEntity dropItem(Item var1, int var2) {
        return this.dropItem(var1, var2, 0.0F);
    }

    public ItemEntity dropItem(Item var1, int var2, float var3) {
        return this.dropItem(new ItemStack(var1, var2, 0), var3);
    }

    public ItemEntity dropItem(ItemStack var1, float var2) {
        if (var1.size != 0 && var1.getItem() != null) {
            ItemEntity var3 = new ItemEntity(this.world, this.x, this.y + var2, this.z, var1);
            var3.pickUpDelay = 10;
            this.world.addEntity(var3);
            return var3;
        } else {
            return null;
        }
    }

    public boolean isAlive() {
        return !this.removed;
    }

    public boolean isInWall() {
        for (int var1 = 0; var1 < 8; var1++) {
            float var2 = ((var1 >> 0) % 2 - 0.5F) * this.width * 0.8F;
            float var3 = ((var1 >> 1) % 2 - 0.5F) * 0.1F;
            float var4 = ((var1 >> 2) % 2 - 0.5F) * this.width * 0.8F;
            int var5 = MathHelper.floor(this.x + var2);
            int var6 = MathHelper.floor(this.y + this.getEyeHeight() + var3);
            int var7 = MathHelper.floor(this.z + var4);
            if (this.world.getBlock(var5, var6, var7).isSolid()) {
                return true;
            }
        }

        return false;
    }

    public boolean interact(PlayerEntity var1) {
        return false;
    }

    public Box getCollisionAgainstShape(Entity var1) {
        return null;
    }

    public void rideTick() {
        if (this.vehicle.removed) {
            this.vehicle = null;
        } else {
            this.velocityX = 0.0;
            this.velocityY = 0.0;
            this.velocityZ = 0.0;
            this.tick();
            if (this.vehicle != null) {
                this.vehicle.updateRiderPositon();
                this.ridingEntityYawDelta = this.ridingEntityYawDelta + (this.vehicle.yaw - this.vehicle.lastYaw);
                this.ridingEntityPitchDelta = this.ridingEntityPitchDelta + (this.vehicle.pitch - this.vehicle.lastPitch);

                while (this.ridingEntityYawDelta >= 180.0) {
                    this.ridingEntityYawDelta -= 360.0;
                }

                while (this.ridingEntityYawDelta < -180.0) {
                    this.ridingEntityYawDelta += 360.0;
                }

                while (this.ridingEntityPitchDelta >= 180.0) {
                    this.ridingEntityPitchDelta -= 360.0;
                }

                while (this.ridingEntityPitchDelta < -180.0) {
                    this.ridingEntityPitchDelta += 360.0;
                }

                double var1 = this.ridingEntityYawDelta * 0.5;
                double var3 = this.ridingEntityPitchDelta * 0.5;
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

                this.ridingEntityYawDelta -= var1;
                this.ridingEntityPitchDelta -= var3;
            }
        }
    }

    public void updateRiderPositon() {
        if (this.rider != null) {
            this.rider.setPosition(this.x, this.y + this.getMountHeight() + this.rider.getRideHeight(), this.z);
        }
    }

    public double getRideHeight() {
        return this.eyeHeight;
    }

    public double getMountHeight() {
        return this.height * 0.75;
    }

    public void startRiding(Entity var1) {
        this.ridingEntityPitchDelta = 0.0;
        this.ridingEntityYawDelta = 0.0;
        if (var1 == null) {
            if (this.vehicle != null) {
                this.setPositionAndAngles(this.vehicle.x, this.vehicle.shape.minY + this.vehicle.height, this.vehicle.z, this.yaw, this.pitch);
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

    @Environment(EnvType.CLIENT)
    public void lerpPositionAndAngles(double var1, double var3, double var5, float var7, float var8, int var9) {
        this.setPosition(var1, var3, var5);
        this.setRotation(var7, var8);
        List var10 = this.world.getCollisions(this, this.shape.contract(0.03125, 0.0, 0.03125));
        if (!var10.isEmpty()) {
            double var11 = 0.0;

            for (int var13 = 0; var13 < var10.size(); var13++) {
                Box var14 = (Box)var10.get(var13);
                if (var14.maxY > var11) {
                    var11 = var14.maxY;
                }
            }

            var3 += var11 - this.shape.minY;
            this.setPosition(var1, var3, var5);
        }
    }

    public float getPickRadius() {
        return 0.1F;
    }

    public Vec3d getLookVector() {
        return null;
    }

    public void onPortalCollision() {
        if (this.portalCooldown > 0) {
            this.portalCooldown = this.getPortalCooldown();
        } else {
            double var1 = this.lastX - this.x;
            double var3 = this.lastZ - this.z;
            if (!this.world.isMultiplayer && !this.inPortal) {
                this.facing = Facings.fromRelativePosition(var1, var3);
            }

            this.inPortal = true;
        }
    }

    public int getPortalCooldown() {
        return 300;
    }

    @Environment(EnvType.CLIENT)
    public void lerpVelocity(double var1, double var3, double var5) {
        this.velocityX = var1;
        this.velocityY = var3;
        this.velocityZ = var5;
    }

    @Environment(EnvType.CLIENT)
    public void doEvent(byte var1) {
    }

    @Environment(EnvType.CLIENT)
    public void animateDamage() {
    }

    public ItemStack[] getEquipment() {
        return null;
    }

    public void setEquipment(int var1, ItemStack var2) {
    }

    public boolean isOnFire() {
        boolean var1 = this.world != null && this.world.isMultiplayer;
        return !this.immuneToFire && (this.onFireTimer > 0 || var1 && this.getFlag(0));
    }

    public boolean isRiding() {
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

    public void setInvisible(boolean var1) {
        this.setFlag(5, var1);
    }

    @Environment(EnvType.CLIENT)
    public boolean isInvisibleTo(PlayerEntity var1) {
        return this.isInvisible();
    }

    @Environment(EnvType.CLIENT)
    public boolean isUsingItem() {
        return this.getFlag(4);
    }

    public void setUsingItem(boolean var1) {
        this.setFlag(4, var1);
    }

    protected boolean getFlag(int var1) {
        return (this.syncedData.getByte(0) & 1 << var1) != 0;
    }

    protected void setFlag(int var1, boolean var2) {
        byte var3 = this.syncedData.getByte(0);
        if (var2) {
            this.syncedData.update(0, (byte)(var3 | 1 << var1));
        } else {
            this.syncedData.update(0, (byte)(var3 & ~(1 << var1)));
        }
    }

    public int getBreath() {
        return this.syncedData.getShort(1);
    }

    public void setBreath(int var1) {
        this.syncedData.update(1, (short)var1);
    }

    public void struckByLightning(LightningBoltEntity var1) {
        this.takeFireDamage(5);
        this.onFireTimer++;
        if (this.onFireTimer == 0) {
            this.setOnFireFor(8);
        }
    }

    public void onKill(LivingEntity var1) {
    }

    protected boolean pushAwayFrom(double var1, double var3, double var5) {
        int var7 = MathHelper.floor(var1);
        int var8 = MathHelper.floor(var3);
        int var9 = MathHelper.floor(var5);
        double var10 = var1 - var7;
        double var12 = var3 - var8;
        double var14 = var5 - var9;
        List var16 = this.world.getBlockCollisions(this.shape);
        if (var16.isEmpty() && !this.world.isFullCube(var7, var8, var9)) {
            return false;
        }

        boolean var17 = !this.world.isFullCube(var7 - 1, var8, var9);
        boolean var18 = !this.world.isFullCube(var7 + 1, var8, var9);
        boolean var19 = !this.world.isFullCube(var7, var8 - 1, var9);
        boolean var20 = !this.world.isFullCube(var7, var8 + 1, var9);
        boolean var21 = !this.world.isFullCube(var7, var8, var9 - 1);
        boolean var22 = !this.world.isFullCube(var7, var8, var9 + 1);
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

    public void onCobwebCollision() {
        this.inCobweb = true;
        this.fallDistance = 0.0F;
    }

    public String getName() {
        String var1 = Entities.getKey(this);
        if (var1 == null) {
            var1 = "generic";
        }

        return I18n.translate("entity." + var1 + ".name");
    }

    public Entity[] getParts() {
        return null;
    }

    public boolean is(Entity var1) {
        return this == var1;
    }

    public float getHeadYaw() {
        return 0.0F;
    }

    public boolean canBePunched() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public void setHeadYaw(float var1) {
    }

    public boolean onPunched(Entity var1) {
        return false;
    }

    @Override
    public String toString() {
        return String.format(
            "%s['%s'/%d, l='%s', x=%.2f, y=%.2f, z=%.2f]",
            this.getClass().getSimpleName(),
            this.getName(),
            this.networkId,
            this.world == null ? "~NULL~" : this.world.getData().getName(),
            this.x,
            this.y,
            this.z
        );
    }

    public boolean isInvulnerable() {
        return this.invulnerable;
    }

    public void copyPositionAndRotationFrom(Entity var1) {
        this.setPositionAndAngles(var1.x, var1.y, var1.z, var1.yaw, var1.pitch);
    }

    public void copyNbtFrom(Entity var1, boolean var2) {
        NbtCompound var3 = new NbtCompound();
        var1.writeNbtWithoutId(var3);
        this.readNbt(var3);
        this.portalCooldown = var1.portalCooldown;
        this.facing = var1.facing;
    }

    public void changeDimension(int var1) {
        if (!this.world.isMultiplayer && !this.removed) {
            this.world.profiler.push("changeDimension");
            MinecraftServer var2 = MinecraftServer.getInstance();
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
            var2.getPlayerManager().changeDimension(this, var3, var4, var5);
            this.world.profiler.swap("reloading");
            Entity var6 = Entities.createSilently(Entities.getKey(this), var5);
            if (var6 != null) {
                var6.copyNbtFrom(this, true);
                if (var3 == 1 && var1 == 1) {
                    Vec3i var7 = var5.getSpawnPoint();
                    var7.y = this.world.getSurfaceHeight(var7.x, var7.z);
                    var6.setPositionAndAngles(var7.x, var7.y, var7.z, var6.yaw, var6.pitch);
                }

                var5.addEntity(var6);
            }

            this.removed = true;
            this.world.profiler.pop();
            var4.resetIdleTimeout();
            var5.resetIdleTimeout();
            this.world.profiler.pop();
        }
    }

    public float getBlastResistance(Explosion var1, World var2, int var3, int var4, int var5, Block var6) {
        return var6.getBlastResistance(this);
    }

    public boolean canExplodeBlock(Explosion var1, World var2, int var3, int var4, int var5, Block var6, float var7) {
        return true;
    }

    public int getSafeFallDistance() {
        return 3;
    }

    public int getLastPortalFacing() {
        return this.facing;
    }

    public boolean canAvoidTraps() {
        return false;
    }

    public void populateCrashReport(CrashReportCategory var1) {
        var1.add("Entity Type", new Entity__91836059(this));
        var1.add("Entity ID", this.networkId);
        var1.add("Entity Name", new Entity__86111009(this));
        var1.add("Entity's Exact location", String.format("%.2f, %.2f, %.2f", this.x, this.y, this.z));
        var1.add("Entity's Block location", CrashReportCategory.formatPosition(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z)));
        var1.add("Entity's Momentum", String.format("%.2f, %.2f, %.2f", this.velocityX, this.velocityY, this.velocityZ));
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldRenderOnFire() {
        return this.isOnFire();
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public boolean hasLiquidCollision() {
        return true;
    }

    public Text getDisplayName() {
        return new LiteralText(this.getName());
    }

    public void onDataValueChanged(int var1) {
    }
}

