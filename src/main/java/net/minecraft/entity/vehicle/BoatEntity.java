package net.minecraft.entity.vehicle;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LilyPadBlock;
import net.minecraft.block.shape.BooleanOp;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.ProjectileDamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.water.WaterMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.BoatPaddleC2SPacket;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class BoatEntity extends Entity {
    private static final DataAttribute<Integer> DAMAGE_WOBBLE_TICKS = SyncedData.registerSerializer(BoatEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Integer> DAMAGE_WOBBLE_SIDE = SyncedData.registerSerializer(BoatEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Float> DAMAGE_WOBBLE_STRENGTH = SyncedData.registerSerializer(BoatEntity.class, DataSerializers.FLOAT);
    private static final DataAttribute<Integer> BOAT_TYPE = SyncedData.registerSerializer(BoatEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Boolean> LEFT_PADDLE_MOVING = SyncedData.registerSerializer(BoatEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Boolean> RIGHT_PADDLE_MOVING = SyncedData.registerSerializer(BoatEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Integer> BUBBLE_WOBBLE_TICKS = SyncedData.registerSerializer(BoatEntity.class, DataSerializers.INTEGER);
    private final float[] paddlePhases = new float[2];
    private float velocityDecay;
    private float ticksUnderwater;
    private float yawVelocity;
    private int lerpSteps;
    private double lerpPitch;
    private double lerpX;
    private double lerpYaw;
    private double lerpY;
    private double lerpZ;
    private boolean inputDown;
    private boolean inputRight;
    private boolean inputUp;
    private boolean inputLeft;
    private double waterLevel;
    private float nearbySlipperiness;
    private BoatEntity.Status location;
    private BoatEntity.Status lastLocation;
    private double fallVelocity;
    private boolean onBubbleColumnSurface;
    private boolean bubbleColumnIsDrag;
    private float bubbleWobbleStrength;
    private float bubbleWobble;
    private float lastBubbleWobble;

    public BoatEntity(EntityType<? extends BoatEntity> entityType, World world) {
        super(entityType, world);
        this.blocksBuilding = true;
    }

    public BoatEntity(World world, double d, double e, double f) {
        this(EntityType.BOAT, world);
        this.setPosition(d, e, f);
        this.m_28162558(Vec3d.ZERO);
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
        this.syncedData.register(LEFT_PADDLE_MOVING, false);
        this.syncedData.register(RIGHT_PADDLE_MOVING, false);
        this.syncedData.register(BUBBLE_WOBBLE_TICKS, 0);
    }

    @Nullable
    @Override
    public Box getCollisionAgainstShape(Entity entity) {
        return entity.isPushable() ? entity.getShape() : null;
    }

    @Nullable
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
            if (!bl && this.world.getGameRules().getBoolean(GameRules.DO_ENTITY_DROPS)) {
                this.dropItem(this.asItem());
            }

            this.remove();
        }

        return true;
    }

    @Override
    public void onBubbleColumnSurfaceCollision(boolean bl) {
        if (!this.world.isClient) {
            this.onBubbleColumnSurface = true;
            this.bubbleColumnIsDrag = bl;
            if (this.getBubbleWobbleTicks() == 0) {
                this.setBubbleWobbleTicks(60);
            }
        }

        this.world.addParticle(ParticleTypes.SPLASH, this.x + this.random.nextFloat(), this.y + 0.7, this.z + this.random.nextFloat(), 0.0, 0.0, 0.0);
        if (this.random.nextInt(20) == 0) {
            this.world.playSound(this.x, this.y, this.z, this.getSplashSound(), this.getSoundCategory(), 1.0F, 0.8F + 0.4F * this.random.nextFloat(), false);
        }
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
                return Items.OAK_BOAT;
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
        this.lerpPitch = d;
        this.lerpX = e;
        this.lerpYaw = f;
        this.lerpY = g;
        this.lerpZ = h;
        this.lerpSteps = 10;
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
        this.updatePositionAndRotation();
        if (this.isLogicalSideForUpdatingMovement()) {
            if (this.getPassengers().isEmpty() || !(this.getPassengers().get(0) instanceof PlayerEntity)) {
                this.setPaddleMovings(false, false);
            }

            this.updateVelocity();
            if (this.world.isClient) {
                this.updatePaddles();
                this.world.sendPacketToServer(new BoatPaddleC2SPacket(this.getPaddleState(0), this.getPaddleState(1)));
            }

            this.move(MoverType.SELF, this.m_94091929());
        } else {
            this.m_28162558(Vec3d.ZERO);
        }

        this.handleBubbleColumn();

        for (int i = 0; i <= 1; i++) {
            if (this.getPaddleState(i)) {
                if (!this.isSilent()
                    && this.paddlePhases[i] % (float) (Math.PI * 2) <= (float) (Math.PI / 4)
                    && (this.paddlePhases[i] + (float) (Math.PI / 8)) % (float) (Math.PI * 2) >= (float) (Math.PI / 4)) {
                    SoundEvent soundEvent = this.getPaddleSoundEvent();
                    if (soundEvent != null) {
                        Vec3d vec3d = this.getRotationVec(1.0F);
                        double d = i == 1 ? -vec3d.z : vec3d.z;
                        double e = i == 1 ? vec3d.x : -vec3d.x;
                        this.world
                            .playSound(null, this.x + d, this.y, this.z + e, soundEvent, this.getSoundCategory(), 1.0F, 0.8F + 0.4F * this.random.nextFloat());
                    }
                }

                this.paddlePhases[i] = (float)(this.paddlePhases[i] + (float) (Math.PI / 8));
            } else {
                this.paddlePhases[i] = 0.0F;
            }
        }

        this.checkBlockCollisions();
        List<Entity> list = this.world.getEntities(this, this.getShape().grown(0.2F, -0.01F, 0.2F), EntityFilter.canBePushedBy(this));
        if (!list.isEmpty()) {
            boolean bl = !this.world.isClient && !(this.getControllingPassenger() instanceof PlayerEntity);

            for (int j = 0; j < list.size(); j++) {
                Entity entity = list.get(j);
                if (!entity.hasPassenger(this)) {
                    if (bl
                        && this.getPassengers().size() < 2
                        && !entity.isRiding()
                        && entity.m_64705399() < this.m_64705399()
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

    private void handleBubbleColumn() {
        if (this.world.isClient) {
            int i = this.getBubbleWobbleTicks();
            if (i > 0) {
                this.bubbleWobbleStrength += 0.05F;
            } else {
                this.bubbleWobbleStrength -= 0.1F;
            }

            this.bubbleWobbleStrength = MathHelper.clamp(this.bubbleWobbleStrength, 0.0F, 1.0F);
            this.lastBubbleWobble = this.bubbleWobble;
            this.bubbleWobble = 10.0F * (float)Math.sin(0.5F * (float)this.world.getTime()) * this.bubbleWobbleStrength;
        } else {
            if (!this.onBubbleColumnSurface) {
                this.setBubbleWobbleTicks(0);
            }

            int j = this.getBubbleWobbleTicks();
            if (j > 0) {
                this.setBubbleWobbleTicks(--j);
                int k = 60 - j - 1;
                if (k > 0 && j == 0) {
                    this.setBubbleWobbleTicks(0);
                    Vec3d vec3d = this.m_94091929();
                    if (this.bubbleColumnIsDrag) {
                        this.m_28162558(vec3d.add(0.0, -0.7, 0.0));
                        this.yeetPassengers();
                    } else {
                        this.m_32166403(vec3d.x, this.hasPassenger(PlayerEntity.class) ? 2.7 : 0.6, vec3d.z);
                    }
                }

                this.onBubbleColumnSurface = false;
            }
        }
    }

    @Nullable
    protected SoundEvent getPaddleSoundEvent() {
        switch (this.checkLocation()) {
            case IN_WATER:
            case UNDER_WATER:
            case UNDER_FLOWING_WATER:
                return SoundEvents.ENTITY_BOAT_PADDLE_WATER;
            case ON_LAND:
                return SoundEvents.ENTITY_BOAT_PADDLE_LAND;
            case IN_AIR:
            default:
                return null;
        }
    }

    private void updatePositionAndRotation() {
        if (this.lerpSteps > 0 && !this.isLogicalSideForUpdatingMovement()) {
            double d = this.x + (this.lerpPitch - this.x) / this.lerpSteps;
            double e = this.y + (this.lerpX - this.y) / this.lerpSteps;
            double f = this.z + (this.lerpYaw - this.z) / this.lerpSteps;
            double g = MathHelper.wrapDegrees(this.lerpY - this.yaw);
            this.yaw = (float)(this.yaw + g / this.lerpSteps);
            this.pitch = (float)(this.pitch + (this.lerpZ - this.pitch) / this.lerpSteps);
            this.lerpSteps--;
            this.setPosition(d, e, f);
            this.setRotation(this.yaw, this.pitch);
        }
    }

    public void setPaddleMovings(boolean bl, boolean bl2) {
        this.syncedData.set(LEFT_PADDLE_MOVING, bl);
        this.syncedData.set(RIGHT_PADDLE_MOVING, bl2);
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
        return this.getPaddleState(i) ? (float)MathHelper.clampedLerp(this.paddlePhases[i] - (float) (Math.PI / 8), this.paddlePhases[i], f) : 0.0F;
    }

    public float getWaterHeightBelow() {
        Box box = this.getShape();
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.ceil(box.maxX);
        int k = MathHelper.floor(box.maxY);
        int l = MathHelper.ceil(box.maxY - this.fallVelocity);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.ceil(box.maxZ);

        try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
            label132:
            for (int o = k; o < l; o++) {
                float f = 0.0F;

                for (int p = i; p < j; p++) {
                    for (int q = m; q < n; q++) {
                        pooledMutable.set(p, o, q);
                        FluidState fluidState = this.world.getFluidState(pooledMutable);
                        if (fluidState.is(FluidTags.WATER)) {
                            f = Math.max(f, fluidState.getHeight(this.world, pooledMutable));
                        }

                        if (f >= 1.0F) {
                            continue label132;
                        }
                    }
                }

                if (f < 1.0F) {
                    return pooledMutable.getY() + f;
                }
            }

            return l + 1;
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
        VoxelShape voxelShape = VoxelShapes.block(box2);
        float f = 0.0F;
        int o = 0;

        try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
            for (int p = i; p < j; p++) {
                for (int q = m; q < n; q++) {
                    int r = (p != i && p != j - 1 ? 0 : 1) + (q != m && q != n - 1 ? 0 : 1);
                    if (r != 2) {
                        for (int s = k; s < l; s++) {
                            if (r <= 0 || s != k && s != l - 1) {
                                pooledMutable.set(p, s, q);
                                BlockState blockState = this.world.getBlockState(pooledMutable);
                                if (!(blockState.getBlock() instanceof LilyPadBlock)
                                    && VoxelShapes.overlap(blockState.getCollisionShape(this.world, pooledMutable).move(p, s, q), voxelShape, BooleanOp.AND)) {
                                    f += blockState.getBlock().getSlipperiness();
                                    o++;
                                }
                            }
                        }
                    }
                }
            }
        }

        return f / o;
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

        try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
            for (int o = i; o < j; o++) {
                for (int p = k; p < l; p++) {
                    for (int q = m; q < n; q++) {
                        pooledMutable.set(o, p, q);
                        FluidState fluidState = this.world.getFluidState(pooledMutable);
                        if (fluidState.is(FluidTags.WATER)) {
                            float f = p + fluidState.getHeight(this.world, pooledMutable);
                            this.waterLevel = Math.max(f, this.waterLevel);
                            bl |= box.minY < f;
                        }
                    }
                }
            }
        }

        return bl;
    }

    @Nullable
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

        try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
            for (int o = i; o < j; o++) {
                for (int p = k; p < l; p++) {
                    for (int q = m; q < n; q++) {
                        pooledMutable.set(o, p, q);
                        FluidState fluidState = this.world.getFluidState(pooledMutable);
                        if (fluidState.is(FluidTags.WATER) && d < pooledMutable.getY() + fluidState.getHeight(this.world, pooledMutable)) {
                            if (!fluidState.isSource()) {
                                return BoatEntity.Status.UNDER_FLOWING_WATER;
                            }

                            bl = true;
                        }
                    }
                }
            }
        }

        return bl ? BoatEntity.Status.UNDER_WATER : null;
    }

    private void updateVelocity() {
        double d = -0.04F;
        double e = this.isNoGravity() ? 0.0 : -0.04F;
        double f = 0.0;
        this.velocityDecay = 0.05F;
        if (this.lastLocation == BoatEntity.Status.IN_AIR && this.location != BoatEntity.Status.IN_AIR && this.location != BoatEntity.Status.ON_LAND) {
            this.waterLevel = this.getShape().minY + this.m_94915055();
            this.setPosition(this.x, this.getWaterHeightBelow() - this.m_94915055() + 0.101, this.z);
            this.m_28162558(this.m_94091929().m_17023014(1.0, 0.0, 1.0));
            this.fallVelocity = 0.0;
            this.location = BoatEntity.Status.IN_WATER;
        } else {
            if (this.location == BoatEntity.Status.IN_WATER) {
                f = (this.waterLevel - this.getShape().minY) / this.m_94915055();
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

            Vec3d vec3d = this.m_94091929();
            this.m_32166403(vec3d.x * this.velocityDecay, vec3d.y + e, vec3d.z * this.velocityDecay);
            this.yawVelocity = this.yawVelocity * this.velocityDecay;
            if (f > 0.0) {
                Vec3d vec3d2 = this.m_94091929();
                this.m_32166403(vec3d2.x, (vec3d2.y + f * 0.06153846016296973) * 0.75, vec3d2.z);
            }
        }
    }

    private void updatePaddles() {
        if (this.hasPassengers()) {
            float f = 0.0F;
            if (this.inputDown) {
                this.yawVelocity--;
            }

            if (this.inputRight) {
                this.yawVelocity++;
            }

            if (this.inputRight != this.inputDown && !this.inputUp && !this.inputLeft) {
                f += 0.005F;
            }

            this.yaw = this.yaw + this.yawVelocity;
            if (this.inputUp) {
                f += 0.04F;
            }

            if (this.inputLeft) {
                f -= 0.005F;
            }

            this.m_28162558(
                this.m_94091929().add(MathHelper.sin(-this.yaw * (float) (Math.PI / 180.0)) * f, 0.0, MathHelper.cos(this.yaw * (float) (Math.PI / 180.0)) * f)
            );
            this.setPaddleMovings(this.inputRight && !this.inputDown || this.inputUp, this.inputDown && !this.inputRight || this.inputUp);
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
    public boolean interact(PlayerEntity playerEntity, InteractionHand interactionHand) {
        if (playerEntity.isSneaking()) {
            return false;
        }

        if (!this.world.isClient && this.ticksUnderwater < 60.0F) {
            playerEntity.startRiding(this);
        }

        return true;
    }

    @Override
    protected void checkFallDamage(double d, boolean bl, BlockState blockState, BlockPos blockPos) {
        this.fallVelocity = this.m_94091929().y;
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
                        if (this.world.getGameRules().getBoolean(GameRules.DO_ENTITY_DROPS)) {
                            for (int i = 0; i < 3; i++) {
                                this.dropItem(this.getType().getMaterial());
                            }

                            for (int j = 0; j < 2; j++) {
                                this.dropItem(Items.STICK);
                            }
                        }
                    }
                }

                this.fallDistance = 0.0F;
            } else if (!this.world.getFluidState(new BlockPos(this).down()).is(FluidTags.WATER) && d < 0.0) {
                this.fallDistance = (float)(this.fallDistance - d);
            }
        }
    }

    public boolean getPaddleState(int i) {
        return this.syncedData.get(i == 0 ? LEFT_PADDLE_MOVING : RIGHT_PADDLE_MOVING) && this.getControllingPassenger() != null;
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

    private void setBubbleWobbleTicks(int i) {
        this.syncedData.set(BUBBLE_WOBBLE_TICKS, i);
    }

    private int getBubbleWobbleTicks() {
        return this.syncedData.get(BUBBLE_WOBBLE_TICKS);
    }

    public void setDamagedSwingDirection(int i) {
        this.syncedData.set(DAMAGE_WOBBLE_SIDE, i);
    }

    @Environment(EnvType.CLIENT)
    public float interpolateBubbleWobble(float f) {
        return MathHelper.m_59757993(f, this.lastBubbleWobble, this.bubbleWobble);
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
        return this.getPassengers().size() < 2 && !this.isSubmergedIn(FluidTags.WATER);
    }

    @Nullable
    @Override
    public Entity getControllingPassenger() {
        List<Entity> list = this.getPassengers();
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public Packet<?> m_00781305() {
        return new AddEntityS2CPacket(this);
    }

    @Environment(EnvType.CLIENT)
    public void setInput(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        this.inputDown = bl;
        this.inputRight = bl2;
        this.inputUp = bl3;
        this.inputLeft = bl4;
    }

    public enum Status {
        IN_WATER,
        UNDER_WATER,
        UNDER_FLOWING_WATER,
        ON_LAND,
        IN_AIR;
    }

    public enum Type {
        OAK(Blocks.OAK_PLANKS, "oak"),
        SPRUCE(Blocks.SPRUCE_PLANKS, "spruce"),
        BIRCH(Blocks.BIRCH_PLANKS, "birch"),
        JUNGLE(Blocks.JUNGLE_PLANKS, "jungle"),
        ACACIA(Blocks.ACACIA_PLANKS, "acacia"),
        DARK_OAK(Blocks.DARK_OAK_PLANKS, "dark_oak");

        private final String key;
        private final Block material;

        Type(Block block, String string) {
            this.key = string;
            this.material = block;
        }

        public String getKey() {
            return this.key;
        }

        public Block getMaterial() {
            return this.material;
        }

        @Override
        public String toString() {
            return this.key;
        }

        public static BoatEntity.Type byId(int i) {
            BoatEntity.Type[] types = values();
            if (i < 0 || i >= types.length) {
                i = 0;
            }

            return types[i];
        }

        public static BoatEntity.Type byKey(String string) {
            BoatEntity.Type[] types = values();

            for (int i = 0; i < types.length; i++) {
                if (types[i].getKey().equals(string)) {
                    return types[i];
                }
            }

            return types[0];
        }
    }
}

