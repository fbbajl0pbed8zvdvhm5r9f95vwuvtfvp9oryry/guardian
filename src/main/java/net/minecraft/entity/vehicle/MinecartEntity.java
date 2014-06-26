package net.minecraft.entity.vehicle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.AbstractRailBlock__Shape;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.PoweredRailBlock;
import net.minecraft.block.state.BlockState;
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
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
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
        return var1.isPushable() ? var1.getShape() : null;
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
        return this.height * 0.5 - 0.2F;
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
                this.rider.startRiding(null);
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
                double var15 = this.x + (this.lerpX - this.x) / this.lerpSteps;
                double var18 = this.y + (this.lerpY - this.y) / this.lerpSteps;
                double var19 = this.z + (this.lerpZ - this.z) / this.lerpSteps;
                double var7 = MathHelper.wrapDegrees(this.lerpYaw - this.yaw);
                this.yaw = (float)(this.yaw + var7 / this.lerpSteps);
                this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
                this.lerpSteps--;
                this.setPosition(var15, var18, var19);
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
            int var14 = MathHelper.floor(this.x);
            int var16 = MathHelper.floor(this.y);
            int var17 = MathHelper.floor(this.z);
            if (AbstractRailBlock.isRail(this.world, new BlockPos(var14, var16 - 1, var17))) {
                var16--;
            }

            BlockPos var4 = new BlockPos(var14, var16, var17);
            BlockState var5 = this.world.getBlockState(var4);
            if (AbstractRailBlock.isRail(var5)) {
                this.moveOnRail(var4, var5);
                if (var5.getBlock() == Blocks.ACTIVATOR_RAIL) {
                    this.onActivatorRail(var14, var16, var17, (Boolean)var5.get(PoweredRailBlock.POWERED));
                }
            } else {
                this.moveOffRail();
            }

            this.checkBlockCollisions();
            this.pitch = 0.0F;
            double var6 = this.lastX - this.x;
            double var8 = this.lastZ - this.z;
            if (var6 * var6 + var8 * var8 > 0.001) {
                this.yaw = (float)(Math.atan2(var8, var6) * 180.0 / Math.PI);
                if (this.flipped) {
                    this.yaw += 180.0F;
                }
            }

            double var10 = MathHelper.wrapDegrees(this.yaw - this.lastYaw);
            if (var10 < -170.0 || var10 >= 170.0) {
                this.yaw += 180.0F;
                this.flipped = !this.flipped;
            }

            this.setRotation(this.yaw, this.pitch);

            for (Entity var13 : this.world.getEntities(this, this.getShape().grown(0.2F, 0.0, 0.2F))) {
                if (var13 != this.rider && var13.isPushable() && var13 instanceof MinecartEntity) {
                    var13.push(this);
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

    protected double getMaxSpeed() {
        return 0.4;
    }

    public void onActivatorRail(int var1, int var2, int var3, boolean var4) {
    }

    protected void moveOffRail() {
        double var1 = this.getMaxSpeed();
        this.velocityX = MathHelper.clamp(this.velocityX, -var1, var1);
        this.velocityZ = MathHelper.clamp(this.velocityZ, -var1, var1);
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

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected void moveOnRail(BlockPos var1, BlockState var2) {
        this.fallDistance = 0.0F;
        Vec3d var3 = this.snapPositionToRail(this.x, this.y, this.z);
        this.y = var1.getY();
        boolean var4 = false;
        boolean var5 = false;
        AbstractRailBlock var6 = (AbstractRailBlock)var2.getBlock();
        if (var6 == Blocks.POWERED_RAIL) {
            var4 = (Boolean)var2.get(PoweredRailBlock.POWERED);
            var5 = !var4;
        }

        double var7 = 0.0078125;
        AbstractRailBlock__Shape var9 = (AbstractRailBlock__Shape)var2.get(var6.getShapeProperty());
        switch (var9) {
            case ASCENDING_EAST:
                this.velocityX -= 0.0078125;
                this.y++;
                break;
            case ASCENDING_WEST:
                this.velocityX += 0.0078125;
                this.y++;
                break;
            case ASCENDING_NORTH:
                this.velocityZ += 0.0078125;
                this.y++;
                break;
            case ASCENDING_SOUTH:
                this.velocityZ -= 0.0078125;
                this.y++;
        }

        int[][] var10 = ADJACENT_RAIL_POSITIONS_BY_SHAPE[var9.getId()];
        double var11 = var10[1][0] - var10[0][0];
        double var13 = var10[1][2] - var10[0][2];
        double var15 = Math.sqrt(var11 * var11 + var13 * var13);
        double var17 = this.velocityX * var11 + this.velocityZ * var13;
        if (var17 < 0.0) {
            var11 = -var11;
            var13 = -var13;
        }

        double var19 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        if (var19 > 2.0) {
            var19 = 2.0;
        }

        this.velocityX = var19 * var11 / var15;
        this.velocityZ = var19 * var13 / var15;
        if (this.rider != null && this.rider instanceof LivingEntity) {
            double var21 = ((LivingEntity)this.rider).forwardSpeed;
            if (var21 > 0.0) {
                double var23 = -Math.sin(this.rider.yaw * (float) Math.PI / 180.0F);
                double var25 = Math.cos(this.rider.yaw * (float) Math.PI / 180.0F);
                double var27 = this.velocityX * this.velocityX + this.velocityZ * this.velocityZ;
                if (var27 < 0.01) {
                    this.velocityX += var23 * 0.1;
                    this.velocityZ += var25 * 0.1;
                    var5 = false;
                }
            }
        }

        if (var5) {
            double var48 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            if (var48 < 0.03) {
                this.velocityX *= 0.0;
                this.velocityY *= 0.0;
                this.velocityZ *= 0.0;
            } else {
                this.velocityX *= 0.5;
                this.velocityY *= 0.0;
                this.velocityZ *= 0.5;
            }
        }

        double var49 = 0.0;
        double var51 = var1.getX() + 0.5 + var10[0][0] * 0.5;
        double var52 = var1.getZ() + 0.5 + var10[0][2] * 0.5;
        double var53 = var1.getX() + 0.5 + var10[1][0] * 0.5;
        double var29 = var1.getZ() + 0.5 + var10[1][2] * 0.5;
        var11 = var53 - var51;
        var13 = var29 - var52;
        if (var11 == 0.0) {
            this.x = var1.getX() + 0.5;
            var49 = this.z - var1.getZ();
        } else if (var13 == 0.0) {
            this.z = var1.getZ() + 0.5;
            var49 = this.x - var1.getX();
        } else {
            double var31 = this.x - var51;
            double var33 = this.z - var52;
            var49 = (var31 * var11 + var33 * var13) * 2.0;
        }

        this.x = var51 + var11 * var49;
        this.z = var52 + var13 * var49;
        this.setPosition(this.x, this.y, this.z);
        double var54 = this.velocityX;
        double var56 = this.velocityZ;
        if (this.rider != null) {
            var54 *= 0.75;
            var56 *= 0.75;
        }

        double var35 = this.getMaxSpeed();
        var54 = MathHelper.clamp(var54, -var35, var35);
        var56 = MathHelper.clamp(var56, -var35, var35);
        this.move(var54, 0.0, var56);
        if (var10[0][1] != 0 && MathHelper.floor(this.x) - var1.getX() == var10[0][0] && MathHelper.floor(this.z) - var1.getZ() == var10[0][2]) {
            this.setPosition(this.x, this.y + var10[0][1], this.z);
        } else if (var10[1][1] != 0 && MathHelper.floor(this.x) - var1.getX() == var10[1][0] && MathHelper.floor(this.z) - var1.getZ() == var10[1][2]) {
            this.setPosition(this.x, this.y + var10[1][1], this.z);
        }

        this.applySlowdown();
        Vec3d var37 = this.snapPositionToRail(this.x, this.y, this.z);
        if (var37 != null && var3 != null) {
            double var38 = (var3.y - var37.y) * 0.05;
            var19 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            if (var19 > 0.0) {
                this.velocityX = this.velocityX / var19 * (var19 + var38);
                this.velocityZ = this.velocityZ / var19 * (var19 + var38);
            }

            this.setPosition(this.x, var37.y, this.z);
        }

        int var58 = MathHelper.floor(this.x);
        int var39 = MathHelper.floor(this.z);
        if (var58 != var1.getX() || var39 != var1.getZ()) {
            var19 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.velocityX = var19 * (var58 - var1.getX());
            this.velocityZ = var19 * (var39 - var1.getZ());
        }

        if (var4) {
            double var40 = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            if (var40 > 0.01) {
                double var42 = 0.06;
                this.velocityX = this.velocityX + this.velocityX / var40 * var42;
                this.velocityZ = this.velocityZ + this.velocityZ / var40 * var42;
            } else if (var9 == AbstractRailBlock__Shape.EAST_WEST) {
                if (this.world.getBlock(var1.west()).isSolid()) {
                    this.velocityX = 0.02;
                } else if (this.world.getBlock(var1.east()).isSolid()) {
                    this.velocityX = -0.02;
                }
            } else if (var9 == AbstractRailBlock__Shape.NORTH_SOUTH) {
                if (this.world.getBlock(var1.north()).isSolid()) {
                    this.velocityZ = 0.02;
                } else if (this.world.getBlock(var1.south()).isSolid()) {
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

    @Override
    public void setPosition(double var1, double var3, double var5) {
        this.x = var1;
        this.y = var3;
        this.z = var5;
        float var7 = this.width / 2.0F;
        float var8 = this.height;
        this.setShape(new Box(var1 - var7, var3, var5 - var7, var1 + var7, var3 + var8, var5 + var7));
    }

    public Vec3d snapPositionToRail(double var1, double var3, double var5) {
        int var7 = MathHelper.floor(var1);
        int var8 = MathHelper.floor(var3);
        int var9 = MathHelper.floor(var5);
        if (AbstractRailBlock.isRail(this.world, new BlockPos(var7, var8 - 1, var9))) {
            var8--;
        }

        BlockState var10 = this.world.getBlockState(new BlockPos(var7, var8, var9));
        if (AbstractRailBlock.isRail(var10)) {
            AbstractRailBlock__Shape var11 = (AbstractRailBlock__Shape)var10.get(((AbstractRailBlock)var10.getBlock()).getShapeProperty());
            int[][] var12 = ADJACENT_RAIL_POSITIONS_BY_SHAPE[var11.getId()];
            double var13 = 0.0;
            double var15 = var7 + 0.5 + var12[0][0] * 0.5;
            double var17 = var8 + 0.0625 + var12[0][1] * 0.5;
            double var19 = var9 + 0.5 + var12[0][2] * 0.5;
            double var21 = var7 + 0.5 + var12[1][0] * 0.5;
            double var23 = var8 + 0.0625 + var12[1][1] * 0.5;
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

        BlockState var12 = this.world.getBlockState(new BlockPos(var9, var10, var11));
        if (AbstractRailBlock.isRail(var12)) {
            AbstractRailBlock__Shape var13 = (AbstractRailBlock__Shape)var12.get(((AbstractRailBlock)var12.getBlock()).getShapeProperty());
            var3 = var10;
            if (var13.isAscending()) {
                var3 = var10 + 1;
            }

            int[][] var14 = ADJACENT_RAIL_POSITIONS_BY_SHAPE[var13.getId()];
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
        } else {
            return null;
        }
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

    @Override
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

    @Override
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

