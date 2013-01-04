package net.minecraft.entity.vehicle;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.IronGolemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class MinecartEntity extends Entity implements Inventory {
    private ItemStack[] inventory = new ItemStack[36];
    private int fuel = 0;
    private boolean flipped = false;
    public int type;
    public double pushX;
    public double pushZ;
    private final Tickable sound;
    private boolean dropContents = true;
    private static final int[][][] ADJACENT_RAIL_POSITIONS_BY_SHAPE = new int[][][]{
        {{0, 0, -1}, {0, 0, 1}},
        {{-1, 0, 0}, {1, 0, 0}},
        {{-1, -1, 0}, {1, 0, 0}},
        {{-1, 0, 0}, {1, -1, 0}},
        {{0, 0, -1}, {0, -1, 1}},
        {{0, -1, -1}, {0, 0, 1}},
        {{0, 0, 1}, {1, 0, 0}},
        {{0, 0, 1}, {-1, 0, 0}},
        {{0, 0, -1}, {-1, 0, 0}},
        {{0, 0, -1}, {1, 0, 0}}
    };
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

    public MinecartEntity(World var1) {
        super(var1);
        this.blocksBuilding = true;
        this.setSize(0.98F, 0.7F);
        this.eyeHeight = this.height / 2.0F;
        this.sound = var1 != null ? var1.createSoundInstance(this) : null;
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(16, new Byte((byte)0));
        this.syncedData.register(17, new Integer(0));
        this.syncedData.register(18, new Integer(1));
        this.syncedData.register(19, new Integer(0));
    }

    @Override
    public Box getCollisionAgainstShape(Entity var1) {
        return var1.isPushable() ? var1.shape : null;
    }

    @Override
    public Box getCollisionShape() {
        return null;
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    public MinecartEntity(World var1, double var2, double var4, double var6, int var8) {
        this(var1);
        this.setPosition(var2, var4 + this.eyeHeight, var6);
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.lastX = var2;
        this.lastY = var4;
        this.lastZ = var6;
        this.type = var8;
    }

    @Override
    public double getMountHeight() {
        return this.height * 0.0 - 0.3F;
    }

    @Override
    public boolean takeDamage(DamageSource var1, int var2) {
        if (this.world.isMultiplayer || this.removed) {
            return true;
        }

        if (this.isInvulnerable()) {
            return false;
        }

        this.setDamagedSwingDirection(-this.getDamagedSwingDirection());
        this.setDamagedTimer(10);
        this.markDamaged();
        this.setDamage(this.getDamage() + var2 * 10);
        if (var1.getAttacker() instanceof PlayerEntity && ((PlayerEntity)var1.getAttacker()).abilities.creativeMode) {
            this.setDamage(100);
        }

        if (this.getDamage() > 40) {
            if (this.rider != null) {
                this.rider.startRiding(this);
            }

            this.remove();
            this.dropItem(Item.MINECART.id, 1, 0.0F);
            if (this.type == 1) {
                MinecartEntity var3 = this;

                for (int var4 = 0; var4 < var3.getSize(); var4++) {
                    ItemStack var5 = var3.getItem(var4);
                    if (var5 != null) {
                        float var6 = this.random.nextFloat() * 0.8F + 0.1F;
                        float var7 = this.random.nextFloat() * 0.8F + 0.1F;
                        float var8 = this.random.nextFloat() * 0.8F + 0.1F;

                        while (var5.size > 0) {
                            int var9 = this.random.nextInt(21) + 10;
                            if (var9 > var5.size) {
                                var9 = var5.size;
                            }

                            var5.size -= var9;
                            ItemEntity var10 = new ItemEntity(
                                this.world, this.x + var6, this.y + var7, this.z + var8, new ItemStack(var5.id, var9, var5.getMetadata())
                            );
                            float var11 = 0.05F;
                            var10.velocityX = (float)this.random.nextGaussian() * var11;
                            var10.velocityY = (float)this.random.nextGaussian() * var11 + 0.2F;
                            var10.velocityZ = (float)this.random.nextGaussian() * var11;
                            this.world.addEntity(var10);
                        }
                    }
                }

                this.dropItem(Block.CHEST.id, 1, 0.0F);
            } else if (this.type == 2) {
                this.dropItem(Block.FURNACE.id, 1, 0.0F);
            }
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void animateDamage() {
        this.setDamagedSwingDirection(-this.getDamagedSwingDirection());
        this.setDamagedTimer(10);
        this.setDamage(this.getDamage() + this.getDamage() * 10);
    }

    @Override
    public boolean hasCollision() {
        return !this.removed;
    }

    @Override
    public void remove() {
        if (this.dropContents) {
            for (int var1 = 0; var1 < this.getSize(); var1++) {
                ItemStack var2 = this.getItem(var1);
                if (var2 != null) {
                    float var3 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var4 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var5 = this.random.nextFloat() * 0.8F + 0.1F;

                    while (var2.size > 0) {
                        int var6 = this.random.nextInt(21) + 10;
                        if (var6 > var2.size) {
                            var6 = var2.size;
                        }

                        var2.size -= var6;
                        ItemEntity var7 = new ItemEntity(
                            this.world, this.x + var3, this.y + var4, this.z + var5, new ItemStack(var2.id, var6, var2.getMetadata())
                        );
                        if (var2.hasNbt()) {
                            var7.getItem().setNbt((NbtCompound)var2.getNbt().copy());
                        }

                        float var8 = 0.05F;
                        var7.velocityX = (float)this.random.nextGaussian() * var8;
                        var7.velocityY = (float)this.random.nextGaussian() * var8 + 0.2F;
                        var7.velocityZ = (float)this.random.nextGaussian() * var8;
                        this.world.addEntity(var7);
                    }
                }
            }
        }

        super.remove();
        if (this.sound != null) {
            this.sound.tick();
        }
    }

    @Override
    public void changeDimension(int var1) {
        this.dropContents = false;
        super.changeDimension(var1);
    }

    @Override
    public void tick() {
        if (this.sound != null) {
            this.sound.tick();
        }

        if (this.getDamagedTimer() > 0) {
            this.setDamagedTimer(this.getDamagedTimer() - 1);
        }

        if (this.getDamage() > 0) {
            this.setDamage(this.getDamage() - 1);
        }

        if (this.y < -64.0) {
            this.voidTick();
        }

        if (this.hasFuel() && this.random.nextInt(4) == 0) {
            this.world.addParticle("largesmoke", this.x, this.y + 0.8, this.z, 0.0, 0.0, 0.0);
        }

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

        if (this.world.isMultiplayer) {
            if (this.lerpSteps > 0) {
                double var46 = this.x + (this.lerpX - this.x) / this.lerpSteps;
                double var49 = this.y + (this.lerpY - this.y) / this.lerpSteps;
                double var5 = this.z + (this.lerpZ - this.z) / this.lerpSteps;
                double var7 = MathHelper.wrapDegrees(this.lerpYaw - this.yaw);
                this.yaw = (float)(this.yaw + var7 / this.lerpSteps);
                this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
                this.lerpSteps--;
                this.setPosition(var46, var49, var5);
                this.setRotation(this.yaw, this.pitch);
            } else {
                this.setPosition(this.x, this.y, this.z);
                this.setRotation(this.yaw, this.pitch);
            }
        } else {
            this.lastX = this.x;
            this.lastY = this.y;
            this.lastZ = this.z;
            this.velocityY -= 0.04F;
            int var45 = MathHelper.floor(this.x);
            int var47 = MathHelper.floor(this.y);
            int var48 = MathHelper.floor(this.z);
            if (AbstractRailBlock.isRail(this.world, var45, var47 - 1, var48)) {
                var47--;
            }

            double var4 = 0.4;
            double var6 = 0.0078125;
            int var8 = this.world.getBlock(var45, var47, var48);
            if (AbstractRailBlock.isRail(var8)) {
                this.fallDistance = 0.0F;
                Vec3d var9 = this.snapPositionToRail(this.x, this.y, this.z);
                int var10 = this.world.getBlockMetadata(var45, var47, var48);
                this.y = var47;
                boolean var11 = false;
                boolean var12 = false;
                if (var8 == Block.POWERED_RAIL.id) {
                    var11 = (var10 & 8) != 0;
                    var12 = !var11;
                }

                if (((AbstractRailBlock)Block.BY_ID[var8]).isAlwaysStraight()) {
                    var10 &= 7;
                }

                if (var10 >= 2 && var10 <= 5) {
                    this.y = var47 + 1;
                }

                if (var10 == 2) {
                    this.velocityX -= var6;
                }

                if (var10 == 3) {
                    this.velocityX += var6;
                }

                if (var10 == 4) {
                    this.velocityZ += var6;
                }

                if (var10 == 5) {
                    this.velocityZ -= var6;
                }

                int[][] var13 = ADJACENT_RAIL_POSITIONS_BY_SHAPE[var10];
                double var14 = var13[1][0] - var13[0][0];
                double var16 = var13[1][2] - var13[0][2];
                double var18 = Math.sqrt(var14 * var14 + var16 * var16);
                double var20 = this.velocityX * var14 + this.velocityZ * var16;
                if (var20 < 0.0) {
                    var14 = -var14;
                    var16 = -var16;
                }

                double var22 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
                this.velocityX = var22 * var14 / var18;
                this.velocityZ = var22 * var16 / var18;
                if (this.rider != null) {
                    double var24 = this.rider.velocityX * this.rider.velocityX + this.rider.velocityZ * this.rider.velocityZ;
                    double var26 = this.velocityX * this.velocityX + this.velocityZ * this.velocityZ;
                    if (var24 > 1.0E-4 && var26 < 0.01) {
                        this.velocityX = this.velocityX + this.rider.velocityX * 0.1;
                        this.velocityZ = this.velocityZ + this.rider.velocityZ * 0.1;
                        var12 = false;
                    }
                }

                if (var12) {
                    double var58 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
                    if (var58 < 0.03) {
                        this.velocityX *= 0.0;
                        this.velocityY *= 0.0;
                        this.velocityZ *= 0.0;
                    } else {
                        this.velocityX *= 0.5;
                        this.velocityY *= 0.0;
                        this.velocityZ *= 0.5;
                    }
                }

                double var59 = 0.0;
                double var61 = var45 + 0.5 + var13[0][0] * 0.5;
                double var28 = var48 + 0.5 + var13[0][2] * 0.5;
                double var30 = var45 + 0.5 + var13[1][0] * 0.5;
                double var32 = var48 + 0.5 + var13[1][2] * 0.5;
                var14 = var30 - var61;
                var16 = var32 - var28;
                if (var14 == 0.0) {
                    this.x = var45 + 0.5;
                    var59 = this.z - var48;
                } else if (var16 == 0.0) {
                    this.z = var48 + 0.5;
                    var59 = this.x - var45;
                } else {
                    double var34 = this.x - var61;
                    double var36 = this.z - var28;
                    var59 = (var34 * var14 + var36 * var16) * 2.0;
                }

                this.x = var61 + var14 * var59;
                this.z = var28 + var16 * var59;
                this.setPosition(this.x, this.y + this.eyeHeight, this.z);
                double var62 = this.velocityX;
                double var63 = this.velocityZ;
                if (this.rider != null) {
                    var62 *= 0.75;
                    var63 *= 0.75;
                }

                if (var62 < -var4) {
                    var62 = -var4;
                }

                if (var62 > var4) {
                    var62 = var4;
                }

                if (var63 < -var4) {
                    var63 = -var4;
                }

                if (var63 > var4) {
                    var63 = var4;
                }

                this.move(var62, 0.0, var63);
                if (var13[0][1] != 0 && MathHelper.floor(this.x) - var45 == var13[0][0] && MathHelper.floor(this.z) - var48 == var13[0][2]) {
                    this.setPosition(this.x, this.y + var13[0][1], this.z);
                } else if (var13[1][1] != 0 && MathHelper.floor(this.x) - var45 == var13[1][0] && MathHelper.floor(this.z) - var48 == var13[1][2]) {
                    this.setPosition(this.x, this.y + var13[1][1], this.z);
                }

                if (this.rider != null) {
                    this.velocityX *= 0.997F;
                    this.velocityY *= 0.0;
                    this.velocityZ *= 0.997F;
                } else {
                    if (this.type == 2) {
                        double var38 = this.pushX * this.pushX + this.pushZ * this.pushZ;
                        if (var38 > 1.0E-4) {
                            var38 = MathHelper.sqrt(var38);
                            this.pushX /= var38;
                            this.pushZ /= var38;
                            double var40 = 0.04;
                            this.velocityX *= 0.8F;
                            this.velocityY *= 0.0;
                            this.velocityZ *= 0.8F;
                            this.velocityX = this.velocityX + this.pushX * var40;
                            this.velocityZ = this.velocityZ + this.pushZ * var40;
                        } else {
                            this.velocityX *= 0.9F;
                            this.velocityY *= 0.0;
                            this.velocityZ *= 0.9F;
                        }
                    }

                    this.velocityX *= 0.96F;
                    this.velocityY *= 0.0;
                    this.velocityZ *= 0.96F;
                }

                Vec3d var65 = this.snapPositionToRail(this.x, this.y, this.z);
                if (var65 != null && var9 != null) {
                    double var39 = (var9.y - var65.y) * 0.05;
                    var22 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
                    if (var22 > 0.0) {
                        this.velocityX = this.velocityX / var22 * (var22 + var39);
                        this.velocityZ = this.velocityZ / var22 * (var22 + var39);
                    }

                    this.setPosition(this.x, var65.y, this.z);
                }

                int var66 = MathHelper.floor(this.x);
                int var67 = MathHelper.floor(this.z);
                if (var66 != var45 || var67 != var48) {
                    var22 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
                    this.velocityX = var22 * (var66 - var45);
                    this.velocityZ = var22 * (var67 - var48);
                }

                if (this.type == 2) {
                    double var41 = this.pushX * this.pushX + this.pushZ * this.pushZ;
                    if (var41 > 1.0E-4 && this.velocityX * this.velocityX + this.velocityZ * this.velocityZ > 0.001) {
                        var41 = MathHelper.sqrt(var41);
                        this.pushX /= var41;
                        this.pushZ /= var41;
                        if (this.pushX * this.velocityX + this.pushZ * this.velocityZ < 0.0) {
                            this.pushX = 0.0;
                            this.pushZ = 0.0;
                        } else {
                            this.pushX = this.velocityX;
                            this.pushZ = this.velocityZ;
                        }
                    }
                }

                if (var11) {
                    double var69 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
                    if (var69 > 0.01) {
                        double var43 = 0.06;
                        this.velocityX = this.velocityX + this.velocityX / var69 * var43;
                        this.velocityZ = this.velocityZ + this.velocityZ / var69 * var43;
                    } else if (var10 == 1) {
                        if (this.world.isSolidBlock(var45 - 1, var47, var48)) {
                            this.velocityX = 0.02;
                        } else if (this.world.isSolidBlock(var45 + 1, var47, var48)) {
                            this.velocityX = -0.02;
                        }
                    } else if (var10 == 0) {
                        if (this.world.isSolidBlock(var45, var47, var48 - 1)) {
                            this.velocityZ = 0.02;
                        } else if (this.world.isSolidBlock(var45, var47, var48 + 1)) {
                            this.velocityZ = -0.02;
                        }
                    }
                }
            } else {
                if (this.velocityX < -var4) {
                    this.velocityX = -var4;
                }

                if (this.velocityX > var4) {
                    this.velocityX = var4;
                }

                if (this.velocityZ < -var4) {
                    this.velocityZ = -var4;
                }

                if (this.velocityZ > var4) {
                    this.velocityZ = var4;
                }

                if (this.onGround) {
                    this.velocityX *= 0.5;
                    this.velocityY *= 0.5;
                    this.velocityZ *= 0.5;
                }

                this.move(this.velocityX, this.velocityY, this.velocityZ);
                if (!this.onGround) {
                    this.velocityX *= 0.95F;
                    this.velocityY *= 0.95F;
                    this.velocityZ *= 0.95F;
                }
            }

            this.checkBlockCollisions();
            this.pitch = 0.0F;
            double var50 = this.lastX - this.x;
            double var51 = this.lastZ - this.z;
            if (var50 * var50 + var51 * var51 > 0.001) {
                this.yaw = (float)(Math.atan2(var51, var50) * 180.0 / Math.PI);
                if (this.flipped) {
                    this.yaw += 180.0F;
                }
            }

            double var52 = MathHelper.wrapDegrees(this.yaw - this.lastYaw);
            if (var52 < -170.0 || var52 >= 170.0) {
                this.yaw += 180.0F;
                this.flipped = !this.flipped;
            }

            this.setRotation(this.yaw, this.pitch);
            List var15 = this.world.getEntities(this, this.shape.grown(0.2F, 0.0, 0.2F));
            if (var15 != null && !var15.isEmpty()) {
                for (int var55 = 0; var55 < var15.size(); var55++) {
                    Entity var17 = (Entity)var15.get(var55);
                    if (var17 != this.rider && var17.isPushable() && var17 instanceof MinecartEntity) {
                        var17.push(this);
                    }
                }
            }

            if (this.rider != null && this.rider.removed) {
                if (this.rider.vehicle == this) {
                    this.rider.vehicle = null;
                }

                this.rider = null;
            }

            if (this.fuel > 0) {
                this.fuel--;
            }

            if (this.fuel <= 0) {
                this.pushX = this.pushZ = 0.0;
            }

            this.setHasFuel(this.fuel > 0);
        }
    }

    @Environment(EnvType.CLIENT)
    public Vec3d snapPositionToRailWithOffset(double var1, double var3, double var5, double var7) {
        int var9 = MathHelper.floor(var1);
        int var10 = MathHelper.floor(var3);
        int var11 = MathHelper.floor(var5);
        if (AbstractRailBlock.isRail(this.world, var9, var10 - 1, var11)) {
            var10--;
        }

        int var12 = this.world.getBlock(var9, var10, var11);
        if (!AbstractRailBlock.isRail(var12)) {
            return null;
        }

        int var13 = this.world.getBlockMetadata(var9, var10, var11);
        if (((AbstractRailBlock)Block.BY_ID[var12]).isAlwaysStraight()) {
            var13 &= 7;
        }

        var3 = var10;
        if (var13 >= 2 && var13 <= 5) {
            var3 = var10 + 1;
        }

        int[][] var14 = ADJACENT_RAIL_POSITIONS_BY_SHAPE[var13];
        double var15 = var14[1][0] - var14[0][0];
        double var17 = var14[1][2] - var14[0][2];
        double var19 = Math.sqrt(var15 * var15 + var17 * var17);
        var15 /= var19;
        var17 /= var19;
        var1 += var15 * var7;
        var5 += var17 * var7;
        if (var14[0][1] != 0 && MathHelper.floor(var1) - var9 == var14[0][0] && MathHelper.floor(var5) - var11 == var14[0][2]) {
            var3 += var14[0][1];
        } else if (var14[1][1] != 0 && MathHelper.floor(var1) - var9 == var14[1][0] && MathHelper.floor(var5) - var11 == var14[1][2]) {
            var3 += var14[1][1];
        }

        return this.snapPositionToRail(var1, var3, var5);
    }

    public Vec3d snapPositionToRail(double var1, double var3, double var5) {
        int var7 = MathHelper.floor(var1);
        int var8 = MathHelper.floor(var3);
        int var9 = MathHelper.floor(var5);
        if (AbstractRailBlock.isRail(this.world, var7, var8 - 1, var9)) {
            var8--;
        }

        int var10 = this.world.getBlock(var7, var8, var9);
        if (AbstractRailBlock.isRail(var10)) {
            int var11 = this.world.getBlockMetadata(var7, var8, var9);
            var3 = var8;
            if (((AbstractRailBlock)Block.BY_ID[var10]).isAlwaysStraight()) {
                var11 &= 7;
            }

            if (var11 >= 2 && var11 <= 5) {
                var3 = var8 + 1;
            }

            int[][] var12 = ADJACENT_RAIL_POSITIONS_BY_SHAPE[var11];
            double var13 = 0.0;
            double var15 = var7 + 0.5 + var12[0][0] * 0.5;
            double var17 = var8 + 0.5 + var12[0][1] * 0.5;
            double var19 = var9 + 0.5 + var12[0][2] * 0.5;
            double var21 = var7 + 0.5 + var12[1][0] * 0.5;
            double var23 = var8 + 0.5 + var12[1][1] * 0.5;
            double var25 = var9 + 0.5 + var12[1][2] * 0.5;
            double var27 = var21 - var15;
            double var29 = (var23 - var17) * 2.0;
            double var31 = var25 - var19;
            if (var27 == 0.0) {
                var1 = var7 + 0.5;
                var13 = var5 - var9;
            } else if (var31 == 0.0) {
                var5 = var9 + 0.5;
                var13 = var1 - var7;
            } else {
                double var33 = var1 - var15;
                double var35 = var5 - var19;
                var13 = (var33 * var27 + var35 * var31) * 2.0;
            }

            var1 = var15 + var27 * var13;
            var3 = var17 + var29 * var13;
            var5 = var19 + var31 * var13;
            if (var29 < 0.0) {
                var3++;
            }

            if (var29 > 0.0) {
                var3 += 0.5;
            }

            return this.world.getVec3dPool().create(var1, var3, var5);
        } else {
            return null;
        }
    }

    @Override
    protected void writeCustomNbt(NbtCompound var1) {
        var1.putInt("Type", this.type);
        if (this.type == 2) {
            var1.putDouble("PushX", this.pushX);
            var1.putDouble("PushZ", this.pushZ);
            var1.putShort("Fuel", (short)this.fuel);
        } else if (this.type == 1) {
            NbtList var2 = new NbtList();

            for (int var3 = 0; var3 < this.inventory.length; var3++) {
                if (this.inventory[var3] != null) {
                    NbtCompound var4 = new NbtCompound();
                    var4.putByte("Slot", (byte)var3);
                    this.inventory[var3].writeNbt(var4);
                    var2.addElement(var4);
                }
            }

            var1.put("Items", var2);
        }
    }

    @Override
    protected void readCustomNbt(NbtCompound var1) {
        this.type = var1.getInt("Type");
        if (this.type == 2) {
            this.pushX = var1.getDouble("PushX");
            this.pushZ = var1.getDouble("PushZ");
            this.fuel = var1.getShort("Fuel");
        } else if (this.type == 1) {
            NbtList var2 = var1.getList("Items");
            this.inventory = new ItemStack[this.getSize()];

            for (int var3 = 0; var3 < var2.size(); var3++) {
                NbtCompound var4 = (NbtCompound)var2.get(var3);
                int var5 = var4.getByte("Slot") & 255;
                if (var5 >= 0 && var5 < this.inventory.length) {
                    this.inventory[var5] = ItemStack.fromNbt(var4);
                }
            }
        }
    }

    @Override
    public void push(Entity var1) {
        if (!this.world.isMultiplayer) {
            if (var1 != this.rider) {
                if (var1 instanceof MobEntity
                    && !(var1 instanceof PlayerEntity)
                    && !(var1 instanceof IronGolemEntity)
                    && this.type == 0
                    && this.velocityX * this.velocityX + this.velocityZ * this.velocityZ > 0.01
                    && this.rider == null
                    && var1.vehicle == null) {
                    var1.startRiding(this);
                }

                double var2 = var1.x - this.x;
                double var4 = var1.z - this.z;
                double var6 = var2 * var2 + var4 * var4;
                if (var6 >= 1.0E-4F) {
                    var6 = MathHelper.sqrt(var6);
                    var2 /= var6;
                    var4 /= var6;
                    double var8 = 1.0 / var6;
                    if (var8 > 1.0) {
                        var8 = 1.0;
                    }

                    var2 *= var8;
                    var4 *= var8;
                    var2 *= 0.1F;
                    var4 *= 0.1F;
                    var2 *= 1.0F - this.pushSpeedReduction;
                    var4 *= 1.0F - this.pushSpeedReduction;
                    var2 *= 0.5;
                    var4 *= 0.5;
                    if (var1 instanceof MinecartEntity) {
                        double var10 = var1.x - this.x;
                        double var12 = var1.z - this.z;
                        Vec3d var14 = this.world.getVec3dPool().create(var10, 0.0, var12).normalize();
                        Vec3d var15 = this.world
                            .getVec3dPool()
                            .create(MathHelper.cos(this.yaw * (float) Math.PI / 180.0F), 0.0, MathHelper.sin(this.yaw * (float) Math.PI / 180.0F))
                            .normalize();
                        double var16 = Math.abs(var14.dot(var15));
                        if (var16 < 0.8F) {
                            return;
                        }

                        double var18 = var1.velocityX + this.velocityX;
                        double var20 = var1.velocityZ + this.velocityZ;
                        if (((MinecartEntity)var1).type == 2 && this.type != 2) {
                            this.velocityX *= 0.2F;
                            this.velocityZ *= 0.2F;
                            this.addVelocity(var1.velocityX - var2, 0.0, var1.velocityZ - var4);
                            var1.velocityX *= 0.95F;
                            var1.velocityZ *= 0.95F;
                        } else if (((MinecartEntity)var1).type != 2 && this.type == 2) {
                            var1.velocityX *= 0.2F;
                            var1.velocityZ *= 0.2F;
                            var1.addVelocity(this.velocityX + var2, 0.0, this.velocityZ + var4);
                            this.velocityX *= 0.95F;
                            this.velocityZ *= 0.95F;
                        } else {
                            var18 /= 2.0;
                            var20 /= 2.0;
                            this.velocityX *= 0.2F;
                            this.velocityZ *= 0.2F;
                            this.addVelocity(var18 - var2, 0.0, var20 - var4);
                            var1.velocityX *= 0.2F;
                            var1.velocityZ *= 0.2F;
                            var1.addVelocity(var18 + var2, 0.0, var20 + var4);
                        }
                    } else {
                        this.addVelocity(-var2, 0.0, -var4);
                        var1.addVelocity(var2 / 4.0, 0.0, var4 / 4.0);
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getShadowHeightOffset() {
        return 0.0F;
    }

    @Override
    public int getSize() {
        return 27;
    }

    @Override
    public ItemStack getItem(int var1) {
        return this.inventory[var1];
    }

    @Override
    public ItemStack removeItem(int var1, int var2) {
        if (this.inventory[var1] != null) {
            if (this.inventory[var1].size <= var2) {
                ItemStack var4 = this.inventory[var1];
                this.inventory[var1] = null;
                return var4;
            }

            ItemStack var3 = this.inventory[var1].split(var2);
            if (this.inventory[var1].size == 0) {
                this.inventory[var1] = null;
            }

            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeItemQuietly(int var1) {
        if (this.inventory[var1] != null) {
            ItemStack var2 = this.inventory[var1];
            this.inventory[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setItem(int var1, ItemStack var2) {
        this.inventory[var1] = var2;
        if (var2 != null && var2.size > this.getMaxStackSize()) {
            var2.size = this.getMaxStackSize();
        }
    }

    @Override
    public String getInventoryName() {
        return "container.minecart";
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public void markDirty() {
    }

    @Override
    public boolean interact(PlayerEntity var1) {
        if (this.type == 0) {
            if (this.rider != null && this.rider instanceof PlayerEntity && this.rider != var1) {
                return true;
            }

            if (!this.world.isMultiplayer) {
                var1.startRiding(this);
            }
        } else if (this.type == 1) {
            if (!this.world.isMultiplayer) {
                var1.openChestMenu(this);
            }
        } else if (this.type == 2) {
            ItemStack var2 = var1.inventory.getSelectedItem();
            if (var2 != null && var2.id == Item.COAL.id) {
                if (--var2.size == 0) {
                    var1.inventory.setItem(var1.inventory.selectedSlot, null);
                }

                this.fuel += 3600;
            }

            this.pushX = this.x - var1.x;
            this.pushZ = this.z - var1.z;
        }

        return true;
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.removed ? false : !(var1.squaredDistanceTo(this) > 64.0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double var1, double var3, double var5, float var7, float var8, int var9) {
        this.lerpX = var1;
        this.lerpY = var3;
        this.lerpZ = var5;
        this.lerpYaw = var7;
        this.lerpPitch = var8;
        this.lerpSteps = var9 + 2;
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

    protected boolean hasFuel() {
        return (this.syncedData.getByte(16) & 1) != 0;
    }

    protected void setHasFuel(boolean var1) {
        if (var1) {
            this.syncedData.update(16, (byte)(this.syncedData.getByte(16) | 1));
        } else {
            this.syncedData.update(16, (byte)(this.syncedData.getByte(16) & -2));
        }
    }

    @Override
    public void onOpen() {
    }

    @Override
    public void onClose() {
    }

    @Override
    public boolean isItemAllowed(int var1, ItemStack var2) {
        return true;
    }

    public void setDamage(int var1) {
        this.syncedData.update(19, var1);
    }

    public int getDamage() {
        return this.syncedData.getInt(19);
    }

    public void setDamagedTimer(int var1) {
        this.syncedData.update(17, var1);
    }

    public int getDamagedTimer() {
        return this.syncedData.getInt(17);
    }

    public void setDamagedSwingDirection(int var1) {
        this.syncedData.update(18, var1);
    }

    public int getDamagedSwingDirection() {
        return this.syncedData.getInt(18);
    }
}

