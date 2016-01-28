package net.minecraft.entity.vehicle;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.PlanksBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.ProjectileDamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.water.WaterMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.c2s.play.BoatPaddleC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class BoatEntity extends Entity {
    private static final DataAttribute<Integer> DAMAGE_WOBBLE_TICKS = SyncedData.registerSerializer(BoatEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Integer> DAMAGE_WOBBLE_SIDE = SyncedData.registerSerializer(BoatEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Float> DAMAGE_WOBBLE_STRENGTH = SyncedData.registerSerializer(BoatEntity.class, DataSerializers.FLOAT);
    private static final DataAttribute<Integer> BOAT_TYPE = SyncedData.registerSerializer(BoatEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Boolean>[] LEFT_PADDLE_MOVING = new DataAttribute[]{
        SyncedData.registerSerializer(BoatEntity.class, DataSerializers.BOOLEAN), SyncedData.registerSerializer(BoatEntity.class, DataSerializers.BOOLEAN)
    };
    private float[] paddlePhases = new float[2];
    private float velocityDecay;
    private float ticksUnderwater;
    private float yawVelocity;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYaw;
    private double lerpPitch;
    private boolean inputLeft;
    private boolean inputRight;
    private boolean inputUp;
    private boolean inputDown;
    private double waterLevel;
    private float nearbySlipperiness;
    private BoatEntity.Status location;
    private BoatEntity.Status lastLocation;
    private double fallVelocity;

    public BoatEntity(World world) {
        super(world);
        this.blocksBuilding = true;
        this.setSize(1.375F, 0.5625F);
    }

    public BoatEntity(World world, double d, double e, double f) {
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
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected void registerSyncedData() {
        this.syncedData.register(DAMAGE_WOBBLE_TICKS, 0);
        this.syncedData.register(DAMAGE_WOBBLE_SIDE, 1);
        this.syncedData.register(DAMAGE_WOBBLE_STRENGTH, 0.0F);
        this.syncedData.register(BOAT_TYPE, BoatEntity.Type.OAK.ordinal());

        for (int i = 0; i < LEFT_PADDLE_MOVING.length; i++) {
            this.syncedData.register(LEFT_PADDLE_MOVING[i], false);
        }
    }

    @Override
    public Box getCollisionAgainstShape(Entity entity) {
        return entity.getShape();
    }

    @Override
    public Box getCollisionShape() {
        return this.getShape();
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    @Override
    public double getMountHeight() {
        return -0.1;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if (this.world.isClient || this.removed) {
            return true;
        }

        if (damageSource instanceof ProjectileDamageSource && damageSource.getAttacker() != null && this.hasPassenger(damageSource.getAttacker())) {
            return false;
        }

        this.setDamagedSwingDirection(-this.getDamagedSwingDirection());
        this.setDamagedTimer(10);
        this.setDamage(this.getDamage() + f * 10.0F);
        this.markDamaged();
        boolean bl = damageSource.getAttacker() instanceof PlayerEntity && ((PlayerEntity)damageSource.getAttacker()).abilities.creativeMode;
        if (bl || this.getDamage() > 40.0F) {
            if (!bl && this.world.getGameRules().getBoolean("doEntityDrops")) {
                this.dropItem(this.asItem(), 1, 0.0F);
            }

            this.remove();
        }

        return true;
    }

    @Override
    public void push(Entity entity) {
        if (entity instanceof BoatEntity) {
            if (entity.getShape().minY < this.getShape().maxY) {
                super.push(entity);
            }
        } else if (entity.getShape().minY <= this.getShape().minY) {
            super.push(entity);
        }
    }

    public Item asItem() {
        switch (this.getType()) {
            case OAK:
            default:
                return Items.BOAT;
            case SPRUCE:
                return Items.SPRUCE_BOAT;
            case BIRCH:
                return Items.BIRCH_BOAT;
            case JUNGLE:
                return Items.JUNGLE_BOAT;
            case ACACIA:
                return Items.ACACIA_BOAT;
            case DARK_OAK:
                return Items.DARK_OAK_BOAT;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void animateDamage() {
        this.setDamagedSwingDirection(-this.getDamagedSwingDirection());
        this.setDamagedTimer(10);
        this.setDamage(this.getDamage() * 11.0F);
    }

    @Override
    public boolean hasCollision() {
        return !this.removed;
    }

    @Override
    public Direction getMovementDirection() {
        return this.getHorizontalFacing().clockwiseY();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double d, double e, double f, float g, float h, int i, boolean bl) {
        this.lerpX = d;
        this.lerpY = e;
        this.lerpZ = f;
        this.lerpYaw = g;
        this.lerpPitch = h;
        this.lerpSteps = i;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpVelocity(double d, double e, double f) {
    }

    @Override
    public void tick() {
        this.lastLocation = this.location;
        this.location = this.checkLocation();
        if (this.location != BoatEntity.Status.UNDER_WATER && this.location != BoatEntity.Status.UNDER_FLOWING_WATER) {
            this.ticksUnderwater = 0.0F;
        } else {
            this.ticksUnderwater++;
        }

        if (!this.world.isClient && this.ticksUnderwater >= 60.0F) {
            this.yeetPassengers();
        }

        if (this.getDamagedTimer() > 0) {
            this.setDamagedTimer(this.getDamagedTimer() - 1);
        }

        if (this.getDamage() > 0.0F) {
            this.setDamage(this.getDamage() - 1.0F);
        }

        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        super.tick();
        if (this.isLogicalSideForUpdatingMovement()) {
            this.lerpSteps = 0;
        } else {
            this.updatePositionAndRotation();
        }

        if (this.isLogicalSideForUpdatingMovement()) {
            if (this.getPassengers().size() == 0 || !(this.getPassengers().get(0) instanceof PlayerEntity)) {
                this.setPaddleMovings(false, false);
            }

            this.updateVelocity();
            if (this.world.isClient) {
                this.updatePaddles();
                this.world.sendPacketToServer(new BoatPaddleC2SPacket(this.getPaddleState(0), this.getPaddleState(1)));
            }

            this.move(this.velocityX, this.velocityY, this.velocityZ);
        }

        for (int i = 0; i <= 1; i++) {
            if (this.getPaddleState(i)) {
                this.paddlePhases[i] = (float)(this.paddlePhases[i] + 0.01);
            } else {
                this.paddlePhases[i] = 0.0F;
            }
        }

        this.checkBlockCollisions();
        List<Entity> list = this.world.getEntities(this, this.getShape().grown(0.2F, -0.01F, 0.2F), EntityFilter.canBePushedBy(this));
        if (!list.isEmpty()) {
            double d = this.velocityX * this.velocityX + this.velocityZ * this.velocityZ + 5.0;
            boolean bl = !this.world.isClient && !(this.getControllingPassenger() instanceof PlayerEntity);

            for (int j = 0; j < list.size(); j++) {
                Entity entity = list.get(j);
                if (!entity.hasPassenger(this)) {
                    if (bl
                        && this.getPassengers().size() < 2
                        && !entity.isRiding()
                        && entity.width < this.width
                        && entity instanceof LivingEntity
                        && !(entity instanceof WaterMobEntity)
                        && !(entity instanceof PlayerEntity)) {
                        entity.startRiding(this);
                    } else {
                        this.push(entity);
                    }
                }
            }
        }
    }

    private void updatePositionAndRotation() {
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
        }
    }

    public void setPaddleMovings(boolean bl, boolean bl2) {
        this.syncedData.set(LEFT_PADDLE_MOVING[0], bl);
        this.syncedData.set(LEFT_PADDLE_MOVING[1], bl2);
    }

    private BoatEntity.Status checkLocation() {
        BoatEntity.Status status = this.getUnderwaterLocation();
        if (status != null) {
            this.waterLevel = this.getShape().maxY;
            return status;
        } else if (this.checkBoatInWater()) {
            return BoatEntity.Status.IN_WATER;
        } else {
            float f = this.getNearbySlipperiness();
            if (f > 0.0F) {
                this.nearbySlipperiness = f;
                return BoatEntity.Status.ON_LAND;
            } else {
                return BoatEntity.Status.IN_AIR;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public float interpolatePaddlePhase(int i, float f) {
        return this.getPaddleState(i) ? (float)MathHelper.clampedLerp(this.paddlePhases[i] - 0.01, this.paddlePhases[i], f) : 0.0F;
    }

    public float getWaterHeightBelow() {
        Box box = this.getShape();
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.ceil(box.maxX);
        int k = MathHelper.floor(box.maxY);
        int l = MathHelper.ceil(box.maxY - this.fallVelocity);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.ceil(box.maxZ);
        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

        try {
            label84:
            for (int o = k; o < l; o++) {
                float f = 0.0F;

                for (int p = i; p < j; p++) {
                    for (int q = m; q < n; q++) {
                        pooledMutable.m_68581797(p, o, q);
                        BlockState blockState = this.world.getBlockState(pooledMutable);
                        if (blockState.getMaterial() == Material.WATER) {
                            f = Math.max(f, m_84049960(blockState, this.world, pooledMutable));
                        }

                        if (f >= 1.0F) {
                            continue label84;
                        }
                    }
                }

                if (f < 1.0F) {
                    return pooledMutable.getY() + f;
                }
            }

            return l + 1;
        } finally {
            pooledMutable.release();
        }
    }

    public float getNearbySlipperiness() {
        Box box = this.getShape();
        Box box2 = new Box(box.minX, box.minY - 0.001, box.minZ, box.maxX, box.minY, box.maxZ);
        int i = MathHelper.floor(box2.minX) - 1;
        int j = MathHelper.ceil(box2.maxX) + 1;
        int k = MathHelper.floor(box2.minY) - 1;
        int l = MathHelper.ceil(box2.maxY) + 1;
        int m = MathHelper.floor(box2.minZ) - 1;
        int n = MathHelper.ceil(box2.maxZ) + 1;
        List<Box> list = Lists.newArrayList();
        float f = Float.MAX_VALUE;
        int o = 0;
        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

        try {
            for (int p = i; p < j; p++) {
                for (int q = m; q < n; q++) {
                    int r = (p != i && p != j - 1 ? 0 : 1) + (q != m && q != n - 1 ? 0 : 1);
                    if (r != 2) {
                        for (int s = k; s < l; s++) {
                            if (r <= 0 || s != k && s != l - 1) {
                                pooledMutable.m_68581797(p, s, q);
                                BlockState blockState = this.world.getBlockState(pooledMutable);
                                blockState.addCollisions(this.world, pooledMutable, box2, list, this);
                                if (!list.isEmpty()) {
                                    f += Math.min(blockState.getBlock().slipperiness, f);
                                    o++;
                                }

                                list.clear();
                            }
                        }
                    }
                }
            }
        } finally {
            pooledMutable.release();
        }

        return f == Float.MAX_VALUE ? 0.0F : f / o;
    }

    private boolean checkBoatInWater() {
        Box box = this.getShape();
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.ceil(box.maxX);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.ceil(box.minY + 0.001);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.ceil(box.maxZ);
        boolean bl = false;
        this.waterLevel = Double.MIN_VALUE;
        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

        try {
            for (int o = i; o < j; o++) {
                for (int p = k; p < l; p++) {
                    for (int q = m; q < n; q++) {
                        pooledMutable.m_68581797(o, p, q);
                        BlockState blockState = this.world.getBlockState(pooledMutable);
                        if (blockState.getMaterial() == Material.WATER) {
                            float f = m_08161443(blockState, this.world, pooledMutable);
                            this.waterLevel = Math.max(f, this.waterLevel);
                            bl |= box.minY < f;
                        }
                    }
                }
            }
        } finally {
            pooledMutable.release();
        }

        return bl;
    }

    private BoatEntity.Status getUnderwaterLocation() {
        Box box = this.getShape();
        double d = box.maxY + 0.001;
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.ceil(box.maxX);
        int k = MathHelper.floor(box.maxY);
        int l = MathHelper.ceil(d);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.ceil(box.maxZ);
        boolean bl = false;
        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

        try {
            for (int o = i; o < j; o++) {
                for (int p = k; p < l; p++) {
                    for (int q = m; q < n; q++) {
                        pooledMutable.m_68581797(o, p, q);
                        BlockState blockState = this.world.getBlockState(pooledMutable);
                        if (blockState.getMaterial() == Material.WATER && d < m_08161443(blockState, this.world, pooledMutable)) {
                            if (blockState.get(LiquidBlock.LEVEL) != 0) {
                                return BoatEntity.Status.UNDER_FLOWING_WATER;
                            }

                            bl = true;
                        }
                    }
                }
            }
        } finally {
            pooledMutable.release();
        }

        return bl ? BoatEntity.Status.UNDER_WATER : null;
    }

    public static float m_84049960(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        int i = blockState.get(LiquidBlock.LEVEL);
        return (i & 7) == 0 && worldView.getBlockState(blockPos.up()).getMaterial() == Material.WATER ? 1.0F : 1.0F - LiquidBlock.getHeightLoss(i);
    }

    public static float m_08161443(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockPos.getY() + m_84049960(blockState, worldView, blockPos);
    }

    private void updateVelocity() {
        double d = -0.04F;
        double e = d;
        double f = 0.0;
        this.velocityDecay = 0.05F;
        if (this.lastLocation == BoatEntity.Status.IN_AIR && this.location != BoatEntity.Status.IN_AIR && this.location != BoatEntity.Status.ON_LAND) {
            this.waterLevel = this.getShape().minY + this.height;
            this.setPosition(this.x, this.getWaterHeightBelow() - this.height + 0.101, this.z);
            this.velocityY = 0.0;
            this.fallVelocity = 0.0;
            this.location = BoatEntity.Status.IN_WATER;
        } else {
            if (this.location == BoatEntity.Status.IN_WATER) {
                f = (this.waterLevel - this.getShape().minY) / this.height;
                this.velocityDecay = 0.9F;
            } else if (this.location == BoatEntity.Status.UNDER_FLOWING_WATER) {
                e = -7.0E-4;
                this.velocityDecay = 0.9F;
            } else if (this.location == BoatEntity.Status.UNDER_WATER) {
                f = 0.01F;
                this.velocityDecay = 0.45F;
            } else if (this.location == BoatEntity.Status.IN_AIR) {
                this.velocityDecay = 0.9F;
            } else if (this.location == BoatEntity.Status.ON_LAND) {
                this.velocityDecay = this.nearbySlipperiness;
                if (this.getControllingPassenger() instanceof PlayerEntity) {
                    this.nearbySlipperiness /= 2.0F;
                }
            }

            this.velocityX = this.velocityX * this.velocityDecay;
            this.velocityZ = this.velocityZ * this.velocityDecay;
            this.yawVelocity = this.yawVelocity * this.velocityDecay;
            this.velocityY += e;
            if (f > 0.0) {
                double g = 0.65;
                this.velocityY += f * (-d / 0.65);
                double h = 0.75;
                this.velocityY *= 0.75;
            }
        }
    }

    private void updatePaddles() {
        if (this.hasPassengers()) {
            float f = 0.0F;
            if (this.inputLeft) {
                this.yawVelocity += -1.0F;
            }

            if (this.inputRight) {
                this.yawVelocity++;
            }

            if (this.inputRight != this.inputLeft && !this.inputUp && !this.inputDown) {
                f += 0.005F;
            }

            this.yaw = this.yaw + this.yawVelocity;
            if (this.inputUp) {
                f += 0.04F;
            }

            if (this.inputDown) {
                f -= 0.005F;
            }

            this.velocityX = this.velocityX + MathHelper.sin(-this.yaw * (float) (Math.PI / 180.0)) * f;
            this.velocityZ = this.velocityZ + MathHelper.cos(this.yaw * (float) (Math.PI / 180.0)) * f;
            this.setPaddleMovings(this.inputRight || this.inputUp, this.inputLeft || this.inputUp);
        }
    }

    @Override
    public void updateRiderPositon(Entity entity) {
        if (this.hasPassenger(entity)) {
            float f = 0.0F;
            float g = (float)((this.removed ? 0.01F : this.getMountHeight()) + entity.getRideHeight());
            if (this.getPassengers().size() > 1) {
                int i = this.getPassengers().indexOf(entity);
                if (i == 0) {
                    f = 0.2F;
                } else {
                    f = -0.6F;
                }

                if (entity instanceof AnimalEntity) {
                    f = (float)(f + 0.2);
                }
            }

            Vec3d vec3d = new Vec3d(f, 0.0, 0.0).rotateY(-this.yaw * (float) (Math.PI / 180.0) - (float) (Math.PI / 2));
            entity.setPosition(this.x + vec3d.x, this.y + g, this.z + vec3d.z);
            entity.yaw = entity.yaw + this.yawVelocity;
            entity.setHeadYaw(entity.getHeadYaw() + this.yawVelocity);
            this.copyEntityData(entity);
            if (entity instanceof AnimalEntity && this.getPassengers().size() > 1) {
                int j = entity.getNetworkId() % 2 == 0 ? 90 : 270;
                entity.setBodyYaw(((AnimalEntity)entity).bodyYaw + j);
                entity.setHeadYaw(entity.getHeadYaw() + j);
            }
        }
    }

    protected void copyEntityData(Entity entity) {
        entity.setBodyYaw(this.yaw);
        float f = MathHelper.wrapDegrees(entity.yaw - this.yaw);
        float g = MathHelper.clamp(f, -105.0F, 105.0F);
        entity.lastYaw += g - f;
        entity.yaw += g - f;
        entity.setHeadYaw(entity.yaw);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void onPassengerLookAround(Entity entity) {
        this.copyEntityData(entity);
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putString("Type", this.getType().getKey());
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        if (nbtCompound.contains("Type", 8)) {
            this.setType(BoatEntity.Type.byKey(nbtCompound.getString("Type")));
        }
    }

    @Override
    public boolean interact(PlayerEntity playerEntity, ItemStack itemStack, InteractionHand interactionHand) {
        if (!this.world.isClient && !playerEntity.isSneaking() && this.ticksUnderwater < 60.0F) {
            playerEntity.startRiding(this);
        }

        return true;
    }

    @Override
    protected void checkFallDamage(double d, boolean bl, BlockState blockState, BlockPos blockPos) {
        this.fallVelocity = this.velocityY;
        if (!this.isRiding()) {
            if (bl) {
                if (this.fallDistance > 3.0F) {
                    if (this.location != BoatEntity.Status.ON_LAND) {
                        this.fallDistance = 0.0F;
                        return;
                    }

                    this.takeFallDamage(this.fallDistance, 1.0F);
                    if (!this.world.isClient && !this.removed) {
                        this.remove();
                        if (this.world.getGameRules().getBoolean("doEntityDrops")) {
                            for (int i = 0; i < 3; i++) {
                                this.dropItem(new ItemStack(Item.byBlock(Blocks.PLANKS), 1, this.getType().getId()), 0.0F);
                            }

                            for (int j = 0; j < 2; j++) {
                                this.dropItem(Items.STICK, 1, 0.0F);
                            }
                        }
                    }
                }

                this.fallDistance = 0.0F;
            } else if (this.world.getBlockState(new BlockPos(this).down()).getMaterial() != Material.WATER && d < 0.0) {
                this.fallDistance = (float)(this.fallDistance - d);
            }
        }
    }

    public boolean getPaddleState(int i) {
        return this.syncedData.get(LEFT_PADDLE_MOVING[i]) && this.getControllingPassenger() != null;
    }

    public void setDamage(float f) {
        this.syncedData.set(DAMAGE_WOBBLE_STRENGTH, f);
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

    public void setType(BoatEntity.Type type) {
        this.syncedData.set(BOAT_TYPE, type.ordinal());
    }

    public BoatEntity.Type getType() {
        return BoatEntity.Type.byId(this.syncedData.get(BOAT_TYPE));
    }

    @Override
    protected boolean canAddPassenger(Entity entity) {
        return this.getPassengers().size() < 2;
    }

    @Override
    public Entity getControllingPassenger() {
        List<Entity> list = this.getPassengers();
        return list.isEmpty() ? null : list.get(0);
    }

    @Environment(EnvType.CLIENT)
    public void setInput(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        this.inputLeft = bl;
        this.inputRight = bl2;
        this.inputUp = bl3;
        this.inputDown = bl4;
    }

    public enum Status {
        IN_WATER,
        UNDER_WATER,
        UNDER_FLOWING_WATER,
        ON_LAND,
        IN_AIR;
    }

    public enum Type {
        OAK(PlanksBlock.Variant.OAK.getId(), "oak"),
        SPRUCE(PlanksBlock.Variant.SPRUCE.getId(), "spruce"),
        BIRCH(PlanksBlock.Variant.BIRCH.getId(), "birch"),
        JUNGLE(PlanksBlock.Variant.JUNGLE.getId(), "jungle"),
        ACACIA(PlanksBlock.Variant.ACACIA.getId(), "acacia"),
        DARK_OAK(PlanksBlock.Variant.DARK_OAK.getId(), "dark_oak");

        private final String key;
        private final int id;

        Type(int i, String string) {
            this.key = string;
            this.id = i;
        }

        public String getKey() {
            return this.key;
        }

        public int getId() {
            return this.id;
        }

        @Override
        public String toString() {
            return this.key;
        }

        public static BoatEntity.Type byId(int i) {
            if (i < 0 || i >= values().length) {
                i = 0;
            }

            return values()[i];
        }

        public static BoatEntity.Type byKey(String string) {
            for (int i = 0; i < values().length; i++) {
                if (values()[i].getKey().equals(string)) {
                    return values()[i];
                }
            }

            return values()[0];
        }
    }
}

