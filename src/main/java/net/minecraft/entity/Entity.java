package net.minecraft.entity;

import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Block__Sounds;
import net.minecraft.block.Blocks;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.pattern.BlockPattern__Match;
import net.minecraft.block.state.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.ProtectionEnchantment;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandResults__Type;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.HoverEvent__Action;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.util.math.Direction__AxisDirection;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public abstract class Entity implements CommandSource {
    private static final Box INITIAL_SHAPE = new Box(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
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
    private Box shape;
    public boolean onGround;
    public boolean collidingHorizontally;
    public boolean collidingVertically;
    public boolean colliding;
    public boolean damaged;
    protected boolean inCobweb;
    private boolean outsideWorldBorder;
    public boolean removed;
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
    public float stepHeight;
    public boolean noClip;
    public float pushSpeedReduction;
    protected Random random;
    public int ticks;
    public int safeOnFireTime;
    private int onFireTimer;
    protected boolean inWater;
    public int invulnerableTimer;
    protected boolean firstTick;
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
    protected BlockPos lastPortalPos;
    protected Vec3d lastPortalOffset;
    protected Direction lastPortalFacing;
    private boolean invulnerable;
    protected UUID uuid;
    private final CommandResults commandResults;

    public int getNetworkId() {
        return this.networkId;
    }

    public void setNetworkId(int var1) {
        this.networkId = var1;
    }

    public void discard() {
        this.remove();
    }

    public Entity(World var1) {
        this.networkId = nextNetworkId++;
        this.viewDistanceScaling = 1.0;
        this.shape = INITIAL_SHAPE;
        this.width = 0.6F;
        this.height = 1.8F;
        this.blocksWalkedOn = 1;
        this.random = new Random();
        this.safeOnFireTime = 1;
        this.firstTick = true;
        this.uuid = MathHelper.nextUuid(this.random);
        this.commandResults = new CommandResults();
        this.world = var1;
        this.setPosition(0.0, 0.0, 0.0);
        if (var1 != null) {
            this.dimension = var1.dimension.getId();
        }

        this.syncedData = new SyncedData(this);
        this.syncedData.register(0, (byte)0);
        this.syncedData.register(1, (short)300);
        this.syncedData.register(3, (byte)0);
        this.syncedData.register(2, "");
        this.syncedData.register(4, (byte)0);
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
            while (this.y > 0.0 && this.y < 256.0) {
                this.setPosition(this.x, this.y, this.z);
                if (this.world.getCollisions(this, this.getShape()).isEmpty()) {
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
            this.setShape(
                new Box(
                    this.getShape().minX,
                    this.getShape().minY,
                    this.getShape().minZ,
                    this.getShape().minX + this.width,
                    this.getShape().minY + this.height,
                    this.getShape().minZ + this.width
                )
            );
            if (this.width > var3 && !this.firstTick && !this.world.isClient) {
                this.move(var3 - this.width, 0.0, var3 - this.width);
            }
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
        this.setShape(new Box(var1 - var7, var3, var5 - var7, var1 + var7, var3 + var8, var5 + var7));
    }

    @Environment(EnvType.CLIENT)
    public void updateLocalPlayerCamera(float var1, float var2) {
        float var3 = this.pitch;
        float var4 = this.yaw;
        this.yaw = (float)(this.yaw + var1 * 0.15);
        this.pitch = (float)(this.pitch - var2 * 0.15);
        this.pitch = MathHelper.clamp(this.pitch, -90.0F, 90.0F);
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
        if (!this.world.isClient && this.world instanceof ServerWorld) {
            this.world.profiler.push("portal");
            MinecraftServer var1 = ((ServerWorld)this.world).getServer();
            int var2 = this.getMaxNetherPortalTime();
            if (this.inPortal) {
                if (var1.isNetherAllowed()) {
                    if (this.vehicle == null && this.portalTime++ >= var2) {
                        this.portalTime = var2;
                        this.portalCooldown = this.getPortalCooldown();
                        byte var3;
                        if (this.world.dimension.getId() == -1) {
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

        this.tickSprintingEffect();
        this.checkWaterCollisions();
        if (this.world.isClient) {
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

        if (!this.world.isClient) {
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
        Box var7 = this.getShape().moved(var1, var3, var5);
        return this.doesNotCollide(var7);
    }

    private boolean doesNotCollide(Box var1) {
        return this.world.getCollisions(this, var1).isEmpty() && !this.world.containsLiquid(var1);
    }

    public void move(double var1, double var3, double var5) {
        if (this.noClip) {
            this.setShape(this.getShape().moved(var1, var3, var5));
            this.setPositionFromShape();
        } else {
            this.world.profiler.push("move");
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
            boolean var19 = this.onGround && this.isSneaking() && this instanceof PlayerEntity;
            if (var19) {
                double var20 = 0.05;

                while (var1 != 0.0 && this.world.getCollisions(this, this.getShape().moved(var1, -1.0, 0.0)).isEmpty()) {
                    if (var1 < var20 && var1 >= -var20) {
                        var1 = 0.0;
                    } else if (var1 > 0.0) {
                        var1 -= var20;
                    } else {
                        var1 += var20;
                    }

                    var13 = var1;
                }

                for (; var5 != 0.0 && this.world.getCollisions(this, this.getShape().moved(0.0, -1.0, var5)).isEmpty(); var17 = var5) {
                    if (var5 < var20 && var5 >= -var20) {
                        var5 = 0.0;
                    } else if (var5 > 0.0) {
                        var5 -= var20;
                    } else {
                        var5 += var20;
                    }
                }

                for (; var1 != 0.0 && var5 != 0.0 && this.world.getCollisions(this, this.getShape().moved(var1, -1.0, var5)).isEmpty(); var17 = var5) {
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

            List var56 = this.world.getCollisions(this, this.getShape().expanded(var1, var3, var5));
            Box var21 = this.getShape();

            for (Box var23 : var56) {
                var3 = var23.intersectY(this.getShape(), var3);
            }

            this.setShape(this.getShape().moved(0.0, var3, 0.0));
            boolean var57 = this.onGround || var15 != var3 && var15 < 0.0;

            for (Box var24 : var56) {
                var1 = var24.intersectX(this.getShape(), var1);
            }

            this.setShape(this.getShape().moved(var1, 0.0, 0.0));

            for (Box var62 : var56) {
                var5 = var62.intersectZ(this.getShape(), var5);
            }

            this.setShape(this.getShape().moved(0.0, 0.0, var5));
            if (this.stepHeight > 0.0F && var57 && (var13 != var1 || var17 != var5)) {
                double var60 = var1;
                double var25 = var3;
                double var27 = var5;
                Box var29 = this.getShape();
                this.setShape(var21);
                var1 = var13;
                var3 = this.stepHeight;
                var5 = var17;
                List var30 = this.world.getCollisions(this, this.getShape().expanded(var1, var3, var5));
                Box var31 = this.getShape();
                Box var32 = var31.expanded(var1, 0.0, var5);
                double var33 = var3;

                for (Box var36 : var30) {
                    var33 = var36.intersectY(var32, var33);
                }

                var31 = var31.moved(0.0, var33, 0.0);
                double var75 = var1;

                for (Box var38 : var30) {
                    var75 = var38.intersectX(var31, var75);
                }

                var31 = var31.moved(var75, 0.0, 0.0);
                double var76 = var5;

                for (Box var40 : var30) {
                    var76 = var40.intersectZ(var31, var76);
                }

                var31 = var31.moved(0.0, 0.0, var76);
                Box var77 = this.getShape();
                double var81 = var3;

                for (Box var43 : var30) {
                    var81 = var43.intersectY(var77, var81);
                }

                var77 = var77.moved(0.0, var81, 0.0);
                double var82 = var1;

                for (Box var45 : var30) {
                    var82 = var45.intersectX(var77, var82);
                }

                var77 = var77.moved(var82, 0.0, 0.0);
                double var83 = var5;

                for (Box var47 : var30) {
                    var83 = var47.intersectZ(var77, var83);
                }

                var77 = var77.moved(0.0, 0.0, var83);
                double var84 = var75 * var75 + var76 * var76;
                double var48 = var82 * var82 + var83 * var83;
                if (var84 > var48) {
                    var1 = var75;
                    var5 = var76;
                    var3 = -var33;
                    this.setShape(var31);
                } else {
                    var1 = var82;
                    var5 = var83;
                    var3 = -var81;
                    this.setShape(var77);
                }

                for (Box var51 : var30) {
                    var3 = var51.intersectY(this.getShape(), var3);
                }

                this.setShape(this.getShape().moved(0.0, var3, 0.0));
                if (var60 * var60 + var27 * var27 >= var1 * var1 + var5 * var5) {
                    var1 = var60;
                    var3 = var25;
                    var5 = var27;
                    this.setShape(var29);
                }
            }

            this.world.profiler.pop();
            this.world.profiler.push("rest");
            this.setPositionFromShape();
            this.collidingHorizontally = var13 != var1 || var17 != var5;
            this.collidingVertically = var15 != var3;
            this.onGround = this.collidingVertically && var15 < 0.0;
            this.colliding = this.collidingHorizontally || this.collidingVertically;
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

            this.checkFallDamage(var3, this.onGround, var65, var26);
            if (var13 != var1) {
                this.velocityX = 0.0;
            }

            if (var17 != var5) {
                this.velocityZ = 0.0;
            }

            if (var15 != var3) {
                var65.beforeCollision(this.world, this);
            }

            if (this.makesSteps() && !var19 && this.vehicle == null) {
                double var66 = this.x - var7;
                double var69 = this.y - var9;
                double var74 = this.z - var11;
                if (var65 != Blocks.LADDER) {
                    var69 = 0.0;
                }

                if (var65 != null && this.onGround) {
                    var65.onSteppedOn(this.world, var26, this);
                }

                this.walkDistance = (float)(this.walkDistance + MathHelper.sqrt(var66 * var66 + var74 * var74) * 0.6);
                this.distanceMoved = (float)(this.distanceMoved + MathHelper.sqrt(var66 * var66 + var69 * var69 + var74 * var74) * 0.6);
                if (this.distanceMoved > this.blocksWalkedOn && var65.getMaterial() != Material.AIR) {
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

                    this.playStepSound(var26, var65);
                }
            }

            try {
                this.checkBlockCollisions();
            } catch (Throwable var52) {
                CrashReport var68 = CrashReport.of(var52, "Checking entity block collision");
                CrashReportCategory var70 = var68.addCategory("Entity being checked for collision");
                this.populateCrashReport(var70);
                throw new CrashException(var68);
            }

            boolean var67 = this.isInWaterOrRain();
            if (this.world.containsFireSource(this.getShape().contract(0.001, 0.001, 0.001))) {
                this.takeFireDamage(1);
                if (!var67) {
                    this.onFireTimer++;
                    if (this.onFireTimer == 0) {
                        this.setOnFireFor(8);
                    }
                }
            } else if (this.onFireTimer <= 0) {
                this.onFireTimer = -this.safeOnFireTime;
            }

            if (var67 && this.onFireTimer > 0) {
                this.playSound("random.fizz", 0.7F, 1.6F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                this.onFireTimer = -this.safeOnFireTime;
            }

            this.world.profiler.pop();
        }
    }

    private void setPositionFromShape() {
        this.x = (this.getShape().minX + this.getShape().maxX) / 2.0;
        this.y = this.getShape().minY;
        this.z = (this.getShape().minZ + this.getShape().maxZ) / 2.0;
    }

    protected String getSwimSound() {
        return "game.neutral.swim";
    }

    protected void checkBlockCollisions() {
        BlockPos var1 = new BlockPos(this.getShape().minX + 0.001, this.getShape().minY + 0.001, this.getShape().minZ + 0.001);
        BlockPos var2 = new BlockPos(this.getShape().maxX - 0.001, this.getShape().maxY - 0.001, this.getShape().maxZ - 0.001);
        if (this.world.isAreaLoaded(var1, var2)) {
            for (int var3 = var1.getX(); var3 <= var2.getX(); var3++) {
                for (int var4 = var1.getY(); var4 <= var2.getY(); var4++) {
                    for (int var5 = var1.getZ(); var5 <= var2.getZ(); var5++) {
                        BlockPos var6 = new BlockPos(var3, var4, var5);
                        BlockState var7 = this.world.getBlockState(var6);

                        try {
                            var7.getBlock().onEntityCollision(this.world, var6, var7, this);
                        } catch (Throwable var11) {
                            CrashReport var9 = CrashReport.of(var11, "Colliding entity with block");
                            CrashReportCategory var10 = var9.addCategory("Block being collided with");
                            CrashReportCategory.addBlockDetails(var10, var6, var7);
                            throw new CrashException(var9);
                        }
                    }
                }
            }
        }
    }

    protected void playStepSound(BlockPos var1, Block var2) {
        Block__Sounds var3 = var2.sounds;
        if (this.world.getBlockState(var1.up()).getBlock() == Blocks.SNOW_LAYER) {
            var3 = Blocks.SNOW_LAYER.sounds;
            this.playSound(var3.getStepping(), var3.getVolume() * 0.15F, var3.getPitch());
        } else if (!var2.getMaterial().isLiquid()) {
            this.playSound(var3.getStepping(), var3.getVolume() * 0.15F, var3.getPitch());
        }
    }

    public void playSound(String var1, float var2, float var3) {
        if (!this.isSilent()) {
            this.world.playSound(this, var1, var2, var3);
        }
    }

    public boolean isSilent() {
        return this.syncedData.getByte(4) == 1;
    }

    public void setSilent(boolean var1) {
        this.syncedData.update(4, Byte.valueOf((byte)(var1 ? 1 : 0)));
    }

    protected boolean makesSteps() {
        return true;
    }

    protected void checkFallDamage(double var1, boolean var3, Block var4, BlockPos var5) {
        if (var3) {
            if (this.fallDistance > 0.0F) {
                if (var4 != null) {
                    var4.onFallenOn(this.world, var5, this, this.fallDistance);
                } else {
                    this.takeFallDamage(this.fallDistance, 1.0F);
                }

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

    public void takeFallDamage(float var1, float var2) {
        if (this.rider != null) {
            this.rider.takeFallDamage(var1, var2);
        }
    }

    public boolean isInWaterOrRain() {
        return this.inWater
            || this.world.isRaining(new BlockPos(this.x, this.y, this.z))
            || this.world.isRaining(new BlockPos(this.x, this.y + this.height, this.z));
    }

    public boolean isInWater() {
        return this.inWater;
    }

    public boolean checkWaterCollisions() {
        if (this.world.applyLiquidDrag(this.getShape().grown(0.0, -0.4F, 0.0).contract(0.001, 0.001, 0.001), Material.WATER, this)) {
            if (!this.inWater && !this.firstTick) {
                this.doSplashEffect();
            }

            this.fallDistance = 0.0F;
            this.inWater = true;
            this.onFireTimer = 0;
        } else {
            this.inWater = false;
        }

        return this.inWater;
    }

    protected void doSplashEffect() {
        float var1 = MathHelper.sqrt(this.velocityX * this.velocityX * 0.2F + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ * 0.2F) * 0.2F;
        if (var1 > 1.0F) {
            var1 = 1.0F;
        }

        this.playSound(this.getSplashSound(), var1, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
        float var2 = MathHelper.floor(this.getShape().minY);

        for (int var3 = 0; var3 < 1.0F + this.width * 20.0F; var3++) {
            float var4 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width;
            float var5 = (this.random.nextFloat() * 2.0F - 1.0F) * this.width;
            this.world
                .addParticle(
                    ParticleType.WATER_BUBBLE,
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
            this.world.addParticle(ParticleType.WATER_SPLASH, this.x + var7, var2 + 1.0F, this.z + var8, this.velocityX, this.velocityY, this.velocityZ);
        }
    }

    public void tickSprintingEffect() {
        if (this.isSprinting() && !this.isInWater()) {
            this.doSprintingEffect();
        }
    }

    protected void doSprintingEffect() {
        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.y - 0.2F);
        int var3 = MathHelper.floor(this.z);
        BlockPos var4 = new BlockPos(var1, var2, var3);
        BlockState var5 = this.world.getBlockState(var4);
        Block var6 = var5.getBlock();
        if (var6.getRenderType() != -1) {
            this.world
                .addParticle(
                    ParticleType.BLOCK_CRACK,
                    this.x + (this.random.nextFloat() - 0.5) * this.width,
                    this.getShape().minY + 0.1,
                    this.z + (this.random.nextFloat() - 0.5) * this.width,
                    -this.velocityX * 4.0,
                    1.5,
                    -this.velocityZ * 4.0,
                    Block.serialize(var5)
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
            float var7 = LiquidBlock.getHeightLoss(var5.getBlock().getMetadataFromState(var5)) - 0.11111111F;
            float var8 = var4.getY() + 1 - var7;
            boolean var9 = var2 < var8;
            return !var9 && this instanceof PlayerEntity ? false : var9;
        } else {
            return false;
        }
    }

    public boolean isInLava() {
        return this.world.containsMaterial(this.getShape().grown(-0.1F, -0.4F, -0.1F), Material.LAVA);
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
        BlockPos var2 = new BlockPos(this.x, 0.0, this.z);
        if (this.world.isChunkLoaded(var2)) {
            double var3 = (this.getShape().maxY - this.getShape().minY) * 0.66;
            int var5 = MathHelper.floor(this.y + var3);
            return this.world.getBrightness(var2.up(var5));
        } else {
            return 0.0F;
        }
    }

    @Environment(EnvType.CLIENT)
    public int getLightLevel(float var1) {
        BlockPos var2 = new BlockPos(this.x, 0.0, this.z);
        if (this.world.isChunkLoaded(var2)) {
            double var3 = (this.getShape().maxY - this.getShape().minY) * 0.66;
            int var5 = MathHelper.floor(this.y + var3);
            return this.world.getLightColor(var2.up(var5), 0);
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

    public void refreshPositionAndAngles(BlockPos var1, float var2, float var3) {
        this.setPositionAndAngles(var1.getX() + 0.5, var1.getY(), var1.getZ() + 0.5, var2, var3);
    }

    public void setPositionAndAngles(double var1, double var3, double var5, float var7, float var8) {
        this.prevX = this.lastX = this.x = var1;
        this.prevY = this.lastY = this.y = var3;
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

    public double getSquaredDistanceTo(BlockPos var1) {
        return var1.squaredDistanceTo(this.x, this.y, this.z);
    }

    public double getSquaredDistanceToCenter(BlockPos var1) {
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

    public void push(Entity var1) {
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

    protected void markDamaged() {
        this.damaged = true;
    }

    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
            return false;
        }

        this.markDamaged();
        return false;
    }

    public Vec3d getRotationVec(float var1) {
        if (var1 == 1.0F) {
            return this.getRotationVector(this.pitch, this.yaw);
        }

        float var2 = this.lastPitch + (this.pitch - this.lastPitch) * var1;
        float var3 = this.lastYaw + (this.yaw - this.lastYaw) * var1;
        return this.getRotationVector(var2, var3);
    }

    protected final Vec3d getRotationVector(float var1, float var2) {
        float var3 = MathHelper.cos(-var2 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var4 = MathHelper.sin(-var2 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var5 = -MathHelper.cos(-var1 * (float) (Math.PI / 180.0));
        float var6 = MathHelper.sin(-var1 * (float) (Math.PI / 180.0));
        return new Vec3d(var4 * var5, var6, var3 * var5);
    }

    public boolean hasCollision() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public Vec3d getEyePosition(float var1) {
        if (var1 == 1.0F) {
            return new Vec3d(this.x, this.y + this.getEyeHeight(), this.z);
        }

        double var2 = this.lastX + (this.x - this.lastX) * var1;
        double var4 = this.lastY + (this.y - this.lastY) * var1 + this.getEyeHeight();
        double var6 = this.lastZ + (this.z - this.lastZ) * var1;
        return new Vec3d(var2, var4, var6);
    }

    @Environment(EnvType.CLIENT)
    public HitResult rayTrace(double var1, float var3) {
        Vec3d var4 = this.getEyePosition(var3);
        Vec3d var5 = this.getRotationVec(var3);
        Vec3d var6 = var4.add(var5.x * var1, var5.y * var1, var5.z * var1);
        return this.world.rayTrace(var4, var6, false, false, true);
    }

    public boolean isPushable() {
        return false;
    }

    public void takeKillScore(Entity var1, int var2) {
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
        double var3 = this.getShape().getAverageSideLength();
        if (Double.isNaN(var3)) {
            var3 = 1.0;
        }

        var3 *= 64.0 * this.viewDistanceScaling;
        return var1 < var3 * var3;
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
            var1.put("Pos", this.toNbtList(this.x, this.y, this.z));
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
            if (this.getCustomName() != null && this.getCustomName().length() > 0) {
                var1.putString("CustomName", this.getCustomName());
                var1.putBoolean("CustomNameVisible", this.isCustomNameVisible());
            }

            this.commandResults.writeNbt(var1);
            if (this.isSilent()) {
                var1.putBoolean("Silent", this.isSilent());
            }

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
            this.setHeadYaw(this.yaw);
            this.setBodyYaw(this.yaw);
            this.fallDistance = var1.getFloat("FallDistance");
            this.onFireTimer = var1.getShort("Fire");
            this.setBreath(var1.getShort("Air"));
            this.onGround = var1.getBoolean("OnGround");
            this.dimension = var1.getInt("Dimension");
            this.invulnerable = var1.getBoolean("Invulnerable");
            this.portalCooldown = var1.getInt("PortalCooldown");
            if (var1.contains("UUIDMost", 4) && var1.contains("UUIDLeast", 4)) {
                this.uuid = new UUID(var1.getLong("UUIDMost"), var1.getLong("UUIDLeast"));
            } else if (var1.contains("UUID", 8)) {
                this.uuid = UUID.fromString(var1.getString("UUID"));
            }

            this.setPosition(this.x, this.y, this.z);
            this.setRotation(this.yaw, this.pitch);
            if (var1.contains("CustomName", 8) && var1.getString("CustomName").length() > 0) {
                this.setCustomName(var1.getString("CustomName"));
            }

            this.setCustomNameVisible(var1.getBoolean("CustomNameVisible"));
            this.commandResults.readNbt(var1);
            this.setSilent(var1.getBoolean("Silent"));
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

    public ItemEntity dropItem(Item var1, int var2) {
        return this.dropItem(var1, var2, 0.0F);
    }

    public ItemEntity dropItem(Item var1, int var2, float var3) {
        return this.dropItem(new ItemStack(var1, var2, 0), var3);
    }

    public ItemEntity dropItem(ItemStack var1, float var2) {
        if (var1.size != 0 && var1.getItem() != null) {
            ItemEntity var3 = new ItemEntity(this.world, this.x, this.y + var2, this.z, var1);
            var3.setDefaultPickUpDelay();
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
        if (this.noClip) {
            return false;
        }

        for (int var1 = 0; var1 < 8; var1++) {
            double var2 = this.x + ((var1 >> 0) % 2 - 0.5F) * this.width * 0.8F;
            double var4 = this.y + ((var1 >> 1) % 2 - 0.5F) * 0.1F;
            double var6 = this.z + ((var1 >> 2) % 2 - 0.5F) * this.width * 0.8F;
            if (this.world.getBlockState(new BlockPos(var2, var4 + this.getEyeHeight(), var6)).getBlock().isViewBlocking()) {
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
        return 0.0;
    }

    public double getMountHeight() {
        return this.height * 0.75;
    }

    public void startRiding(Entity var1) {
        this.ridingEntityPitchDelta = 0.0;
        this.ridingEntityYawDelta = 0.0;
        if (var1 == null) {
            if (this.vehicle != null) {
                this.setPositionAndAngles(this.vehicle.x, this.vehicle.getShape().minY + this.vehicle.height, this.vehicle.z, this.yaw, this.pitch);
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

    public float getPickRadius() {
        return 0.1F;
    }

    @Environment(EnvType.CLIENT)
    public void lerpPositionAndAngles(double var1, double var3, double var5, float var7, float var8, int var9, boolean var10) {
        this.setPosition(var1, var3, var5);
        this.setRotation(var7, var8);
        List var11 = this.world.getCollisions(this, this.getShape().contract(0.03125, 0.0, 0.03125));
        if (!var11.isEmpty()) {
            double var12 = 0.0;

            for (Box var15 : var11) {
                if (var15.maxY > var12) {
                    var12 = var15.maxY;
                }
            }

            var3 += var12 - this.getShape().minY;
            this.setPosition(var1, var3, var5);
        }
    }

    public Vec3d getLookVector() {
        return null;
    }

    public void onPortalCollision(BlockPos var1) {
        if (this.portalCooldown > 0) {
            this.portalCooldown = this.getPortalCooldown();
        } else {
            if (!this.world.isClient && !var1.equals(this.lastPortalPos)) {
                this.lastPortalPos = var1;
                BlockPattern__Match var2 = Blocks.NETHER_PORTAL.findPortalShape(this.world, var1);
                double var3 = var2.getForward().getAxis() == Direction__Axis.X ? var2.getTopLeftFront().getZ() : var2.getTopLeftFront().getX();
                double var5 = var2.getForward().getAxis() == Direction__Axis.X ? this.z : this.x;
                var5 = Math.abs(
                    MathHelper.inverseLerp(
                        var5 - (var2.getForward().clockwiseY().getAxisDirection() == Direction__AxisDirection.NEGATIVE ? 1 : 0), var3, var3 - var2.getWidth()
                    )
                );
                double var7 = MathHelper.inverseLerp(this.y - 1.0, var2.getTopLeftFront().getY(), var2.getTopLeftFront().getY() - var2.getHeight());
                this.lastPortalOffset = new Vec3d(var5, var7, 0.0);
                this.lastPortalFacing = var2.getForward();
            }

            this.inPortal = true;
        }
    }

    public int getPortalCooldown() {
        return 300;
    }

    public ItemStack[] getEquipment() {
        return null;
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

    public void setEquipment(int var1, ItemStack var2) {
    }

    public boolean isOnFire() {
        boolean var1 = this.world != null && this.world.isClient;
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

    @Environment(EnvType.CLIENT)
    public boolean isInvisibleTo(PlayerEntity var1) {
        return var1.isSpectator() ? false : this.isInvisible();
    }

    public void setInvisible(boolean var1) {
        this.setFlag(5, var1);
    }

    public void setUsingItem(boolean var1) {
        this.setFlag(4, var1);
    }

    @Environment(EnvType.CLIENT)
    public boolean isUsingItem() {
        return this.getFlag(4);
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
        this.takeDamage(DamageSource.LIGHTNING_BOLT, 5.0F);
        this.onFireTimer++;
        if (this.onFireTimer == 0) {
            this.setOnFireFor(8);
        }
    }

    public void onKill(LivingEntity var1) {
    }

    protected boolean pushAwayFrom(double var1, double var3, double var5) {
        BlockPos var7 = new BlockPos(var1, var3, var5);
        double var8 = var1 - var7.getX();
        double var10 = var3 - var7.getY();
        double var12 = var5 - var7.getZ();
        List var14 = this.world.getBlockCollisions(this.getShape());
        if (var14.isEmpty() && !this.world.isFullCube(var7)) {
            return false;
        }

        byte var15 = 3;
        double var16 = 9999.0;
        if (!this.world.isFullCube(var7.west()) && var8 < var16) {
            var16 = var8;
            var15 = 0;
        }

        if (!this.world.isFullCube(var7.east()) && 1.0 - var8 < var16) {
            var16 = 1.0 - var8;
            var15 = 1;
        }

        if (!this.world.isFullCube(var7.up()) && 1.0 - var10 < var16) {
            var16 = 1.0 - var10;
            var15 = 3;
        }

        if (!this.world.isFullCube(var7.north()) && var12 < var16) {
            var16 = var12;
            var15 = 4;
        }

        if (!this.world.isFullCube(var7.south()) && 1.0 - var12 < var16) {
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

    public void onCobwebCollision() {
        this.inCobweb = true;
        this.fallDistance = 0.0F;
    }

    @Override
    public String getName() {
        if (this.hasCustomName()) {
            return this.getCustomName();
        }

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

    public void setHeadYaw(float var1) {
    }

    public void setBodyYaw(float var1) {
    }

    public boolean canBePunched() {
        return true;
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

    public boolean isInvulnerable(DamageSource var1) {
        return this.invulnerable && var1 != DamageSource.OUT_OF_WORLD && !var1.isCreativePlayer();
    }

    public void copyPositionAndRotationFrom(Entity var1) {
        this.setPositionAndAngles(var1.x, var1.y, var1.z, var1.yaw, var1.pitch);
    }

    public void copyNbtFrom(Entity var1) {
        NbtCompound var2 = new NbtCompound();
        var1.writeNbtWithoutId(var2);
        this.readNbt(var2);
        this.portalCooldown = var1.portalCooldown;
        this.lastPortalPos = var1.lastPortalPos;
        this.lastPortalOffset = var1.lastPortalOffset;
        this.lastPortalFacing = var1.lastPortalFacing;
    }

    public void changeDimension(int var1) {
        if (!this.world.isClient && !this.removed) {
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
                var6.copyNbtFrom(this);
                if (var3 == 1 && var1 == 1) {
                    BlockPos var7 = this.world.getSurfaceHeight(var5.getSpawnPoint());
                    var6.refreshPositionAndAngles(var7, var6.yaw, var6.pitch);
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

    public float getBlastResistance(Explosion var1, World var2, BlockPos var3, BlockState var4) {
        return var4.getBlock().getBlastResistance(this);
    }

    public boolean canExplodeBlock(Explosion var1, World var2, BlockPos var3, BlockState var4, float var5) {
        return true;
    }

    public int getSafeFallDistance() {
        return 3;
    }

    public Vec3d getLastPortalOffset() {
        return this.lastPortalOffset;
    }

    public Direction getLastPortalFacing() {
        return this.lastPortalFacing;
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
        var1.add("Entity's Rider", new Entity__11464474(this));
        var1.add("Entity's Vehicle", new Entity__60358241(this));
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

    @Override
    public Text getDisplayName() {
        LiteralText var1 = new LiteralText(this.getName());
        var1.getStyle().setHoverEvent(this.getHoverEvent());
        var1.getStyle().setInsertion(this.getUuid().toString());
        return var1;
    }

    public void setCustomName(String var1) {
        this.syncedData.update(2, var1);
    }

    public String getCustomName() {
        return this.syncedData.getString(2);
    }

    public boolean hasCustomName() {
        return this.syncedData.getString(2).length() > 0;
    }

    public void setCustomNameVisible(boolean var1) {
        this.syncedData.update(3, Byte.valueOf((byte)(var1 ? 1 : 0)));
    }

    public boolean isCustomNameVisible() {
        return this.syncedData.getByte(3) == 1;
    }

    public void teleport(double var1, double var3, double var5) {
        this.setPositionAndAngles(var1, var3, var5, this.yaw, this.pitch);
    }

    public void onDataValueChanged(int var1) {
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldShowNameTag() {
        return this.isCustomNameVisible();
    }

    public Direction getHorizontalFacing() {
        return Direction.byIdHorizontal(MathHelper.floor(this.yaw * 4.0F / 360.0F + 0.5) & 3);
    }

    protected HoverEvent getHoverEvent() {
        NbtCompound var1 = new NbtCompound();
        String var2 = Entities.getKey(this);
        var1.putString("id", this.getUuid().toString());
        if (var2 != null) {
            var1.putString("type", var2);
        }

        var1.putString("name", this.getName());
        return new HoverEvent(HoverEvent__Action.SHOW_ENTITY, new LiteralText(var1.toString()));
    }

    public boolean broadcastTo(ServerPlayerEntity var1) {
        return true;
    }

    public Box getShape() {
        return this.shape;
    }

    public void setShape(Box var1) {
        this.shape = var1;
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

    public boolean replaceItem(int var1, ItemStack var2) {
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
    public BlockPos getCommandSourceBlockPos() {
        return new BlockPos(this.x, this.y + 0.5, this.z);
    }

    @Override
    public Vec3d getCommandSourcePos() {
        return new Vec3d(this.x, this.y, this.z);
    }

    @Override
    public World getCommandSourceWorld() {
        return this.world;
    }

    @Override
    public Entity asEntity() {
        return this;
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        return false;
    }

    @Override
    public void addResult(CommandResults__Type var1, int var2) {
        this.commandResults.add(this, var1, var2);
    }

    public CommandResults getCommandResults() {
        return this.commandResults;
    }

    public void copyCommandResults(Entity var1) {
        this.commandResults.copy(var1.getCommandResults());
    }

    public NbtCompound getSyncedNbt() {
        return null;
    }

    @Environment(EnvType.CLIENT)
    public void syncNbt(NbtCompound var1) {
    }

    public boolean interactAt(PlayerEntity var1, Vec3d var2) {
        return false;
    }

    public boolean isImmuneToExplosions() {
        return false;
    }

    protected void damageEntity(LivingEntity var1, Entity var2) {
        if (var2 instanceof LivingEntity) {
            EnchantmentHelper.applyProtectionWildcard((LivingEntity)var2, var1);
        }

        EnchantmentHelper.applyDamageWildcard(var1, var2);
    }
}

