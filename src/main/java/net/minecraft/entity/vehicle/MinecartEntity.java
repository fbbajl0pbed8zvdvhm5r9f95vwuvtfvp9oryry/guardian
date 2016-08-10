package net.minecraft.entity.vehicle;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.PoweredRailBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Nameable;
import net.minecraft.world.World;

public abstract class MinecartEntity extends Entity implements Nameable {
    private static final DataAttribute<Integer> DAMAGE_WOBBLE_TICKS = SyncedData.registerSerializer(MinecartEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Integer> DAMAGE_WOBBLE_SIDE = SyncedData.registerSerializer(MinecartEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Float> DAMAGE_WOBBLE_STRENGTH = SyncedData.registerSerializer(MinecartEntity.class, DataSerializers.FLOAT);
    private static final DataAttribute<Integer> CUSTOM_BLOCK_ID = SyncedData.registerSerializer(MinecartEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Integer> CUSTOM_BLOCK_OFFSET = SyncedData.registerSerializer(MinecartEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Boolean> CUSTOM_BLOCK_PRESENT = SyncedData.registerSerializer(MinecartEntity.class, DataSerializers.BOOLEAN);
    private boolean flipped;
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

    public MinecartEntity(World world) {
        super(world);
        this.blocksBuilding = true;
        this.setSize(0.98F, 0.7F);
    }

    public static MinecartEntity create(World world, double d, double e, double f, MinecartEntity.Type type) {
        switch (type) {
            case CHEST:
                return new ChestMinecartEntity(world, d, e, f);
            case FURNACE:
                return new FurnaceMinecartEntity(world, d, e, f);
            case TNT:
                return new TntMinecartEntity(world, d, e, f);
            case SPAWNER:
                return new SpawnerMinecartEntity(world, d, e, f);
            case HOPPER:
                return new HopperMinecartEntity(world, d, e, f);
            case COMMAND_BLOCK:
                return new CommandBlockMinecartEntity(world, d, e, f);
            default:
                return new RideableMinecartEntity(world, d, e, f);
        }
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(DAMAGE_WOBBLE_TICKS, 0);
        this.syncedData.register(DAMAGE_WOBBLE_SIDE, 1);
        this.syncedData.register(DAMAGE_WOBBLE_STRENGTH, 0.0F);
        this.syncedData.register(CUSTOM_BLOCK_ID, 0);
        this.syncedData.register(CUSTOM_BLOCK_OFFSET, 6);
        this.syncedData.register(CUSTOM_BLOCK_PRESENT, false);
    }

    @Nullable
    @Override
    public Box getCollisionAgainstShape(Entity entity) {
        return entity.isPushable() ? entity.getShape() : null;
    }

    @Nullable
    @Override
    public Box getCollisionShape() {
        return null;
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    public MinecartEntity(World world, double d, double e, double f) {
        this(world);
        this.setPosition(d, e, f);
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.lastX = d;
        this.lastY = e;
        this.lastZ = f;
    }

    @Override
    public double getMountHeight() {
        return 0.0;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.world.isClient || this.removed) {
            return true;
        }

        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        this.setDamagedSwingDirection(-this.getDamagedSwingDirection());
        this.setDamagedTimer(10);
        this.markDamaged();
        this.setDamage(this.getDamage() + f * 10.0F);
        boolean bl = damageSource.getAttacker() instanceof PlayerEntity && ((PlayerEntity)damageSource.getAttacker()).abilities.creativeMode;
        if (bl || this.getDamage() > 40.0F) {
            this.yeetPassengers();
            if (bl && !this.hasCustomName()) {
                this.remove();
            } else {
                this.dropItems(damageSource);
            }
        }

        return true;
    }

    public void dropItems(DamageSource damageSource) {
        this.remove();
        if (this.world.getGameRules().getBoolean("doEntityDrops")) {
            ItemStack itemStack = new ItemStack(Items.MINECART, 1);
            if (this.hasCustomName()) {
                itemStack.setHoverName(this.getCustomName());
            }

            this.dropItem(itemStack, 0.0F);
        }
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
    public Direction getMovementDirection() {
        return this.flipped ? this.getHorizontalFacing().getOpposite().clockwiseY() : this.getHorizontalFacing().clockwiseY();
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
            MinecraftServer minecraftServer = this.world.getServer();
            int i = this.getMaxNetherPortalTime();
            if (this.inPortal) {
                if (minecraftServer.isNetherAllowed()) {
                    if (!this.isRiding() && this.portalTime++ >= i) {
                        this.portalTime = i;
                        this.portalCooldown = this.getPortalCooldown();
                        int j;
                        if (this.world.dimension.getType().getId() == -1) {
                            j = 0;
                        } else {
                            j = -1;
                        }

                        this.changeDimension(j);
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
                double d = this.x + (this.lerpX - this.x) / this.lerpSteps;
                double e = this.y + (this.lerpY - this.y) / this.lerpSteps;
                double f = this.z + (this.lerpZ - this.z) / this.lerpSteps;
                double g = MathHelper.wrapDegrees(this.lerpYaw - this.yaw);
                this.yaw = (float)(this.yaw + g / this.lerpSteps);
                this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
                this.lerpSteps--;
                this.setPosition(d, e, f);
                this.setRotation(this.yaw, this.pitch);
            } else {
                this.setPosition(this.x, this.y, this.z);
                this.setRotation(this.yaw, this.pitch);
            }
        } else {
            this.lastX = this.x;
            this.lastY = this.y;
            this.lastZ = this.z;
            if (!this.isNoGravity()) {
                this.velocityY -= 0.04F;
            }

            int l = MathHelper.floor(this.x);
            int m = MathHelper.floor(this.y);
            int n = MathHelper.floor(this.z);
            if (AbstractRailBlock.isRail(this.world, new BlockPos(l, m - 1, n))) {
                m--;
            }

            BlockPos blockPos = new BlockPos(l, m, n);
            BlockState blockState = this.world.getBlockState(blockPos);
            if (AbstractRailBlock.isRail(blockState)) {
                this.moveOnRail(blockPos, blockState);
                if (blockState.getBlock() == Blocks.ACTIVATOR_RAIL) {
                    this.onActivatorRail(l, m, n, blockState.get(PoweredRailBlock.POWERED));
                }
            } else {
                this.moveOffRail();
            }

            this.checkBlockCollisions();
            this.pitch = 0.0F;
            double h = this.lastX - this.x;
            double o = this.lastZ - this.z;
            if (h * h + o * o > 0.001) {
                this.yaw = (float)(MathHelper.fastAtan2(o, h) * 180.0 / Math.PI);
                if (this.flipped) {
                    this.yaw += 180.0F;
                }
            }

            double p = MathHelper.wrapDegrees(this.yaw - this.lastYaw);
            if (p < -170.0 || p >= 170.0) {
                this.yaw += 180.0F;
                this.flipped = !this.flipped;
            }

            this.setRotation(this.yaw, this.pitch);
            if (this.getMinecartType() == MinecartEntity.Type.RIDEABLE && this.velocityX * this.velocityX + this.velocityZ * this.velocityZ > 0.01) {
                List<Entity> list = this.world.getEntities(this, this.getShape().grown(0.2F, 0.0, 0.2F), EntityFilter.canBePushedBy(this));
                if (!list.isEmpty()) {
                    for (int q = 0; q < list.size(); q++) {
                        Entity entity = list.get(q);
                        if (!(entity instanceof PlayerEntity)
                            && !(entity instanceof IronGolemEntity)
                            && !(entity instanceof MinecartEntity)
                            && !this.hasPassengers()
                            && !entity.isRiding()) {
                            entity.startRiding(this);
                        } else {
                            entity.push(this);
                        }
                    }
                }
            } else {
                for (Entity entity2 : this.world.getEntities(this, this.getShape().grown(0.2F, 0.0, 0.2F))) {
                    if (!this.hasPassenger(entity2) && entity2.isPushable() && entity2 instanceof MinecartEntity) {
                        entity2.push(this);
                    }
                }
            }

            this.checkWaterCollisions();
        }
    }

    protected double getMaxSpeed() {
        return 0.4;
    }

    public void onActivatorRail(int i, int j, int k, boolean bl) {
    }

    protected void moveOffRail() {
        double d = this.getMaxSpeed();
        this.velocityX = MathHelper.clamp(this.velocityX, -d, d);
        this.velocityZ = MathHelper.clamp(this.velocityZ, -d, d);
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

    protected void moveOnRail(BlockPos blockPos, BlockState blockState) {
        this.fallDistance = 0.0F;
        Vec3d vec3d = this.snapPositionToRail(this.x, this.y, this.z);
        this.y = blockPos.getY();
        boolean bl = false;
        boolean bl2 = false;
        AbstractRailBlock abstractRailBlock = (AbstractRailBlock)blockState.getBlock();
        if (abstractRailBlock == Blocks.POWERED_RAIL) {
            bl = blockState.get(PoweredRailBlock.POWERED);
            bl2 = !bl;
        }

        double d = 0.0078125;
        AbstractRailBlock.Shape shape = blockState.get(abstractRailBlock.getShapeProperty());
        switch (shape) {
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

        int[][] is = ADJACENT_RAIL_POSITIONS_BY_SHAPE[shape.getId()];
        double e = is[1][0] - is[0][0];
        double f = is[1][2] - is[0][2];
        double g = Math.sqrt(e * e + f * f);
        double h = this.velocityX * e + this.velocityZ * f;
        if (h < 0.0) {
            e = -e;
            f = -f;
        }

        double i = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        if (i > 2.0) {
            i = 2.0;
        }

        this.velocityX = i * e / g;
        this.velocityZ = i * f / g;
        Entity entity = this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
        if (entity instanceof LivingEntity) {
            double j = ((LivingEntity)entity).forwardSpeed;
            if (j > 0.0) {
                double k = -Math.sin(entity.yaw * (float) (Math.PI / 180.0));
                double l = Math.cos(entity.yaw * (float) (Math.PI / 180.0));
                double m = this.velocityX * this.velocityX + this.velocityZ * this.velocityZ;
                if (m < 0.01) {
                    this.velocityX += k * 0.1;
                    this.velocityZ += l * 0.1;
                    bl2 = false;
                }
            }
        }

        if (bl2) {
            double n = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            if (n < 0.03) {
                this.velocityX *= 0.0;
                this.velocityY *= 0.0;
                this.velocityZ *= 0.0;
            } else {
                this.velocityX *= 0.5;
                this.velocityY *= 0.0;
                this.velocityZ *= 0.5;
            }
        }

        double o = blockPos.getX() + 0.5 + is[0][0] * 0.5;
        double p = blockPos.getZ() + 0.5 + is[0][2] * 0.5;
        double q = blockPos.getX() + 0.5 + is[1][0] * 0.5;
        double r = blockPos.getZ() + 0.5 + is[1][2] * 0.5;
        e = q - o;
        f = r - p;
        double s;
        if (e == 0.0) {
            this.x = blockPos.getX() + 0.5;
            s = this.z - blockPos.getZ();
        } else if (f == 0.0) {
            this.z = blockPos.getZ() + 0.5;
            s = this.x - blockPos.getX();
        } else {
            double u = this.x - o;
            double v = this.z - p;
            s = (u * e + v * f) * 2.0;
        }

        this.x = o + e * s;
        this.z = p + f * s;
        this.setPosition(this.x, this.y, this.z);
        double x = this.velocityX;
        double y = this.velocityZ;
        if (this.hasPassengers()) {
            x *= 0.75;
            y *= 0.75;
        }

        double z = this.getMaxSpeed();
        x = MathHelper.clamp(x, -z, z);
        y = MathHelper.clamp(y, -z, z);
        this.move(x, 0.0, y);
        if (is[0][1] != 0 && MathHelper.floor(this.x) - blockPos.getX() == is[0][0] && MathHelper.floor(this.z) - blockPos.getZ() == is[0][2]) {
            this.setPosition(this.x, this.y + is[0][1], this.z);
        } else if (is[1][1] != 0 && MathHelper.floor(this.x) - blockPos.getX() == is[1][0] && MathHelper.floor(this.z) - blockPos.getZ() == is[1][2]) {
            this.setPosition(this.x, this.y + is[1][1], this.z);
        }

        this.applySlowdown();
        Vec3d vec3d2 = this.snapPositionToRail(this.x, this.y, this.z);
        if (vec3d2 != null && vec3d != null) {
            double ab = (vec3d.y - vec3d2.y) * 0.05;
            i = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            if (i > 0.0) {
                this.velocityX = this.velocityX / i * (i + ab);
                this.velocityZ = this.velocityZ / i * (i + ab);
            }

            this.setPosition(this.x, vec3d2.y, this.z);
        }

        int bb = MathHelper.floor(this.x);
        int cb = MathHelper.floor(this.z);
        if (bb != blockPos.getX() || cb != blockPos.getZ()) {
            i = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.velocityX = i * (bb - blockPos.getX());
            this.velocityZ = i * (cb - blockPos.getZ());
        }

        if (bl) {
            double db = Math.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            if (db > 0.01) {
                double eb = 0.06;
                this.velocityX = this.velocityX + this.velocityX / db * 0.06;
                this.velocityZ = this.velocityZ + this.velocityZ / db * 0.06;
            } else if (shape == AbstractRailBlock.Shape.EAST_WEST) {
                if (this.world.getBlockState(blockPos.west()).isSolid()) {
                    this.velocityX = 0.02;
                } else if (this.world.getBlockState(blockPos.east()).isSolid()) {
                    this.velocityX = -0.02;
                }
            } else if (shape == AbstractRailBlock.Shape.NORTH_SOUTH) {
                if (this.world.getBlockState(blockPos.north()).isSolid()) {
                    this.velocityZ = 0.02;
                } else if (this.world.getBlockState(blockPos.south()).isSolid()) {
                    this.velocityZ = -0.02;
                }
            }
        }
    }

    protected void applySlowdown() {
        if (this.hasPassengers()) {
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
    public void setPosition(double d, double e, double f) {
        this.x = d;
        this.y = e;
        this.z = f;
        float g = this.width / 2.0F;
        float h = this.height;
        this.setShape(new Box(d - g, e, f - g, d + g, e + h, f + g));
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public Vec3d snapPositionToRailWithOffset(double d, double e, double f, double g) {
        int i = MathHelper.floor(d);
        int j = MathHelper.floor(e);
        int k = MathHelper.floor(f);
        if (AbstractRailBlock.isRail(this.world, new BlockPos(i, j - 1, k))) {
            j--;
        }

        BlockState blockState = this.world.getBlockState(new BlockPos(i, j, k));
        if (AbstractRailBlock.isRail(blockState)) {
            AbstractRailBlock.Shape shape = blockState.get(((AbstractRailBlock)blockState.getBlock()).getShapeProperty());
            e = j;
            if (shape.isAscending()) {
                e = j + 1;
            }

            int[][] is = ADJACENT_RAIL_POSITIONS_BY_SHAPE[shape.getId()];
            double h = is[1][0] - is[0][0];
            double l = is[1][2] - is[0][2];
            double m = Math.sqrt(h * h + l * l);
            h /= m;
            l /= m;
            d += h * g;
            f += l * g;
            if (is[0][1] != 0 && MathHelper.floor(d) - i == is[0][0] && MathHelper.floor(f) - k == is[0][2]) {
                e += is[0][1];
            } else if (is[1][1] != 0 && MathHelper.floor(d) - i == is[1][0] && MathHelper.floor(f) - k == is[1][2]) {
                e += is[1][1];
            }

            return this.snapPositionToRail(d, e, f);
        } else {
            return null;
        }
    }

    @Nullable
    public Vec3d snapPositionToRail(double d, double e, double f) {
        int i = MathHelper.floor(d);
        int j = MathHelper.floor(e);
        int k = MathHelper.floor(f);
        if (AbstractRailBlock.isRail(this.world, new BlockPos(i, j - 1, k))) {
            j--;
        }

        BlockState blockState = this.world.getBlockState(new BlockPos(i, j, k));
        if (AbstractRailBlock.isRail(blockState)) {
            AbstractRailBlock.Shape shape = blockState.get(((AbstractRailBlock)blockState.getBlock()).getShapeProperty());
            int[][] is = ADJACENT_RAIL_POSITIONS_BY_SHAPE[shape.getId()];
            double g = i + 0.5 + is[0][0] * 0.5;
            double h = j + 0.0625 + is[0][1] * 0.5;
            double l = k + 0.5 + is[0][2] * 0.5;
            double m = i + 0.5 + is[1][0] * 0.5;
            double n = j + 0.0625 + is[1][1] * 0.5;
            double o = k + 0.5 + is[1][2] * 0.5;
            double p = m - g;
            double q = (n - h) * 2.0;
            double r = o - l;
            double s;
            if (p == 0.0) {
                s = f - k;
            } else if (r == 0.0) {
                s = d - i;
            } else {
                double u = d - g;
                double v = f - l;
                s = (u * p + v * r) * 2.0;
            }

            d = g + p * s;
            e = h + q * s;
            f = l + r * s;
            if (q < 0.0) {
                e++;
            }

            if (q > 0.0) {
                e += 0.5;
            }

            return new Vec3d(d, e, f);
        } else {
            return null;
        }
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper, Class<?> class_) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getCullingShape() {
        Box box = this.getShape();
        return this.hasCustomDisplayBlock() ? box.expand(Math.abs(this.getDisplayBlockOffset()) / 16.0) : box;
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        if (nbtCompound.getBoolean("CustomDisplayTile")) {
            Block block;
            if (nbtCompound.contains("DisplayTile", 8)) {
                block = Block.byKey(nbtCompound.getString("DisplayTile"));
            } else {
                block = Block.byId(nbtCompound.getInt("DisplayTile"));
            }

            int i = nbtCompound.getInt("DisplayData");
            this.setDisplayBlock(block == null ? Blocks.AIR.defaultState() : block.getStateFromMetadata(i));
            this.setDisplayBlockOffset(nbtCompound.getInt("DisplayOffset"));
        }
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        if (this.hasCustomDisplayBlock()) {
            nbtCompound.putBoolean("CustomDisplayTile", true);
            BlockState blockState = this.getDisplayBlock();
            Identifier identifier = Block.REGISTRY.getKey(blockState.getBlock());
            nbtCompound.putString("DisplayTile", identifier == null ? "" : identifier.toString());
            nbtCompound.putInt("DisplayData", blockState.getBlock().getMetadataFromState(blockState));
            nbtCompound.putInt("DisplayOffset", this.getDisplayBlockOffset());
        }
    }

    @Override
    public void push(Entity entity) {
        if (!this.world.isClient) {
            if (!entity.noClip && !this.noClip) {
                if (!this.hasPassenger(entity)) {
                    double d = entity.x - this.x;
                    double e = entity.z - this.z;
                    double f = d * d + e * e;
                    if (f >= 1.0E-4F) {
                        f = MathHelper.sqrt(f);
                        d /= f;
                        e /= f;
                        double g = 1.0 / f;
                        if (g > 1.0) {
                            g = 1.0;
                        }

                        d *= g;
                        e *= g;
                        d *= 0.1F;
                        e *= 0.1F;
                        d *= 1.0F - this.pushSpeedReduction;
                        e *= 1.0F - this.pushSpeedReduction;
                        d *= 0.5;
                        e *= 0.5;
                        if (entity instanceof MinecartEntity) {
                            double h = entity.x - this.x;
                            double i = entity.z - this.z;
                            Vec3d vec3d = new Vec3d(h, 0.0, i).normalize();
                            Vec3d vec3d2 = new Vec3d(
                                    MathHelper.cos(this.yaw * (float) (Math.PI / 180.0)), 0.0, MathHelper.sin(this.yaw * (float) (Math.PI / 180.0))
                                )
                                .normalize();
                            double j = Math.abs(vec3d.dot(vec3d2));
                            if (j < 0.8F) {
                                return;
                            }

                            double k = entity.velocityX + this.velocityX;
                            double l = entity.velocityZ + this.velocityZ;
                            if (((MinecartEntity)entity).getMinecartType() == MinecartEntity.Type.FURNACE
                                && this.getMinecartType() != MinecartEntity.Type.FURNACE) {
                                this.velocityX *= 0.2F;
                                this.velocityZ *= 0.2F;
                                this.addVelocity(entity.velocityX - d, 0.0, entity.velocityZ - e);
                                entity.velocityX *= 0.95F;
                                entity.velocityZ *= 0.95F;
                            } else if (((MinecartEntity)entity).getMinecartType() != MinecartEntity.Type.FURNACE
                                && this.getMinecartType() == MinecartEntity.Type.FURNACE) {
                                entity.velocityX *= 0.2F;
                                entity.velocityZ *= 0.2F;
                                entity.addVelocity(this.velocityX + d, 0.0, this.velocityZ + e);
                                this.velocityX *= 0.95F;
                                this.velocityZ *= 0.95F;
                            } else {
                                k /= 2.0;
                                l /= 2.0;
                                this.velocityX *= 0.2F;
                                this.velocityZ *= 0.2F;
                                this.addVelocity(k - d, 0.0, l - e);
                                entity.velocityX *= 0.2F;
                                entity.velocityZ *= 0.2F;
                                entity.addVelocity(k + d, 0.0, l + e);
                            }
                        } else {
                            this.addVelocity(-d, 0.0, -e);
                            entity.addVelocity(d / 4.0, 0.0, e / 4.0);
                        }
                    }
                }
            }
        }
    }

    public void setDamage(float f) {
        this.syncedData.set(DAMAGE_WOBBLE_STRENGTH, f);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double d, double e, double f, float g, float h, int i, boolean bl) {
        this.lerpX = d;
        this.lerpY = e;
        this.lerpZ = f;
        this.lerpYaw = g;
        this.lerpPitch = h;
        this.lerpSteps = i + 2;
        this.velocityX = this.lerpVelocityX;
        this.velocityY = this.lerpVelocityY;
        this.velocityZ = this.lerpVelocityZ;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpVelocity(double d, double e, double f) {
        this.velocityX = d;
        this.velocityY = e;
        this.velocityZ = f;
        this.lerpVelocityX = this.velocityX;
        this.lerpVelocityY = this.velocityY;
        this.lerpVelocityZ = this.velocityZ;
    }

    public float getDamage() {
        return this.syncedData.get(DAMAGE_WOBBLE_STRENGTH);
    }

    public void setDamagedTimer(int i) {
        this.syncedData.set(DAMAGE_WOBBLE_TICKS, i);
    }

    public int getDamagedTimer() {
        return this.syncedData.get(DAMAGE_WOBBLE_TICKS);
    }

    public void setDamagedSwingDirection(int i) {
        this.syncedData.set(DAMAGE_WOBBLE_SIDE, i);
    }

    public int getDamagedSwingDirection() {
        return this.syncedData.get(DAMAGE_WOBBLE_SIDE);
    }

    public abstract MinecartEntity.Type getMinecartType();

    public BlockState getDisplayBlock() {
        return !this.hasCustomDisplayBlock() ? this.getDefaultDisplayBlock() : Block.deserialize(this.getSyncedData().get(CUSTOM_BLOCK_ID));
    }

    public BlockState getDefaultDisplayBlock() {
        return Blocks.AIR.defaultState();
    }

    public int getDisplayBlockOffset() {
        return !this.hasCustomDisplayBlock() ? this.getDefaultDisplayBlockOffset() : this.getSyncedData().get(CUSTOM_BLOCK_OFFSET);
    }

    public int getDefaultDisplayBlockOffset() {
        return 6;
    }

    public void setDisplayBlock(BlockState blockState) {
        this.getSyncedData().set(CUSTOM_BLOCK_ID, Block.serialize(blockState));
        this.setHasCustomDisplayBlock(true);
    }

    public void setDisplayBlockOffset(int i) {
        this.getSyncedData().set(CUSTOM_BLOCK_OFFSET, i);
        this.setHasCustomDisplayBlock(true);
    }

    public boolean hasCustomDisplayBlock() {
        return this.getSyncedData().get(CUSTOM_BLOCK_PRESENT);
    }

    public void setHasCustomDisplayBlock(boolean bl) {
        this.getSyncedData().set(CUSTOM_BLOCK_PRESENT, bl);
    }

    public enum Type {
        RIDEABLE(0, "MinecartRideable"),
        CHEST(1, "MinecartChest"),
        FURNACE(2, "MinecartFurnace"),
        TNT(3, "MinecartTNT"),
        SPAWNER(4, "MinecartSpawner"),
        HOPPER(5, "MinecartHopper"),
        COMMAND_BLOCK(6, "MinecartCommandBlock");

        private static final Map<Integer, MinecartEntity.Type> BY_INDEX = Maps.newHashMap();
        private final int index;
        private final String name;

        Type(int i, String string) {
            this.index = i;
            this.name = string;
        }

        public int getIndex() {
            return this.index;
        }

        public String getName() {
            return this.name;
        }

        @Environment(EnvType.CLIENT)
        public static MinecartEntity.Type byIndex(int i) {
            MinecartEntity.Type type = BY_INDEX.get(i);
            return type == null ? RIDEABLE : type;
        }

        static {
            for (MinecartEntity.Type type : values()) {
                BY_INDEX.put(type.getIndex(), type);
            }
        }
    }
}

