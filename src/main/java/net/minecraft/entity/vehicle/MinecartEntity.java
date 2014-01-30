package net.minecraft.entity.vehicle;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Nameable;
import net.minecraft.world.World;

public abstract class MinecartEntity extends Entity implements Nameable {
    private boolean flipped;
    private String customName;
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
    }

    public static MinecartEntity create(World var0, double var1, double var3, double var5, MinecartEntity__Type var7) {
        switch (var7) {
            case CHEST:
                return new ChestMinecartEntity(var0, var1, var3, var5);
            case FURNACE:
                return new FurnaceMinecartEntity(var0, var1, var3, var5);
            case TNT:
                return new TntMinecartEntity(var0, var1, var3, var5);
            case SPAWNER:
                return new SpawnerMinecartEntity(var0, var1, var3, var5);
            case HOPPER:
                return new HopperMinecartEntity(var0, var1, var3, var5);
            case COMMAND_BLOCK:
                return new CommandBlockMinecartEntity(var0, var1, var3, var5);
            default:
                return new RideableMinecartEntity(var0, var1, var3, var5);
        }
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(17, new Integer(0));
        this.syncedData.register(18, new Integer(1));
        this.syncedData.register(19, new Float(0.0F));
        this.syncedData.register(20, new Integer(0));
        this.syncedData.register(21, new Integer(6));
        this.syncedData.register(22, (byte)0);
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

    public MinecartEntity(World var1, double var2, double var4, double var6) {
        this(var1);
        this.setPosition(var2, var4, var6);
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.lastX = var2;
        this.lastY = var4;
        this.lastZ = var6;
    }

    @Override
    public double getMountHeight() {
        return this.height * 0.0 - 0.3F;
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.world.isClient || this.removed) {
            return true;
        }

        if (this.isInvulnerable(var1)) {
            return false;
        }

        this.setDamagedSwingDirection(-this.getDamagedSwingDirection());
        this.setDamagedTimer(10);
        this.markDamaged();
        this.setDamage(this.getDamage() + var2 * 10.0F);
        boolean var3 = var1.getAttacker() instanceof PlayerEntity && ((PlayerEntity)var1.getAttacker()).abilities.creativeMode;
        if (var3 || this.getDamage() > 40.0F) {
            if (this.rider != null) {
                this.rider.startRiding(this);
            }

            if (var3 && !this.hasCustomName()) {
                this.remove();
            } else {
                this.dropItems(var1);
            }
        }

        return true;
    }

    public void dropItems(DamageSource var1) {
        this.remove();
        ItemStack var2 = new ItemStack(Items.MINECART, 1);
        if (this.customName != null) {
            var2.setHoverName(this.customName);
        }

        this.dropItem(var2, 0.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void animateDamage() {
        this.setDamagedSwingDirection(-this.getDamagedSwingDirection());
        this.setDamagedTimer(10);
        this.setDamage(this.getDamage() + this.getDamage() * 10.0F);
    }

    @Override
    public boolean hasCollision() {
        return !this.removed;
    }

    @Override
    public void remove() {
        super.remove();
    }

    @Override
    public void tick() {
        if (this.getDamagedTimer() > 0) {
            this.setDamagedTimer(this.getDamagedTimer() - 1);
        }

        if (this.getDamage() > 0.0F) {
            this.setDamage(this.getDamage() - 1.0F);
        }

        if (this.y < -64.0) {
            this.voidTick();
        }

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

        if (this.world.isClient) {
            if (this.lerpSteps > 0) {
                double var19 = this.x + (this.lerpX - this.x) / this.lerpSteps;
                double var22 = this.y + (this.lerpY - this.y) / this.lerpSteps;
                double var5 = this.z + (this.lerpZ - this.z) / this.lerpSteps;
                double var7 = MathHelper.wrapDegrees(this.lerpYaw - this.yaw);
                this.yaw = (float)(this.yaw + var7 / this.lerpSteps);
                this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
                this.lerpSteps--;
                this.setPosition(var19, var22, var5);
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
            int var18 = MathHelper.floor(this.x);
            int var20 = MathHelper.floor(this.y);
            int var21 = MathHelper.floor(this.z);
            if (AbstractRailBlock.isRail(this.world, new BlockPos(var18, var20 - 1, var21))) {
                var20--;
            }

            double var4 = 0.4;
            double var6 = 0.0078125;
            Block var8 = this.world.getBlock(new BlockPos(var18, var20, var21));
            if (AbstractRailBlock.isRail(var8)) {
                int var9 = this.world.getBlockMetadata(new BlockPos(var18, var20, var21));
                this.moveOnRail(var18, var20, var21, var4, var6, var8, var9);
                if (var8 == Blocks.ACTIVATOR_RAIL) {
                    this.onActivatorRail(var18, var20, var21, (var9 & 8) != 0);
                }
            } else {
                this.moveOffRail(var4);
            }

            this.checkBlockCollisions();
            this.pitch = 0.0F;
            double var23 = this.lastX - this.x;
            double var11 = this.lastZ - this.z;
            if (var23 * var23 + var11 * var11 > 0.001) {
                this.yaw = (float)(Math.atan2(var11, var23) * 180.0 / Math.PI);
                if (this.flipped) {
                    this.yaw += 180.0F;
                }
            }

            double var13 = MathHelper.wrapDegrees(this.yaw - this.lastYaw);
            if (var13 < -170.0 || var13 >= 170.0) {
                this.yaw += 180.0F;
                this.flipped = !this.flipped;
            }

            this.setRotation(this.yaw, this.pitch);
            List var15 = this.world.getEntities(this, this.shape.grown(0.2F, 0.0, 0.2F));
            if (var15 != null && !var15.isEmpty()) {
                for (int var16 = 0; var16 < var15.size(); var16++) {
                    Entity var17 = (Entity)var15.get(var16);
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
        }
    }

    public void onActivatorRail(int var1, int var2, int var3, boolean var4) {
    }

    protected void moveOffRail(double var1) {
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

    protected void moveOnRail(int var1, int var2, int var3, double var4, double var6, Block var8, int var9) {
        this.fallDistance = 0.0F;
        Vec3d var10 = this.snapPositionToRail(this.x, this.y, this.z);
        this.y = var2;
        boolean var11 = false;
        boolean var12 = false;
        if (var8 == Blocks.POWERED_RAIL) {
            var11 = (var9 & 8) != 0;
            var12 = !var11;
        }

        if (((AbstractRailBlock)var8).isAlwaysStraight()) {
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

        int[][] var13 = ADJACENT_RAIL_POSITIONS_BY_SHAPE[var9];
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
        this.setPosition(this.x, this.y + this.eyeHeight, this.z);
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
            this.setPosition(this.x, this.y + var13[0][1], this.z);
        } else if (var13[1][1] != 0 && MathHelper.floor(this.x) - var1 == var13[1][0] && MathHelper.floor(this.z) - var3 == var13[1][2]) {
            this.setPosition(this.x, this.y + var13[1][1], this.z);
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

            this.setPosition(this.x, var38.y, this.z);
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
                if (this.world.getBlock(new BlockPos(var1 - 1, var2, var3)).isSolid()) {
                    this.velocityX = 0.02;
                } else if (this.world.getBlock(new BlockPos(var1 + 1, var2, var3)).isSolid()) {
                    this.velocityX = -0.02;
                }
            } else if (var9 == 0) {
                if (this.world.getBlock(new BlockPos(var1, var2, var3 - 1)).isSolid()) {
                    this.velocityZ = 0.02;
                } else if (this.world.getBlock(new BlockPos(var1, var2, var3 + 1)).isSolid()) {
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
        if (AbstractRailBlock.isRail(this.world, new BlockPos(var7, var8 - 1, var9))) {
            var8--;
        }

        Block var10 = this.world.getBlock(new BlockPos(var7, var8, var9));
        if (AbstractRailBlock.isRail(var10)) {
            int var11 = this.world.getBlockMetadata(new BlockPos(var7, var8, var9));
            var3 = var8;
            if (((AbstractRailBlock)var10).isAlwaysStraight()) {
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

            return new Vec3d(var1, var3, var5);
        } else {
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    public Vec3d snapPositionToRailWithOffset(double var1, double var3, double var5, double var7) {
        int var9 = MathHelper.floor(var1);
        int var10 = MathHelper.floor(var3);
        int var11 = MathHelper.floor(var5);
        if (AbstractRailBlock.isRail(this.world, new BlockPos(var9, var10 - 1, var11))) {
            var10--;
        }

        Block var12 = this.world.getBlock(new BlockPos(var9, var10, var11));
        if (!AbstractRailBlock.isRail(var12)) {
            return null;
        }

        int var13 = this.world.getBlockMetadata(new BlockPos(var9, var10, var11));
        if (((AbstractRailBlock)var12).isAlwaysStraight()) {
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

    @Override
    protected void readCustomNbt(NbtCompound var1) {
        if (var1.getBoolean("CustomDisplayTile")) {
            if (var1.contains("DisplayTile", 8)) {
                Block var2 = Block.byKey(var1.getString("DisplayTile"));
                if (var2 == null) {
                    this.setDisplayBlock(Block.getId(Blocks.AIR));
                } else {
                    this.setDisplayBlock(Block.getId(var2));
                }
            } else {
                this.setDisplayBlock(var1.getInt("DisplayTile"));
            }

            this.setDisplayBlockMetadata(var1.getInt("DisplayData"));
            this.setDisplayBlockOffset(var1.getInt("DisplayOffset"));
        }

        if (var1.contains("CustomName", 8) && var1.getString("CustomName").length() > 0) {
            this.customName = var1.getString("CustomName");
        }
    }

    @Override
    protected void writeCustomNbt(NbtCompound var1) {
        if (this.hasCustomDisplayBlock()) {
            var1.putBoolean("CustomDisplayTile", true);
            String var2 = Block.REGISTRY.getKey(this.getDisplayBlock());
            var1.putString("DisplayTile", var2 == null ? "" : var2);
            var1.putInt("DisplayData", this.getDisplayBlockMetadata());
            var1.putInt("DisplayOffset", this.getDisplayBlockOffset());
        }

        if (this.customName != null && this.customName.length() > 0) {
            var1.putString("CustomName", this.customName);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getShadowHeightOffset() {
        return 0.0F;
    }

    @Override
    public void push(Entity var1) {
        if (!this.world.isClient) {
            if (!var1.noClip && !this.noClip) {
                if (var1 != this.rider) {
                    if (var1 instanceof LivingEntity
                        && !(var1 instanceof PlayerEntity)
                        && !(var1 instanceof IronGolemEntity)
                        && this.getMinecartType() == MinecartEntity__Type.RIDEABLE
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
                            Vec3d var14 = new Vec3d(var10, 0.0, var12).normalize();
                            Vec3d var15 = new Vec3d(
                                    MathHelper.cos(this.yaw * (float) Math.PI / 180.0F), 0.0, MathHelper.sin(this.yaw * (float) Math.PI / 180.0F)
                                )
                                .normalize();
                            double var16 = Math.abs(var14.dot(var15));
                            if (var16 < 0.8F) {
                                return;
                            }

                            double var18 = var1.velocityX + this.velocityX;
                            double var20 = var1.velocityZ + this.velocityZ;
                            if (((MinecartEntity)var1).getMinecartType() == MinecartEntity__Type.FURNACE
                                && this.getMinecartType() != MinecartEntity__Type.FURNACE) {
                                this.velocityX *= 0.2F;
                                this.velocityZ *= 0.2F;
                                this.addVelocity(var1.velocityX - var2, 0.0, var1.velocityZ - var4);
                                var1.velocityX *= 0.95F;
                                var1.velocityZ *= 0.95F;
                            } else if (((MinecartEntity)var1).getMinecartType() != MinecartEntity__Type.FURNACE
                                && this.getMinecartType() == MinecartEntity__Type.FURNACE) {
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
    }

    public void setDamage(float var1) {
        this.syncedData.update(19, var1);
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

    public float getDamage() {
        return this.syncedData.getFloat(19);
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

    public abstract MinecartEntity__Type getMinecartType();

    public Block getDisplayBlock() {
        if (!this.hasCustomDisplayBlock()) {
            return this.getDefaultDisplayBlock();
        }

        int var1 = this.getSyncedData().getInt(20) & 65535;
        return Block.byId(var1);
    }

    public Block getDefaultDisplayBlock() {
        return Blocks.AIR;
    }

    public int getDisplayBlockMetadata() {
        return !this.hasCustomDisplayBlock() ? this.getDefaultDisplayBlockMetadata() : this.getSyncedData().getInt(20) >> 16;
    }

    public int getDefaultDisplayBlockMetadata() {
        return 0;
    }

    public int getDisplayBlockOffset() {
        return !this.hasCustomDisplayBlock() ? this.getDefaultDisplayBlockOffset() : this.getSyncedData().getInt(21);
    }

    public int getDefaultDisplayBlockOffset() {
        return 6;
    }

    public void setDisplayBlock(int var1) {
        this.getSyncedData().update(20, var1 & 65535 | this.getDisplayBlockMetadata() << 16);
        this.setHasCustomDisplayBlock(true);
    }

    public void setDisplayBlockMetadata(int var1) {
        this.getSyncedData().update(20, Block.getId(this.getDisplayBlock()) & 65535 | var1 << 16);
        this.setHasCustomDisplayBlock(true);
    }

    public void setDisplayBlockOffset(int var1) {
        this.getSyncedData().update(21, var1);
        this.setHasCustomDisplayBlock(true);
    }

    public boolean hasCustomDisplayBlock() {
        return this.getSyncedData().getByte(22) == 1;
    }

    public void setHasCustomDisplayBlock(boolean var1) {
        this.getSyncedData().update(22, (byte)(var1 ? 1 : 0));
    }

    public void setCustomName(String var1) {
        this.customName = var1;
    }

    @Override
    public String getName() {
        return this.customName != null ? this.customName : super.getName();
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null;
    }

    public String getCustomName() {
        return this.customName;
    }

    @Override
    public Text getDisplayName() {
        if (this.hasCustomName()) {
            LiteralText var2 = new LiteralText(this.customName);
            var2.getStyle().setHoverEvent(this.getHoverEvent());
            var2.getStyle().setInsertion(this.getUuid().toString());
            return var2;
        } else {
            TranslatableText var1 = new TranslatableText(this.getName());
            var1.getStyle().setHoverEvent(this.getHoverEvent());
            var1.getStyle().setInsertion(this.getUuid().toString());
            return var1;
        }
    }
}

