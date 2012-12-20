package net.minecraft.entity.vehicle;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.RailBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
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

public class AbstractMinecartEntity extends Entity implements Inventory {
    private ItemStack[] field_3906 = new ItemStack[36];
    private int field_3907 = 0;
    private boolean yawFlipped = false;
    public int field_3897;
    public double field_3904;
    public double field_3905;
    private final Tickable field_5383;
    private boolean field_5384 = true;
    private static final int[][][] ADJACENT_RAIL_POSITIONS = new int[][][]{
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
    private int clientInterpolationSteps;
    private double clientX;
    private double clientY;
    private double clientZ;
    private double clientYaw;
    private double clientPitch;
    @Environment(EnvType.CLIENT)
    private double clientXVelocity;
    @Environment(EnvType.CLIENT)
    private double clientYVelocity;
    @Environment(EnvType.CLIENT)
    private double clientZVelocity;

    public AbstractMinecartEntity(World var1) {
        super(var1);
        this.inanimate = true;
        this.setBounds(0.98F, 0.7F);
        this.heightOffset = this.height / 2.0F;
        this.field_5383 = var1 != null ? var1.method_4686(this) : null;
    }

    @Override
    protected boolean canClimb() {
        return false;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.track(16, new Byte((byte)0));
        this.dataTracker.track(17, new Integer(0));
        this.dataTracker.track(18, new Integer(1));
        this.dataTracker.track(19, new Integer(0));
    }

    @Override
    public Box getHardCollisionBox(Entity var1) {
        return var1.isPushable() ? var1.boundingBox : null;
    }

    @Override
    public Box getBox() {
        return null;
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    public AbstractMinecartEntity(World var1, double var2, double var4, double var6, int var8) {
        this(var1);
        this.updatePosition(var2, var4 + this.heightOffset, var6);
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.prevX = var2;
        this.prevY = var4;
        this.prevZ = var6;
        this.field_3897 = var8;
    }

    @Override
    public double getMountedHeightOffset() {
        return this.height * 0.0 - 0.3F;
    }

    @Override
    public boolean damage(DamageSource var1, int var2) {
        if (this.world.isClient || this.removed) {
            return true;
        }

        if (this.method_4447()) {
            return false;
        }

        this.setDamageWobbleSide(-this.getDamageWobbleSide());
        this.setDamageWobbleTicks(10);
        this.scheduleVelocityUpdate();
        this.method_3061(this.method_3065() + var2 * 10);
        if (var1.getAttacker() instanceof PlayerEntity && ((PlayerEntity)var1.getAttacker()).abilities.creativeMode) {
            this.method_3061(100);
        }

        if (this.method_3065() > 40) {
            if (this.rider != null) {
                this.rider.startRiding(this);
            }

            this.remove();
            this.method_2493(Item.MINECART.id, 1, 0.0F);
            if (this.field_3897 == 1) {
                AbstractMinecartEntity var3 = this;

                for (int var4 = 0; var4 < var3.getInvSize(); var4++) {
                    ItemStack var5 = var3.getInvStack(var4);
                    if (var5 != null) {
                        float var6 = this.random.nextFloat() * 0.8F + 0.1F;
                        float var7 = this.random.nextFloat() * 0.8F + 0.1F;
                        float var8 = this.random.nextFloat() * 0.8F + 0.1F;

                        while (var5.count > 0) {
                            int var9 = this.random.nextInt(21) + 10;
                            if (var9 > var5.count) {
                                var9 = var5.count;
                            }

                            var5.count -= var9;
                            ItemEntity var10 = new ItemEntity(
                                this.world, this.x + var6, this.y + var7, this.z + var8, new ItemStack(var5.id, var9, var5.getData())
                            );
                            float var11 = 0.05F;
                            var10.velocityX = (float)this.random.nextGaussian() * var11;
                            var10.velocityY = (float)this.random.nextGaussian() * var11 + 0.2F;
                            var10.velocityZ = (float)this.random.nextGaussian() * var11;
                            this.world.spawnEntity(var10);
                        }
                    }
                }

                this.method_2493(Block.field_407.id, 1, 0.0F);
            } else if (this.field_3897 == 2) {
                this.method_2493(Block.FURNACE.id, 1, 0.0F);
            }
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void animateDamage() {
        this.setDamageWobbleSide(-this.getDamageWobbleSide());
        this.setDamageWobbleTicks(10);
        this.method_3061(this.method_3065() + this.method_3065() * 10);
    }

    @Override
    public boolean collides() {
        return !this.removed;
    }

    @Override
    public void remove() {
        if (this.field_5384) {
            for (int var1 = 0; var1 < this.getInvSize(); var1++) {
                ItemStack var2 = this.getInvStack(var1);
                if (var2 != null) {
                    float var3 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var4 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var5 = this.random.nextFloat() * 0.8F + 0.1F;

                    while (var2.count > 0) {
                        int var6 = this.random.nextInt(21) + 10;
                        if (var6 > var2.count) {
                            var6 = var2.count;
                        }

                        var2.count -= var6;
                        ItemEntity var7 = new ItemEntity(this.world, this.x + var3, this.y + var4, this.z + var5, new ItemStack(var2.id, var6, var2.getData()));
                        if (var2.hasNbt()) {
                            var7.method_4548().setNbt((NbtCompound)var2.getNbt().copy());
                        }

                        float var8 = 0.05F;
                        var7.velocityX = (float)this.random.nextGaussian() * var8;
                        var7.velocityY = (float)this.random.nextGaussian() * var8 + 0.2F;
                        var7.velocityZ = (float)this.random.nextGaussian() * var8;
                        this.world.spawnEntity(var7);
                    }
                }
            }
        }

        super.remove();
        if (this.field_5383 != null) {
            this.field_5383.tick();
        }
    }

    @Override
    public void teleportToDimension(int var1) {
        this.field_5384 = false;
        super.teleportToDimension(var1);
    }

    @Override
    public void tick() {
        if (this.field_5383 != null) {
            this.field_5383.tick();
        }

        if (this.getDamageWobbleTicks() > 0) {
            this.setDamageWobbleTicks(this.getDamageWobbleTicks() - 1);
        }

        if (this.method_3065() > 0) {
            this.method_3061(this.method_3065() - 1);
        }

        if (this.y < -64.0) {
            this.destroy();
        }

        if (this.method_3063() && this.random.nextInt(4) == 0) {
            this.world.spawnParticle("largesmoke", this.x, this.y + 0.8, this.z, 0.0, 0.0, 0.0);
        }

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

        if (this.world.isClient) {
            if (this.clientInterpolationSteps > 0) {
                double var46 = this.x + (this.clientX - this.x) / this.clientInterpolationSteps;
                double var49 = this.y + (this.clientY - this.y) / this.clientInterpolationSteps;
                double var5 = this.z + (this.clientZ - this.z) / this.clientInterpolationSteps;
                double var7 = MathHelper.wrapDegrees(this.clientYaw - this.yaw);
                this.yaw = (float)(this.yaw + var7 / this.clientInterpolationSteps);
                this.pitch = (float)(this.pitch + (this.clientPitch - this.pitch) / this.clientInterpolationSteps);
                this.clientInterpolationSteps--;
                this.updatePosition(var46, var49, var5);
                this.setRotation(this.yaw, this.pitch);
            } else {
                this.updatePosition(this.x, this.y, this.z);
                this.setRotation(this.yaw, this.pitch);
            }
        } else {
            this.prevX = this.x;
            this.prevY = this.y;
            this.prevZ = this.z;
            this.velocityY -= 0.04F;
            int var45 = MathHelper.floor(this.x);
            int var47 = MathHelper.floor(this.y);
            int var48 = MathHelper.floor(this.z);
            if (RailBlock.method_355(this.world, var45, var47 - 1, var48)) {
                var47--;
            }

            double var4 = 0.4;
            double var6 = 0.0078125;
            int var8 = this.world.getBlock(var45, var47, var48);
            if (RailBlock.method_354(var8)) {
                this.fallDistance = 0.0F;
                Vec3d var9 = this.snapPositionToRail(this.x, this.y, this.z);
                int var10 = this.world.getBlockData(var45, var47, var48);
                this.y = var47;
                boolean var11 = false;
                boolean var12 = false;
                if (var8 == Block.POWERED_RAIL.id) {
                    var11 = (var10 & 8) != 0;
                    var12 = !var11;
                }

                if (((RailBlock)Block.BLOCKS[var8]).method_356()) {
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

                int[][] var13 = ADJACENT_RAIL_POSITIONS[var10];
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
                this.updatePosition(this.x, this.y + this.heightOffset, this.z);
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
                    this.updatePosition(this.x, this.y + var13[0][1], this.z);
                } else if (var13[1][1] != 0 && MathHelper.floor(this.x) - var45 == var13[1][0] && MathHelper.floor(this.z) - var48 == var13[1][2]) {
                    this.updatePosition(this.x, this.y + var13[1][1], this.z);
                }

                if (this.rider != null) {
                    this.velocityX *= 0.997F;
                    this.velocityY *= 0.0;
                    this.velocityZ *= 0.997F;
                } else {
                    if (this.field_3897 == 2) {
                        double var38 = this.field_3904 * this.field_3904 + this.field_3905 * this.field_3905;
                        if (var38 > 1.0E-4) {
                            var38 = MathHelper.sqrt(var38);
                            this.field_3904 /= var38;
                            this.field_3905 /= var38;
                            double var40 = 0.04;
                            this.velocityX *= 0.8F;
                            this.velocityY *= 0.0;
                            this.velocityZ *= 0.8F;
                            this.velocityX = this.velocityX + this.field_3904 * var40;
                            this.velocityZ = this.velocityZ + this.field_3905 * var40;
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

                    this.updatePosition(this.x, var65.y, this.z);
                }

                int var66 = MathHelper.floor(this.x);
                int var67 = MathHelper.floor(this.z);
                if (var66 != var45 || var67 != var48) {
                    var22 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
                    this.velocityX = var22 * (var66 - var45);
                    this.velocityZ = var22 * (var67 - var48);
                }

                if (this.field_3897 == 2) {
                    double var41 = this.field_3904 * this.field_3904 + this.field_3905 * this.field_3905;
                    if (var41 > 1.0E-4 && this.velocityX * this.velocityX + this.velocityZ * this.velocityZ > 0.001) {
                        var41 = MathHelper.sqrt(var41);
                        this.field_3904 /= var41;
                        this.field_3905 /= var41;
                        if (this.field_3904 * this.velocityX + this.field_3905 * this.velocityZ < 0.0) {
                            this.field_3904 = 0.0;
                            this.field_3905 = 0.0;
                        } else {
                            this.field_3904 = this.velocityX;
                            this.field_3905 = this.velocityZ;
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
                        if (this.world.isBlockSolid(var45 - 1, var47, var48)) {
                            this.velocityX = 0.02;
                        } else if (this.world.isBlockSolid(var45 + 1, var47, var48)) {
                            this.velocityX = -0.02;
                        }
                    } else if (var10 == 0) {
                        if (this.world.isBlockSolid(var45, var47, var48 - 1)) {
                            this.velocityZ = 0.02;
                        } else if (this.world.isBlockSolid(var45, var47, var48 + 1)) {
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

            this.checkBlockCollision();
            this.pitch = 0.0F;
            double var50 = this.prevX - this.x;
            double var51 = this.prevZ - this.z;
            if (var50 * var50 + var51 * var51 > 0.001) {
                this.yaw = (float)(Math.atan2(var51, var50) * 180.0 / Math.PI);
                if (this.yawFlipped) {
                    this.yaw += 180.0F;
                }
            }

            double var52 = MathHelper.wrapDegrees(this.yaw - this.prevYaw);
            if (var52 < -170.0 || var52 >= 170.0) {
                this.yaw += 180.0F;
                this.yawFlipped = !this.yawFlipped;
            }

            this.setRotation(this.yaw, this.pitch);
            List var15 = this.world.getEntitiesIn(this, this.boundingBox.expand(0.2F, 0.0, 0.2F));
            if (var15 != null && !var15.isEmpty()) {
                for (int var55 = 0; var55 < var15.size(); var55++) {
                    Entity var17 = (Entity)var15.get(var55);
                    if (var17 != this.rider && var17.isPushable() && var17 instanceof AbstractMinecartEntity) {
                        var17.pushAwayFrom(this);
                    }
                }
            }

            if (this.rider != null && this.rider.removed) {
                if (this.rider.vehicle == this) {
                    this.rider.vehicle = null;
                }

                this.rider = null;
            }

            if (this.field_3907 > 0) {
                this.field_3907--;
            }

            if (this.field_3907 <= 0) {
                this.field_3904 = this.field_3905 = 0.0;
            }

            this.method_3062(this.field_3907 > 0);
        }
    }

    @Environment(EnvType.CLIENT)
    public Vec3d snapPositionToRailWithOffset(double var1, double var3, double var5, double var7) {
        int var9 = MathHelper.floor(var1);
        int var10 = MathHelper.floor(var3);
        int var11 = MathHelper.floor(var5);
        if (RailBlock.method_355(this.world, var9, var10 - 1, var11)) {
            var10--;
        }

        int var12 = this.world.getBlock(var9, var10, var11);
        if (!RailBlock.method_354(var12)) {
            return null;
        }

        int var13 = this.world.getBlockData(var9, var10, var11);
        if (((RailBlock)Block.BLOCKS[var12]).method_356()) {
            var13 &= 7;
        }

        var3 = var10;
        if (var13 >= 2 && var13 <= 5) {
            var3 = var10 + 1;
        }

        int[][] var14 = ADJACENT_RAIL_POSITIONS[var13];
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
        if (RailBlock.method_355(this.world, var7, var8 - 1, var9)) {
            var8--;
        }

        int var10 = this.world.getBlock(var7, var8, var9);
        if (RailBlock.method_354(var10)) {
            int var11 = this.world.getBlockData(var7, var8, var9);
            var3 = var8;
            if (((RailBlock)Block.BLOCKS[var10]).method_356()) {
                var11 &= 7;
            }

            if (var11 >= 2 && var11 <= 5) {
                var3 = var8 + 1;
            }

            int[][] var12 = ADJACENT_RAIL_POSITIONS[var11];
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

            return this.world.getVectorPool().getOrCreate(var1, var3, var5);
        } else {
            return null;
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound var1) {
        var1.putInt("Type", this.field_3897);
        if (this.field_3897 == 2) {
            var1.putDouble("PushX", this.field_3904);
            var1.putDouble("PushZ", this.field_3905);
            var1.putShort("Fuel", (short)this.field_3907);
        } else if (this.field_3897 == 1) {
            NbtList var2 = new NbtList();

            for (int var3 = 0; var3 < this.field_3906.length; var3++) {
                if (this.field_3906[var3] != null) {
                    NbtCompound var4 = new NbtCompound();
                    var4.putByte("Slot", (byte)var3);
                    this.field_3906[var3].toNbt(var4);
                    var2.addItem(var4);
                }
            }

            var1.put("Items", var2);
        }
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound var1) {
        this.field_3897 = var1.getInt("Type");
        if (this.field_3897 == 2) {
            this.field_3904 = var1.getDouble("PushX");
            this.field_3905 = var1.getDouble("PushZ");
            this.field_3907 = var1.getShort("Fuel");
        } else if (this.field_3897 == 1) {
            NbtList var2 = var1.getList("Items");
            this.field_3906 = new ItemStack[this.getInvSize()];

            for (int var3 = 0; var3 < var2.size(); var3++) {
                NbtCompound var4 = (NbtCompound)var2.getItem(var3);
                int var5 = var4.getByte("Slot") & 255;
                if (var5 >= 0 && var5 < this.field_3906.length) {
                    this.field_3906[var5] = ItemStack.fromNbt(var4);
                }
            }
        }
    }

    @Override
    public void pushAwayFrom(Entity var1) {
        if (!this.world.isClient) {
            if (var1 != this.rider) {
                if (var1 instanceof MobEntity
                    && !(var1 instanceof PlayerEntity)
                    && !(var1 instanceof IronGolemEntity)
                    && this.field_3897 == 0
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
                    if (var1 instanceof AbstractMinecartEntity) {
                        double var10 = var1.x - this.x;
                        double var12 = var1.z - this.z;
                        Vec3d var14 = this.world.getVectorPool().getOrCreate(var10, 0.0, var12).normalize();
                        Vec3d var15 = this.world
                            .getVectorPool()
                            .getOrCreate(MathHelper.cos(this.yaw * (float) Math.PI / 180.0F), 0.0, MathHelper.sin(this.yaw * (float) Math.PI / 180.0F))
                            .normalize();
                        double var16 = Math.abs(var14.dotProduct(var15));
                        if (var16 < 0.8F) {
                            return;
                        }

                        double var18 = var1.velocityX + this.velocityX;
                        double var20 = var1.velocityZ + this.velocityZ;
                        if (((AbstractMinecartEntity)var1).field_3897 == 2 && this.field_3897 != 2) {
                            this.velocityX *= 0.2F;
                            this.velocityZ *= 0.2F;
                            this.addVelocity(var1.velocityX - var2, 0.0, var1.velocityZ - var4);
                            var1.velocityX *= 0.95F;
                            var1.velocityZ *= 0.95F;
                        } else if (((AbstractMinecartEntity)var1).field_3897 != 2 && this.field_3897 == 2) {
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
    public float method_2475() {
        return 0.0F;
    }

    @Override
    public int getInvSize() {
        return 27;
    }

    @Override
    public ItemStack getInvStack(int var1) {
        return this.field_3906[var1];
    }

    @Override
    public ItemStack takeInvStack(int var1, int var2) {
        if (this.field_3906[var1] != null) {
            if (this.field_3906[var1].count <= var2) {
                ItemStack var4 = this.field_3906[var1];
                this.field_3906[var1] = null;
                return var4;
            }

            ItemStack var3 = this.field_3906[var1].split(var2);
            if (this.field_3906[var1].count == 0) {
                this.field_3906[var1] = null;
            }

            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeInvStack(int var1) {
        if (this.field_3906[var1] != null) {
            ItemStack var2 = this.field_3906[var1];
            this.field_3906[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setInvStack(int var1, ItemStack var2) {
        this.field_3906[var1] = var2;
        if (var2 != null && var2.count > this.getInvMaxStackAmount()) {
            var2.count = this.getInvMaxStackAmount();
        }
    }

    @Override
    public String getInvName() {
        return "container.minecart";
    }

    @Override
    public int getInvMaxStackAmount() {
        return 64;
    }

    @Override
    public void markDirty() {
    }

    @Override
    public boolean method_2537(PlayerEntity var1) {
        if (this.field_3897 == 0) {
            if (this.rider != null && this.rider instanceof PlayerEntity && this.rider != var1) {
                return true;
            }

            if (!this.world.isClient) {
                var1.startRiding(this);
            }
        } else if (this.field_3897 == 1) {
            if (!this.world.isClient) {
                var1.openInventory(this);
            }
        } else if (this.field_3897 == 2) {
            ItemStack var2 = var1.inventory.getMainHandStack();
            if (var2 != null && var2.id == Item.COAL.id) {
                if (--var2.count == 0) {
                    var1.inventory.setInvStack(var1.inventory.selectedSlot, null);
                }

                this.field_3907 += 3600;
            }

            this.field_3904 = this.x - var1.x;
            this.field_3905 = this.z - var1.z;
        }

        return true;
    }

    @Override
    public boolean canPlayerUseInv(PlayerEntity var1) {
        return this.removed ? false : !(var1.squaredDistanceTo(this) > 64.0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void method_2488(double var1, double var3, double var5, float var7, float var8, int var9) {
        this.clientX = var1;
        this.clientY = var3;
        this.clientZ = var5;
        this.clientYaw = var7;
        this.clientPitch = var8;
        this.clientInterpolationSteps = var9 + 2;
        this.velocityX = this.clientXVelocity;
        this.velocityY = this.clientYVelocity;
        this.velocityZ = this.clientZVelocity;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setVelocityClient(double var1, double var3, double var5) {
        this.clientXVelocity = this.velocityX = var1;
        this.clientYVelocity = this.velocityY = var3;
        this.clientZVelocity = this.velocityZ = var5;
    }

    protected boolean method_3063() {
        return (this.dataTracker.getByte(16) & 1) != 0;
    }

    protected void method_3062(boolean var1) {
        if (var1) {
            this.dataTracker.setProperty(16, (byte)(this.dataTracker.getByte(16) | 1));
        } else {
            this.dataTracker.setProperty(16, (byte)(this.dataTracker.getByte(16) & -2));
        }
    }

    @Override
    public void method_2390() {
    }

    @Override
    public void method_2387() {
    }

    public void method_3061(int var1) {
        this.dataTracker.setProperty(19, var1);
    }

    public int method_3065() {
        return this.dataTracker.getInt(19);
    }

    public void setDamageWobbleTicks(int var1) {
        this.dataTracker.setProperty(17, var1);
    }

    public int getDamageWobbleTicks() {
        return this.dataTracker.getInt(17);
    }

    public void setDamageWobbleSide(int var1) {
        this.dataTracker.setProperty(18, var1);
    }

    public int getDamageWobbleSide() {
        return this.dataTracker.getInt(18);
    }
}

