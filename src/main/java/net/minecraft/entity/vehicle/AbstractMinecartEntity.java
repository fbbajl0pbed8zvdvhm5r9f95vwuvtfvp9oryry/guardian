package net.minecraft.entity.vehicle;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public abstract class AbstractMinecartEntity extends Entity {
    private boolean yawFlipped;
    private final Tickable field_5383;
    private String customName;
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

    public static AbstractMinecartEntity method_5410(World var0, double var1, double var3, double var5, int var7) {
        switch (var7) {
            case 1:
                return new ChestMinecartEntity(var0, var1, var3, var5);
            case 2:
                return new FurnaceMinecartEntity(var0, var1, var3, var5);
            case 3:
                return new TntMinecartEntity(var0, var1, var3, var5);
            case 4:
                return new SpawnerMinecartEntity(var0, var1, var3, var5);
            case 5:
                return new HopperMinecartEntity(var0, var1, var3, var5);
            default:
                return new MinecartEntity(var0, var1, var3, var5);
        }
    }

    @Override
    protected boolean canClimb() {
        return false;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.track(17, new Integer(0));
        this.dataTracker.track(18, new Integer(1));
        this.dataTracker.track(19, new Float(0.0F));
        this.dataTracker.track(20, new Integer(0));
        this.dataTracker.track(21, new Integer(6));
        this.dataTracker.track(22, (byte)0);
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

    public AbstractMinecartEntity(World var1, double var2, double var4, double var6) {
        this(var1);
        this.updatePosition(var2, var4, var6);
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.prevX = var2;
        this.prevY = var4;
        this.prevZ = var6;
    }

    @Override
    public double getMountedHeightOffset() {
        return this.height * 0.0 - 0.3F;
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.world.isClient || this.removed) {
            return true;
        }

        if (this.method_4447()) {
            return false;
        }

        this.setDamageWobbleSide(-this.getDamageWobbleSide());
        this.setDamageWobbleTicks(10);
        this.scheduleVelocityUpdate();
        this.setDamageWobbleStrength(this.getDamageWobbleStrength() + var2 * 10.0F);
        boolean var3 = var1.getAttacker() instanceof PlayerEntity && ((PlayerEntity)var1.getAttacker()).abilities.creativeMode;
        if (var3 || this.getDamageWobbleStrength() > 40.0F) {
            if (this.rider != null) {
                this.rider.startRiding(this);
            }

            if (var3 && !this.method_5339()) {
                this.remove();
            } else {
                this.dropItems(var1);
            }
        }

        return true;
    }

    public void dropItems(DamageSource var1) {
        this.remove();
        ItemStack var2 = new ItemStack(Item.MINECART, 1);
        if (this.customName != null) {
            var2.method_4622(this.customName);
        }

        this.dropItem(var2, 0.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void animateDamage() {
        this.setDamageWobbleSide(-this.getDamageWobbleSide());
        this.setDamageWobbleTicks(10);
        this.setDamageWobbleStrength(this.getDamageWobbleStrength() + this.getDamageWobbleStrength() * 10.0F);
    }

    @Override
    public boolean collides() {
        return !this.removed;
    }

    @Override
    public void remove() {
        super.remove();
        if (this.field_5383 != null) {
            this.field_5383.tick();
        }
    }

    @Override
    public void tick() {
        if (this.field_5383 != null) {
            this.field_5383.tick();
        }

        if (this.getDamageWobbleTicks() > 0) {
            this.setDamageWobbleTicks(this.getDamageWobbleTicks() - 1);
        }

        if (this.getDamageWobbleStrength() > 0.0F) {
            this.setDamageWobbleStrength(this.getDamageWobbleStrength() - 1.0F);
        }

        if (this.y < -64.0) {
            this.destroy();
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
                double var19 = this.x + (this.clientX - this.x) / this.clientInterpolationSteps;
                double var22 = this.y + (this.clientY - this.y) / this.clientInterpolationSteps;
                double var5 = this.z + (this.clientZ - this.z) / this.clientInterpolationSteps;
                double var7 = MathHelper.wrapDegrees(this.clientYaw - this.yaw);
                this.yaw = (float)(this.yaw + var7 / this.clientInterpolationSteps);
                this.pitch = (float)(this.pitch + (this.clientPitch - this.pitch) / this.clientInterpolationSteps);
                this.clientInterpolationSteps--;
                this.updatePosition(var19, var22, var5);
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
            int var18 = MathHelper.floor(this.x);
            int var20 = MathHelper.floor(this.y);
            int var21 = MathHelper.floor(this.z);
            if (AbstractRailBlock.isRail(this.world, var18, var20 - 1, var21)) {
                var20--;
            }

            double var4 = 0.4;
            double var6 = 0.0078125;
            int var8 = this.world.getBlock(var18, var20, var21);
            if (AbstractRailBlock.method_4739(var8)) {
                int var9 = this.world.getBlockData(var18, var20, var21);
                this.method_5408(var18, var20, var21, var4, var6, var8, var9);
                if (var8 == Block.ACTIVATOR_RAIL.id) {
                    this.onActivatorRail(var18, var20, var21, (var9 & 8) != 0);
                }
            } else {
                this.method_5414(var4);
            }

            this.checkBlockCollision();
            this.pitch = 0.0F;
            double var23 = this.prevX - this.x;
            double var11 = this.prevZ - this.z;
            if (var23 * var23 + var11 * var11 > 0.001) {
                this.yaw = (float)(Math.atan2(var11, var23) * 180.0 / Math.PI);
                if (this.yawFlipped) {
                    this.yaw += 180.0F;
                }
            }

            double var13 = MathHelper.wrapDegrees(this.yaw - this.prevYaw);
            if (var13 < -170.0 || var13 >= 170.0) {
                this.yaw += 180.0F;
                this.yawFlipped = !this.yawFlipped;
            }

            this.setRotation(this.yaw, this.pitch);
            List var15 = this.world.getEntitiesIn(this, this.boundingBox.expand(0.2F, 0.0, 0.2F));
            if (var15 != null && !var15.isEmpty()) {
                for (int var16 = 0; var16 < var15.size(); var16++) {
                    Entity var17 = (Entity)var15.get(var16);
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
        }
    }

    public void onActivatorRail(int var1, int var2, int var3, boolean var4) {
    }

    protected void method_5414(double var1) {
        if (this.velocityX < -var1) {
            this.velocityX = -var1;
        }

        if (this.velocityX > var1) {
            this.velocityX = var1;
        }

        if (this.velocityZ < -var1) {
            this.velocityZ = -var1;
        }

        if (this.velocityZ > var1) {
            this.velocityZ = var1;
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

    protected void method_5408(int var1, int var2, int var3, double var4, double var6, int var8, int var9) {
        this.fallDistance = 0.0F;
        Vec3d var10 = this.snapPositionToRail(this.x, this.y, this.z);
        this.y = var2;
        boolean var11 = false;
        boolean var12 = false;
        if (var8 == Block.POWERED_RAIL.id) {
            var11 = (var9 & 8) != 0;
            var12 = !var11;
        }

        if (((AbstractRailBlock)Block.BLOCKS[var8]).isForbidCurves()) {
            var9 &= 7;
        }

        if (var9 >= 2 && var9 <= 5) {
            this.y = var2 + 1;
        }

        if (var9 == 2) {
            this.velocityX -= var6;
        }

        if (var9 == 3) {
            this.velocityX += var6;
        }

        if (var9 == 4) {
            this.velocityZ += var6;
        }

        if (var9 == 5) {
            this.velocityZ -= var6;
        }

        int[][] var13 = ADJACENT_RAIL_POSITIONS[var9];
        double var14 = var13[1][0] - var13[0][0];
        double var16 = var13[1][2] - var13[0][2];
        double var18 = Math.sqrt(var14 * var14 + var16 * var16);
        double var20 = this.velocityX * var14 + this.velocityZ * var16;
        if (var20 < 0.0) {
            var14 = -var14;
            var16 = -var16;
        }

        double var22 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        if (var22 > 2.0) {
            var22 = 2.0;
        }

        this.velocityX = var22 * var14 / var18;
        this.velocityZ = var22 * var16 / var18;
        if (this.rider != null && this.rider instanceof LivingEntity) {
            double var24 = ((LivingEntity)this.rider).forwardSpeed;
            if (var24 > 0.0) {
                double var26 = -Math.sin(this.rider.yaw * (float) Math.PI / 180.0F);
                double var28 = Math.cos(this.rider.yaw * (float) Math.PI / 180.0F);
                double var30 = this.velocityX * this.velocityX + this.velocityZ * this.velocityZ;
                if (var30 < 0.01) {
                    this.velocityX += var26 * 0.1;
                    this.velocityZ += var28 * 0.1;
                    var12 = false;
                }
            }
        }

        if (var12) {
            double var49 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            if (var49 < 0.03) {
                this.velocityX *= 0.0;
                this.velocityY *= 0.0;
                this.velocityZ *= 0.0;
            } else {
                this.velocityX *= 0.5;
                this.velocityY *= 0.0;
                this.velocityZ *= 0.5;
            }
        }

        double var50 = 0.0;
        double var52 = var1 + 0.5 + var13[0][0] * 0.5;
        double var53 = var3 + 0.5 + var13[0][2] * 0.5;
        double var54 = var1 + 0.5 + var13[1][0] * 0.5;
        double var32 = var3 + 0.5 + var13[1][2] * 0.5;
        var14 = var54 - var52;
        var16 = var32 - var53;
        if (var14 == 0.0) {
            this.x = var1 + 0.5;
            var50 = this.z - var3;
        } else if (var16 == 0.0) {
            this.z = var3 + 0.5;
            var50 = this.x - var1;
        } else {
            double var34 = this.x - var52;
            double var36 = this.z - var53;
            var50 = (var34 * var14 + var36 * var16) * 2.0;
        }

        this.x = var52 + var14 * var50;
        this.z = var53 + var16 * var50;
        this.updatePosition(this.x, this.y + this.heightOffset, this.z);
        double var55 = this.velocityX;
        double var56 = this.velocityZ;
        if (this.rider != null) {
            var55 *= 0.75;
            var56 *= 0.75;
        }

        if (var55 < -var4) {
            var55 = -var4;
        }

        if (var55 > var4) {
            var55 = var4;
        }

        if (var56 < -var4) {
            var56 = -var4;
        }

        if (var56 > var4) {
            var56 = var4;
        }

        this.move(var55, 0.0, var56);
        if (var13[0][1] != 0 && MathHelper.floor(this.x) - var1 == var13[0][0] && MathHelper.floor(this.z) - var3 == var13[0][2]) {
            this.updatePosition(this.x, this.y + var13[0][1], this.z);
        } else if (var13[1][1] != 0 && MathHelper.floor(this.x) - var1 == var13[1][0] && MathHelper.floor(this.z) - var3 == var13[1][2]) {
            this.updatePosition(this.x, this.y + var13[1][1], this.z);
        }

        this.applySlowdown();
        Vec3d var38 = this.snapPositionToRail(this.x, this.y, this.z);
        if (var38 != null && var10 != null) {
            double var39 = (var10.y - var38.y) * 0.05;
            var22 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            if (var22 > 0.0) {
                this.velocityX = this.velocityX / var22 * (var22 + var39);
                this.velocityZ = this.velocityZ / var22 * (var22 + var39);
            }

            this.updatePosition(this.x, var38.y, this.z);
        }

        int var57 = MathHelper.floor(this.x);
        int var40 = MathHelper.floor(this.z);
        if (var57 != var1 || var40 != var3) {
            var22 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.velocityX = var22 * (var57 - var1);
            this.velocityZ = var22 * (var40 - var3);
        }

        if (var11) {
            double var41 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            if (var41 > 0.01) {
                double var43 = 0.06;
                this.velocityX = this.velocityX + this.velocityX / var41 * var43;
                this.velocityZ = this.velocityZ + this.velocityZ / var41 * var43;
            } else if (var9 == 1) {
                if (this.world.isBlockSolid(var1 - 1, var2, var3)) {
                    this.velocityX = 0.02;
                } else if (this.world.isBlockSolid(var1 + 1, var2, var3)) {
                    this.velocityX = -0.02;
                }
            } else if (var9 == 0) {
                if (this.world.isBlockSolid(var1, var2, var3 - 1)) {
                    this.velocityZ = 0.02;
                } else if (this.world.isBlockSolid(var1, var2, var3 + 1)) {
                    this.velocityZ = -0.02;
                }
            }
        }
    }

    protected void applySlowdown() {
        if (this.rider != null) {
            this.velocityX *= 0.997F;
            this.velocityY *= 0.0;
            this.velocityZ *= 0.997F;
        } else {
            this.velocityX *= 0.96F;
            this.velocityY *= 0.0;
            this.velocityZ *= 0.96F;
        }
    }

    public Vec3d snapPositionToRail(double var1, double var3, double var5) {
        int var7 = MathHelper.floor(var1);
        int var8 = MathHelper.floor(var3);
        int var9 = MathHelper.floor(var5);
        if (AbstractRailBlock.isRail(this.world, var7, var8 - 1, var9)) {
            var8--;
        }

        int var10 = this.world.getBlock(var7, var8, var9);
        if (AbstractRailBlock.method_4739(var10)) {
            int var11 = this.world.getBlockData(var7, var8, var9);
            var3 = var8;
            if (((AbstractRailBlock)Block.BLOCKS[var10]).isForbidCurves()) {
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

    @Environment(EnvType.CLIENT)
    public Vec3d snapPositionToRailWithOffset(double var1, double var3, double var5, double var7) {
        int var9 = MathHelper.floor(var1);
        int var10 = MathHelper.floor(var3);
        int var11 = MathHelper.floor(var5);
        if (AbstractRailBlock.isRail(this.world, var9, var10 - 1, var11)) {
            var10--;
        }

        int var12 = this.world.getBlock(var9, var10, var11);
        if (!AbstractRailBlock.method_4739(var12)) {
            return null;
        }

        int var13 = this.world.getBlockData(var9, var10, var11);
        if (((AbstractRailBlock)Block.BLOCKS[var12]).isForbidCurves()) {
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

    @Override
    protected void readCustomDataFromNbt(NbtCompound var1) {
        if (var1.getBoolean("CustomDisplayTile")) {
            this.method_5416(var1.getInt("DisplayTile"));
            this.method_5418(var1.getInt("DisplayData"));
            this.setCustomBlockOffset(var1.getInt("DisplayOffset"));
        }

        if (var1.contains("CustomName") && var1.getString("CustomName").length() > 0) {
            this.customName = var1.getString("CustomName");
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound var1) {
        if (this.hasCustomBlock()) {
            var1.putBoolean("CustomDisplayTile", true);
            var1.putInt("DisplayTile", this.method_5419() == null ? 0 : this.method_5419().id);
            var1.putInt("DisplayData", this.method_5422());
            var1.putInt("DisplayOffset", this.getBlockOffset());
        }

        if (this.customName != null && this.customName.length() > 0) {
            var1.putString("CustomName", this.customName);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float method_2475() {
        return 0.0F;
    }

    @Override
    public void pushAwayFrom(Entity var1) {
        if (!this.world.isClient) {
            if (var1 != this.rider) {
                if (var1 instanceof LivingEntity
                    && !(var1 instanceof PlayerEntity)
                    && !(var1 instanceof IronGolemEntity)
                    && this.method_5417() == 0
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
                        if (((AbstractMinecartEntity)var1).method_5417() == 2 && this.method_5417() != 2) {
                            this.velocityX *= 0.2F;
                            this.velocityZ *= 0.2F;
                            this.addVelocity(var1.velocityX - var2, 0.0, var1.velocityZ - var4);
                            var1.velocityX *= 0.95F;
                            var1.velocityZ *= 0.95F;
                        } else if (((AbstractMinecartEntity)var1).method_5417() != 2 && this.method_5417() == 2) {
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

    public void setDamageWobbleStrength(float var1) {
        this.dataTracker.setProperty(19, var1);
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

    public float getDamageWobbleStrength() {
        return this.dataTracker.getFloat(19);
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

    public abstract int method_5417();

    public Block method_5419() {
        if (!this.hasCustomBlock()) {
            return this.method_5421();
        }

        int var1 = this.getDataTracker().getInt(20) & 65535;
        return var1 > 0 && var1 < Block.BLOCKS.length ? Block.BLOCKS[var1] : null;
    }

    public Block method_5421() {
        return null;
    }

    public int method_5422() {
        return !this.hasCustomBlock() ? this.method_5423() : this.getDataTracker().getInt(20) >> 16;
    }

    public int method_5423() {
        return 0;
    }

    public int getBlockOffset() {
        return !this.hasCustomBlock() ? this.getDefaultBlockOffset() : this.getDataTracker().getInt(21);
    }

    public int getDefaultBlockOffset() {
        return 6;
    }

    public void method_5416(int var1) {
        this.getDataTracker().setProperty(20, var1 & 65535 | this.method_5422() << 16);
        this.setCustomBlockPresent(true);
    }

    public void method_5418(int var1) {
        Block var2 = this.method_5419();
        int var3 = var2 == null ? 0 : var2.id;
        this.getDataTracker().setProperty(20, var3 & 65535 | var1 << 16);
        this.setCustomBlockPresent(true);
    }

    public void setCustomBlockOffset(int var1) {
        this.getDataTracker().setProperty(21, var1);
        this.setCustomBlockPresent(true);
    }

    public boolean hasCustomBlock() {
        return this.getDataTracker().getByte(22) == 1;
    }

    public void setCustomBlockPresent(boolean var1) {
        this.getDataTracker().setProperty(22, (byte)(var1 ? 1 : 0));
    }

    public void method_5411(String var1) {
        this.customName = var1;
    }

    @Override
    public String getTranslationKey() {
        return this.customName != null ? this.customName : super.getTranslationKey();
    }

    public boolean method_5339() {
        return this.customName != null;
    }

    public String method_5427() {
        return this.customName;
    }
}

