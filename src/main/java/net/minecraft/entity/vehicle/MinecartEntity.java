package net.minecraft.entity.vehicle;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.PoweredRailBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.RailShape;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public abstract class MinecartEntity extends Entity {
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

    protected MinecartEntity(EntityType<?> entityType, World world) {
        super(entityType, world);
        this.blocksBuilding = true;
    }

    protected MinecartEntity(EntityType<?> entityType, World world, double d, double e, double f) {
        this(entityType, world);
        this.setPosition(d, e, f);
        this.m_28162558(Vec3d.ZERO);
        this.lastX = d;
        this.lastY = e;
        this.lastZ = f;
    }

    public static MinecartEntity create(World world, double d, double e, double f, MinecartEntity.Type type) {
        if (type == MinecartEntity.Type.CHEST) {
            return new ChestMinecartEntity(world, d, e, f);
        } else if (type == MinecartEntity.Type.FURNACE) {
            return new FurnaceMinecartEntity(world, d, e, f);
        } else if (type == MinecartEntity.Type.TNT) {
            return new TntMinecartEntity(world, d, e, f);
        } else if (type == MinecartEntity.Type.SPAWNER) {
            return new SpawnerMinecartEntity(world, d, e, f);
        } else if (type == MinecartEntity.Type.HOPPER) {
            return new HopperMinecartEntity(world, d, e, f);
        } else {
            return type == MinecartEntity.Type.COMMAND_BLOCK ? new CommandBlockMinecartEntity(world, d, e, f) : new RideableMinecartEntity(world, d, e, f);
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
        this.syncedData.register(CUSTOM_BLOCK_ID, Block.serialize(Blocks.AIR.defaultState()));
        this.syncedData.register(CUSTOM_BLOCK_OFFSET, 6);
        this.syncedData.register(CUSTOM_BLOCK_PRESENT, false);
    }

    @Nullable
    @Override
    public Box getCollisionAgainstShape(Entity entity) {
        return entity.isPushable() ? entity.getShape() : null;
    }

    @Override
    public boolean isPushable() {
        return true;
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
            if (bl && !this.m_60429993()) {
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
            ItemStack itemStack = new ItemStack(Items.MINECART);
            if (this.m_60429993()) {
                itemStack.setHoverName(this.getCustomName());
            }

            this.dropItem(itemStack);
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

        this.m_07400438();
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
                this.m_28162558(this.m_94091929().add(0.0, -0.04, 0.0));
            }

            int i = MathHelper.floor(this.x);
            int j = MathHelper.floor(this.y);
            int k = MathHelper.floor(this.z);
            if (this.world.getBlockState(new BlockPos(i, j - 1, k)).is(BlockTags.RAILS)) {
                j--;
            }

            BlockPos blockPos = new BlockPos(i, j, k);
            BlockState blockState = this.world.getBlockState(blockPos);
            if (blockState.is(BlockTags.RAILS)) {
                this.moveOnRail(blockPos, blockState);
                if (blockState.getBlock() == Blocks.ACTIVATOR_RAIL) {
                    this.onActivatorRail(i, j, k, blockState.get(PoweredRailBlock.POWERED));
                }
            } else {
                this.moveOffRail();
            }

            this.checkBlockCollisions();
            this.pitch = 0.0F;
            double h = this.lastX - this.x;
            double l = this.lastZ - this.z;
            if (h * h + l * l > 0.001) {
                this.yaw = (float)(MathHelper.fastAtan2(l, h) * 180.0 / Math.PI);
                if (this.flipped) {
                    this.yaw += 180.0F;
                }
            }

            double m = MathHelper.wrapDegrees(this.yaw - this.lastYaw);
            if (m < -170.0 || m >= 170.0) {
                this.yaw += 180.0F;
                this.flipped = !this.flipped;
            }

            this.setRotation(this.yaw, this.pitch);
            if (this.getMinecartType() == MinecartEntity.Type.RIDEABLE && m_23572928(this.m_94091929()) > 0.01) {
                List<Entity> list = this.world.getEntities(this, this.getShape().grown(0.2F, 0.0, 0.2F), EntityFilter.canBePushedBy(this));
                if (!list.isEmpty()) {
                    for (int n = 0; n < list.size(); n++) {
                        Entity entity = list.get(n);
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

            this.checkWaterState();
        }
    }

    protected double getMaxSpeed() {
        return 0.4;
    }

    public void onActivatorRail(int i, int j, int k, boolean bl) {
    }

    protected void moveOffRail() {
        double d = this.getMaxSpeed();
        Vec3d vec3d = this.m_94091929();
        this.m_32166403(MathHelper.clamp(vec3d.x, -d, d), vec3d.y, MathHelper.clamp(vec3d.z, -d, d));
        if (this.onGround) {
            this.m_28162558(this.m_94091929().scale(0.5));
        }

        this.move(MoverType.SELF, this.m_94091929());
        if (!this.onGround) {
            this.m_28162558(this.m_94091929().scale(0.95));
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
        Vec3d vec3d2 = this.m_94091929();
        RailShape railShape = blockState.get(abstractRailBlock.getShapeProperty());
        switch (railShape) {
            case ASCENDING_EAST:
                this.m_28162558(vec3d2.add(-0.0078125, 0.0, 0.0));
                this.y++;
                break;
            case ASCENDING_WEST:
                this.m_28162558(vec3d2.add(0.0078125, 0.0, 0.0));
                this.y++;
                break;
            case ASCENDING_NORTH:
                this.m_28162558(vec3d2.add(0.0, 0.0, 0.0078125));
                this.y++;
                break;
            case ASCENDING_SOUTH:
                this.m_28162558(vec3d2.add(0.0, 0.0, -0.0078125));
                this.y++;
        }

        vec3d2 = this.m_94091929();
        int[][] is = ADJACENT_RAIL_POSITIONS_BY_SHAPE[railShape.getIndex()];
        double e = is[1][0] - is[0][0];
        double f = is[1][2] - is[0][2];
        double g = Math.sqrt(e * e + f * f);
        double h = vec3d2.x * e + vec3d2.z * f;
        if (h < 0.0) {
            e = -e;
            f = -f;
        }

        double i = Math.min(2.0, Math.sqrt(m_23572928(vec3d2)));
        vec3d2 = new Vec3d(i * e / g, vec3d2.y, i * f / g);
        this.m_28162558(vec3d2);
        Entity entity = this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
        if (entity instanceof PlayerEntity) {
            double j = ((PlayerEntity)entity).forwardSpeed;
            if (j > 0.0) {
                double k = -Math.sin(entity.yaw * (float) (Math.PI / 180.0));
                double l = Math.cos(entity.yaw * (float) (Math.PI / 180.0));
                Vec3d vec3d3 = this.m_94091929();
                double m = m_23572928(vec3d3);
                if (m < 0.01) {
                    this.m_28162558(vec3d3.add(k * 0.1, 0.0, l * 0.1));
                    bl2 = false;
                }
            }
        }

        if (bl2) {
            double n = Math.sqrt(m_23572928(this.m_94091929()));
            if (n < 0.03) {
                this.m_28162558(Vec3d.ZERO);
            } else {
                this.m_28162558(this.m_94091929().m_17023014(0.5, 0.0, 0.5));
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
        double x = this.hasPassengers() ? 0.75 : 1.0;
        double y = this.getMaxSpeed();
        vec3d2 = this.m_94091929();
        this.move(MoverType.SELF, new Vec3d(MathHelper.clamp(x * vec3d2.x, -y, y), 0.0, MathHelper.clamp(x * vec3d2.z, -y, y)));
        if (is[0][1] != 0 && MathHelper.floor(this.x) - blockPos.getX() == is[0][0] && MathHelper.floor(this.z) - blockPos.getZ() == is[0][2]) {
            this.setPosition(this.x, this.y + is[0][1], this.z);
        } else if (is[1][1] != 0 && MathHelper.floor(this.x) - blockPos.getX() == is[1][0] && MathHelper.floor(this.z) - blockPos.getZ() == is[1][2]) {
            this.setPosition(this.x, this.y + is[1][1], this.z);
        }

        this.applySlowdown();
        Vec3d vec3d4 = this.snapPositionToRail(this.x, this.y, this.z);
        if (vec3d4 != null && vec3d != null) {
            double z = (vec3d.y - vec3d4.y) * 0.05;
            Vec3d vec3d5 = this.m_94091929();
            double ab = Math.sqrt(m_23572928(vec3d5));
            if (ab > 0.0) {
                this.m_28162558(vec3d5.m_17023014((ab + z) / ab, 1.0, (ab + z) / ab));
            }

            this.setPosition(this.x, vec3d4.y, this.z);
        }

        int bb = MathHelper.floor(this.x);
        int cb = MathHelper.floor(this.z);
        if (bb != blockPos.getX() || cb != blockPos.getZ()) {
            Vec3d vec3d6 = this.m_94091929();
            double db = Math.sqrt(m_23572928(vec3d6));
            this.m_32166403(db * (bb - blockPos.getX()), vec3d6.y, db * (cb - blockPos.getZ()));
        }

        if (bl) {
            Vec3d vec3d7 = this.m_94091929();
            double eb = Math.sqrt(m_23572928(vec3d7));
            if (eb > 0.01) {
                double fb = 0.06;
                this.m_28162558(vec3d7.add(vec3d7.x / eb * 0.06, 0.0, vec3d7.z / eb * 0.06));
            } else {
                Vec3d vec3d8 = this.m_94091929();
                double gb = vec3d8.x;
                double hb = vec3d8.z;
                if (railShape == RailShape.EAST_WEST) {
                    if (this.m_15265773(blockPos.west())) {
                        gb = 0.02;
                    } else if (this.m_15265773(blockPos.east())) {
                        gb = -0.02;
                    }
                } else {
                    if (railShape != RailShape.NORTH_SOUTH) {
                        return;
                    }

                    if (this.m_15265773(blockPos.north())) {
                        hb = 0.02;
                    } else if (this.m_15265773(blockPos.south())) {
                        hb = -0.02;
                    }
                }

                this.m_32166403(gb, vec3d8.y, hb);
            }
        }
    }

    private boolean m_15265773(BlockPos blockPos) {
        return this.world.getBlockState(blockPos).isSolid(this.world, blockPos);
    }

    protected void applySlowdown() {
        double d = this.hasPassengers() ? 0.997 : 0.96;
        this.m_28162558(this.m_94091929().m_17023014(d, 0.0, d));
    }

    @Nullable
    public Vec3d snapPositionToRail(double d, double e, double f) {
        int i = MathHelper.floor(d);
        int j = MathHelper.floor(e);
        int k = MathHelper.floor(f);
        if (this.world.getBlockState(new BlockPos(i, j - 1, k)).is(BlockTags.RAILS)) {
            j--;
        }

        BlockState blockState = this.world.getBlockState(new BlockPos(i, j, k));
        if (blockState.is(BlockTags.RAILS)) {
            RailShape railShape = blockState.get(((AbstractRailBlock)blockState.getBlock()).getShapeProperty());
            int[][] is = ADJACENT_RAIL_POSITIONS_BY_SHAPE[railShape.getIndex()];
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

    @Nullable
    @Environment(EnvType.CLIENT)
    public Vec3d snapPositionToRailWithOffset(double d, double e, double f, double g) {
        int i = MathHelper.floor(d);
        int j = MathHelper.floor(e);
        int k = MathHelper.floor(f);
        if (this.world.getBlockState(new BlockPos(i, j - 1, k)).is(BlockTags.RAILS)) {
            j--;
        }

        BlockState blockState = this.world.getBlockState(new BlockPos(i, j, k));
        if (blockState.is(BlockTags.RAILS)) {
            RailShape railShape = blockState.get(((AbstractRailBlock)blockState.getBlock()).getShapeProperty());
            e = j;
            if (railShape.isAscending()) {
                e = j + 1;
            }

            int[][] is = ADJACENT_RAIL_POSITIONS_BY_SHAPE[railShape.getIndex()];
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

    @Environment(EnvType.CLIENT)
    @Override
    public Box getCullingShape() {
        Box box = this.getShape();
        return this.hasCustomDisplayBlock() ? box.expand(Math.abs(this.getDisplayBlockOffset()) / 16.0) : box;
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        if (nbtCompound.getBoolean("CustomDisplayTile")) {
            this.setDisplayBlock(NbtUtils.readBlockState(nbtCompound.getCompound("DisplayState")));
            this.setDisplayBlockOffset(nbtCompound.getInt("DisplayOffset"));
        }
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        if (this.hasCustomDisplayBlock()) {
            nbtCompound.putBoolean("CustomDisplayTile", true);
            nbtCompound.put("DisplayState", NbtUtils.writeBlockState(this.getDisplayBlock()));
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

                            Vec3d vec3d3 = this.m_94091929();
                            Vec3d vec3d4 = entity.m_94091929();
                            if (((MinecartEntity)entity).getMinecartType() == MinecartEntity.Type.FURNACE
                                && this.getMinecartType() != MinecartEntity.Type.FURNACE) {
                                this.m_28162558(vec3d3.m_17023014(0.2, 1.0, 0.2));
                                this.addVelocity(vec3d4.x - d, 0.0, vec3d4.z - e);
                                entity.m_28162558(vec3d4.m_17023014(0.95, 1.0, 0.95));
                            } else if (((MinecartEntity)entity).getMinecartType() != MinecartEntity.Type.FURNACE
                                && this.getMinecartType() == MinecartEntity.Type.FURNACE) {
                                entity.m_28162558(vec3d4.m_17023014(0.2, 1.0, 0.2));
                                entity.addVelocity(vec3d3.x + d, 0.0, vec3d3.z + e);
                                this.m_28162558(vec3d3.m_17023014(0.95, 1.0, 0.95));
                            } else {
                                double k = (vec3d4.x + vec3d3.x) / 2.0;
                                double l = (vec3d4.z + vec3d3.z) / 2.0;
                                this.m_28162558(vec3d3.m_17023014(0.2, 1.0, 0.2));
                                this.addVelocity(k - d, 0.0, l - e);
                                entity.m_28162558(vec3d4.m_17023014(0.2, 1.0, 0.2));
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
        this.m_32166403(this.lerpVelocityX, this.lerpVelocityY, this.lerpVelocityZ);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpVelocity(double d, double e, double f) {
        this.lerpVelocityX = d;
        this.lerpVelocityY = e;
        this.lerpVelocityZ = f;
        this.m_32166403(this.lerpVelocityX, this.lerpVelocityY, this.lerpVelocityZ);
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

    @Override
    public Packet<?> m_00781305() {
        return new AddEntityS2CPacket(this);
    }

    public enum Type {
        RIDEABLE,
        CHEST,
        FURNACE,
        TNT,
        SPAWNER,
        HOPPER,
        COMMAND_BLOCK;
    }
}

