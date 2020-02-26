package net.minecraft.world.entity.vehicle;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ServerboundPaddleBoatPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.IndirectEntityDamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WaterlilyBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class Boat extends Entity {
    private static final EntityDataAccessor<Integer> DATA_ID_HURT;
    private static final EntityDataAccessor<Integer> DATA_ID_HURTDIR;
    private static final EntityDataAccessor<Float> DATA_ID_DAMAGE;
    private static final EntityDataAccessor<Integer> DATA_ID_TYPE;
    private static final EntityDataAccessor<Boolean> DATA_ID_PADDLE_LEFT;
    private static final EntityDataAccessor<Boolean> DATA_ID_PADDLE_RIGHT;
    private static final EntityDataAccessor<Integer> DATA_ID_BUBBLE_TIME;
    private final float[] paddlePositions;
    private float invFriction;
    private float outOfControlTicks;
    private float deltaRotation;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYRot;
    private double lerpXRot;
    private boolean inputLeft;
    private boolean inputRight;
    private boolean inputUp;
    private boolean inputDown;
    private double waterLevel;
    private float landFriction;
    private Status status;
    private Status oldStatus;
    private double lastYd;
    private boolean isAboveBubbleColumn;
    private boolean bubbleColumnDirectionIsDown;
    private float bubbleMultiplier;
    private float bubbleAngle;
    private float bubbleAngleO;

    public Boat(EntityType<? extends Boat> entityType, Level level) {
        super(entityType, level);
        this.paddlePositions = new float[2];
        this.blocksBuilding = true;
    }

    public Boat(Level level, double d, double e, double f) {
        this(EntityType.BOAT, level);
        this.setPos(d, e, f);
        this.setDeltaMovement(Vec3.ZERO);
        this.xo = d;
        this.yo = e;
        this.zo = f;
    }

    protected boolean isMovementNoisy() {
        return false;
    }

    protected void defineSynchedData() {
        this.entityData.define(DATA_ID_HURT, 0);
        this.entityData.define(DATA_ID_HURTDIR, 1);
        this.entityData.define(DATA_ID_DAMAGE, 0.0F);
        this.entityData.define(DATA_ID_TYPE, Boat.Type.OAK.ordinal());
        this.entityData.define(DATA_ID_PADDLE_LEFT, false);
        this.entityData.define(DATA_ID_PADDLE_RIGHT, false);
        this.entityData.define(DATA_ID_BUBBLE_TIME, 0);
    }

    @Nullable
    public AABB getCollideAgainstBox(Entity entity) {
        return entity.isPushable() ? entity.getBoundingBox() : null;
    }

    @Nullable
    public AABB getCollideBox() {
        return this.getBoundingBox();
    }

    public boolean isPushable() {
        return true;
    }

    public double getRideHeight() {
        return -0.1;
    }

    public boolean hurt(DamageSource damageSource, float f) {
        if (this.isInvulnerableTo(damageSource)) {
            return false;
        } else if (!this.level.isClientSide && !this.removed) {
            if (damageSource instanceof IndirectEntityDamageSource && damageSource.getEntity() != null && this.hasPassenger(damageSource.getEntity())) {
                return false;
            } else {
                this.setHurtDir(-this.getHurtDir());
                this.setHurtTime(10);
                this.setDamage(this.getDamage() + f * 10.0F);
                this.markHurt();
                boolean bl = damageSource.getEntity() instanceof Player && ((Player)damageSource.getEntity()).abilities.instabuild;
                if (bl || this.getDamage() > 40.0F) {
                    if (!bl && this.level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                        this.spawnAtLocation(this.getDropItem());
                    }

                    this.remove();
                }

                return true;
            }
        } else {
            return true;
        }
    }

    public void onAboveBubbleCol(boolean bl) {
        if (!this.level.isClientSide) {
            this.isAboveBubbleColumn = true;
            this.bubbleColumnDirectionIsDown = bl;
            if (this.getBubbleTime() == 0) {
                this.setBubbleTime(60);
            }
        }

        this.level.addParticle(ParticleTypes.SPLASH, this.getX() + (double)this.random.nextFloat(), this.getY() + 0.7, this.getZ() + (double)this.random.nextFloat(), 0.0, 0.0, 0.0);
        if (this.random.nextInt(20) == 0) {
            this.level.playLocalSound(this.getX(), this.getY(), this.getZ(), this.getSwimSplashSound(), this.getSoundSource(), 1.0F, 0.8F + 0.4F * this.random.nextFloat(), false);
        }

    }

    public void push(Entity entity) {
        if (entity instanceof Boat) {
            if (entity.getBoundingBox().minY < this.getBoundingBox().maxY) {
                super.push(entity);
            }
        } else if (entity.getBoundingBox().minY <= this.getBoundingBox().minY) {
            super.push(entity);
        }

    }

    public Item getDropItem() {
        switch (this.getBoatType()) {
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
    public void animateHurt() {
        this.setHurtDir(-this.getHurtDir());
        this.setHurtTime(10);
        this.setDamage(this.getDamage() * 11.0F);
    }

    public boolean isPickable() {
        return !this.removed;
    }

    public Direction getMotionDirection() {
        return this.getDirection().getClockWise();
    }

    @Environment(EnvType.CLIENT)
    public void lerpTo(double d, double e, double f, float g, float h, int i, boolean bl) {
        this.lerpX = d;
        this.lerpY = e;
        this.lerpZ = f;
        this.lerpYRot = (double)g;
        this.lerpXRot = (double)h;
        this.lerpSteps = 10;
    }

    public void tick() {
        this.oldStatus = this.status;
        this.status = this.getStatus();
        if (this.status != Boat.Status.UNDER_WATER && this.status != Boat.Status.UNDER_FLOWING_WATER) {
            this.outOfControlTicks = 0.0F;
        } else {
            ++this.outOfControlTicks;
        }

        if (!this.level.isClientSide && this.outOfControlTicks >= 60.0F) {
            this.ejectPassengers();
        }

        if (this.getHurtTime() > 0) {
            this.setHurtTime(this.getHurtTime() - 1);
        }

        if (this.getDamage() > 0.0F) {
            this.setDamage(this.getDamage() - 1.0F);
        }

        super.tick();
        this.tickLerp();
        if (this.isControlledByLocalInstance()) {
            if (this.getPassengers().isEmpty() || !(this.getPassengers().get(0) instanceof Player)) {
                this.setPaddleState(false, false);
            }

            this.floatBoat();
            if (this.level.isClientSide) {
                this.controlBoat();
                this.level.sendPacketToServer(new ServerboundPaddleBoatPacket(this.getPaddleState(0), this.getPaddleState(1)));
            }

            this.move(MoverType.SELF, this.getDeltaMovement());
        } else {
            this.setDeltaMovement(Vec3.ZERO);
        }

        this.tickBubbleColumn();

        for(int i = 0; i <= 1; ++i) {
            if (this.getPaddleState(i)) {
                if (!this.isSilent() && (double)(this.paddlePositions[i] % 6.2831855F) <= 0.7853981852531433 && ((double)this.paddlePositions[i] + 0.39269909262657166) % 6.2831854820251465 >= 0.7853981852531433) {
                    SoundEvent soundEvent = this.getPaddleSound();
                    if (soundEvent != null) {
                        Vec3 vec3 = this.getViewVector(1.0F);
                        double d = i == 1 ? -vec3.z : vec3.z;
                        double e = i == 1 ? vec3.x : -vec3.x;
                        this.level.playSound((Player)null, this.getX() + d, this.getY(), this.getZ() + e, soundEvent, this.getSoundSource(), 1.0F, 0.8F + 0.4F * this.random.nextFloat());
                    }
                }

                float[] var10000 = this.paddlePositions;
                var10000[i] = (float)((double)var10000[i] + 0.39269909262657166);
            } else {
                this.paddlePositions[i] = 0.0F;
            }
        }

        this.checkInsideBlocks();
        List<Entity> list = this.level.getEntities((Entity)this, this.getBoundingBox().inflate(0.20000000298023224, -0.009999999776482582, 0.20000000298023224), EntitySelector.pushableBy(this));
        if (!list.isEmpty()) {
            boolean bl = !this.level.isClientSide && !(this.getControllingPassenger() instanceof Player);

            for(int j = 0; j < list.size(); ++j) {
                Entity entity = (Entity)list.get(j);
                if (!entity.hasPassenger((Entity)this)) {
                    if (bl && this.getPassengers().size() < 2 && !entity.isPassenger() && entity.getBbWidth() < this.getBbWidth() && entity instanceof LivingEntity && !(entity instanceof WaterAnimal) && !(entity instanceof Player)) {
                        entity.startRiding(this);
                    } else {
                        this.push(entity);
                    }
                }
            }
        }

    }

    private void tickBubbleColumn() {
        int j;
        if (this.level.isClientSide) {
            j = this.getBubbleTime();
            if (j > 0) {
                this.bubbleMultiplier += 0.05F;
            } else {
                this.bubbleMultiplier -= 0.1F;
            }

            this.bubbleMultiplier = Mth.clamp(this.bubbleMultiplier, 0.0F, 1.0F);
            this.bubbleAngleO = this.bubbleAngle;
            this.bubbleAngle = 10.0F * (float)Math.sin((double)(0.5F * (float)this.level.getGameTime())) * this.bubbleMultiplier;
        } else {
            if (!this.isAboveBubbleColumn) {
                this.setBubbleTime(0);
            }

            j = this.getBubbleTime();
            if (j > 0) {
                --j;
                this.setBubbleTime(j);
                int k = 60 - j - 1;
                if (k > 0 && j == 0) {
                    this.setBubbleTime(0);
                    Vec3 vec3 = this.getDeltaMovement();
                    if (this.bubbleColumnDirectionIsDown) {
                        this.setDeltaMovement(vec3.add(0.0, -0.7, 0.0));
                        this.ejectPassengers();
                    } else {
                        this.setDeltaMovement(vec3.x, this.hasPassenger(Player.class) ? 2.7 : 0.6, vec3.z);
                    }
                }

                this.isAboveBubbleColumn = false;
            }
        }

    }

    @Nullable
    protected SoundEvent getPaddleSound() {
        switch (this.getStatus()) {
            case IN_WATER:
            case UNDER_WATER:
            case UNDER_FLOWING_WATER:
                return SoundEvents.BOAT_PADDLE_WATER;
            case ON_LAND:
                return SoundEvents.BOAT_PADDLE_LAND;
            case IN_AIR:
            default:
                return null;
        }
    }

    private void tickLerp() {
        if (this.isControlledByLocalInstance()) {
            this.lerpSteps = 0;
            this.setPacketCoordinates(this.getX(), this.getY(), this.getZ());
        }

        if (this.lerpSteps > 0) {
            double d = this.getX() + (this.lerpX - this.getX()) / (double)this.lerpSteps;
            double e = this.getY() + (this.lerpY - this.getY()) / (double)this.lerpSteps;
            double f = this.getZ() + (this.lerpZ - this.getZ()) / (double)this.lerpSteps;
            double g = Mth.wrapDegrees(this.lerpYRot - (double)this.yRot);
            this.yRot = (float)((double)this.yRot + g / (double)this.lerpSteps);
            this.xRot = (float)((double)this.xRot + (this.lerpXRot - (double)this.xRot) / (double)this.lerpSteps);
            --this.lerpSteps;
            this.setPos(d, e, f);
            this.setRot(this.yRot, this.xRot);
        }
    }

    public void setPaddleState(boolean bl, boolean bl2) {
        this.entityData.set(DATA_ID_PADDLE_LEFT, bl);
        this.entityData.set(DATA_ID_PADDLE_RIGHT, bl2);
    }

    private Status getStatus() {
        Status status = this.isUnderwater();
        if (status != null) {
            this.waterLevel = this.getBoundingBox().maxY;
            return status;
        } else if (this.checkInWater()) {
            return Boat.Status.IN_WATER;
        } else {
            float f = this.getGroundFriction();
            if (f > 0.0F) {
                this.landFriction = f;
                return Boat.Status.ON_LAND;
            } else {
                return Boat.Status.IN_AIR;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public float getRowingTime(int i, float f) {
        return this.getPaddleState(i) ? (float)Mth.clampedLerp((double)this.paddlePositions[i] - 0.39269909262657166, (double)this.paddlePositions[i], (double)f) : 0.0F;
    }

    public float getWaterLevelAbove() {
        AABB aABB = this.getBoundingBox();
        int i = Mth.floor(aABB.minX);
        int j = Mth.ceil(aABB.maxX);
        int k = Mth.floor(aABB.maxY);
        int l = Mth.ceil(aABB.maxY - this.lastYd);
        int m = Mth.floor(aABB.minZ);
        int n = Mth.ceil(aABB.maxZ);
        BlockPos.PooledMutableBlockPos pooledMutableBlockPos = BlockPos.PooledMutableBlockPos.acquire();
        Throwable var9 = null;

        float var25;
        try {
            label161:
            for(int o = k; o < l; ++o) {
                float f = 0.0F;

                for(int p = i; p < j; ++p) {
                    for(int q = m; q < n; ++q) {
                        pooledMutableBlockPos.set(p, o, q);
                        FluidState fluidState = this.level.getFluidState(pooledMutableBlockPos);
                        if (fluidState.is(FluidTags.WATER)) {
                            f = Math.max(f, fluidState.getHeight(this.level, pooledMutableBlockPos));
                        }

                        if (f >= 1.0F) {
                            continue label161;
                        }
                    }
                }

                if (f < 1.0F) {
                    float var26 = (float)pooledMutableBlockPos.getY() + f;
                    return var26;
                }
            }

            var25 = (float)(l + 1);
        } catch (Throwable var23) {
            var9 = var23;
            throw var23;
        } finally {
            if (pooledMutableBlockPos != null) {
                if (var9 != null) {
                    try {
                        pooledMutableBlockPos.close();
                    } catch (Throwable var22) {
                        var9.addSuppressed(var22);
                    }
                } else {
                    pooledMutableBlockPos.close();
                }
            }

        }

        return var25;
    }

    public float getGroundFriction() {
        AABB aABB = this.getBoundingBox();
        AABB aABB2 = new AABB(aABB.minX, aABB.minY - 0.001, aABB.minZ, aABB.maxX, aABB.minY, aABB.maxZ);
        int i = Mth.floor(aABB2.minX) - 1;
        int j = Mth.ceil(aABB2.maxX) + 1;
        int k = Mth.floor(aABB2.minY) - 1;
        int l = Mth.ceil(aABB2.maxY) + 1;
        int m = Mth.floor(aABB2.minZ) - 1;
        int n = Mth.ceil(aABB2.maxZ) + 1;
        VoxelShape voxelShape = Shapes.create(aABB2);
        float f = 0.0F;
        int o = 0;
        BlockPos.PooledMutableBlockPos pooledMutableBlockPos = BlockPos.PooledMutableBlockPos.acquire();
        Throwable var13 = null;

        try {
            for(int p = i; p < j; ++p) {
                for(int q = m; q < n; ++q) {
                    int r = (p != i && p != j - 1 ? 0 : 1) + (q != m && q != n - 1 ? 0 : 1);
                    if (r != 2) {
                        for(int s = k; s < l; ++s) {
                            if (r <= 0 || s != k && s != l - 1) {
                                pooledMutableBlockPos.set(p, s, q);
                                BlockState blockState = this.level.getBlockState(pooledMutableBlockPos);
                                if (!(blockState.getBlock() instanceof WaterlilyBlock) && Shapes.joinIsNotEmpty(blockState.getCollisionShape(this.level, pooledMutableBlockPos).move((double)p, (double)s, (double)q), voxelShape, BooleanOp.AND)) {
                                    f += blockState.getBlock().getFriction();
                                    ++o;
                                }
                            }
                        }
                    }
                }
            }
        } catch (Throwable var26) {
            var13 = var26;
            throw var26;
        } finally {
            if (pooledMutableBlockPos != null) {
                if (var13 != null) {
                    try {
                        pooledMutableBlockPos.close();
                    } catch (Throwable var25) {
                        var13.addSuppressed(var25);
                    }
                } else {
                    pooledMutableBlockPos.close();
                }
            }

        }

        return f / (float)o;
    }

    private boolean checkInWater() {
        AABB aABB = this.getBoundingBox();
        int i = Mth.floor(aABB.minX);
        int j = Mth.ceil(aABB.maxX);
        int k = Mth.floor(aABB.minY);
        int l = Mth.ceil(aABB.minY + 0.001);
        int m = Mth.floor(aABB.minZ);
        int n = Mth.ceil(aABB.maxZ);
        boolean bl = false;
        this.waterLevel = Double.MIN_VALUE;
        BlockPos.PooledMutableBlockPos pooledMutableBlockPos = BlockPos.PooledMutableBlockPos.acquire();
        Throwable var10 = null;

        try {
            for(int o = i; o < j; ++o) {
                for(int p = k; p < l; ++p) {
                    for(int q = m; q < n; ++q) {
                        pooledMutableBlockPos.set(o, p, q);
                        FluidState fluidState = this.level.getFluidState(pooledMutableBlockPos);
                        if (fluidState.is(FluidTags.WATER)) {
                            float f = (float)p + fluidState.getHeight(this.level, pooledMutableBlockPos);
                            this.waterLevel = Math.max((double)f, this.waterLevel);
                            bl |= aABB.minY < (double)f;
                        }
                    }
                }
            }
        } catch (Throwable var23) {
            var10 = var23;
            throw var23;
        } finally {
            if (pooledMutableBlockPos != null) {
                if (var10 != null) {
                    try {
                        pooledMutableBlockPos.close();
                    } catch (Throwable var22) {
                        var10.addSuppressed(var22);
                    }
                } else {
                    pooledMutableBlockPos.close();
                }
            }

        }

        return bl;
    }

    @Nullable
    private Status isUnderwater() {
        AABB aABB = this.getBoundingBox();
        double d = aABB.maxY + 0.001;
        int i = Mth.floor(aABB.minX);
        int j = Mth.ceil(aABB.maxX);
        int k = Mth.floor(aABB.maxY);
        int l = Mth.ceil(d);
        int m = Mth.floor(aABB.minZ);
        int n = Mth.ceil(aABB.maxZ);
        boolean bl = false;
        BlockPos.PooledMutableBlockPos pooledMutableBlockPos = BlockPos.PooledMutableBlockPos.acquire();
        Throwable var12 = null;

        try {
            for(int o = i; o < j; ++o) {
                for(int p = k; p < l; ++p) {
                    for(int q = m; q < n; ++q) {
                        pooledMutableBlockPos.set(o, p, q);
                        FluidState fluidState = this.level.getFluidState(pooledMutableBlockPos);
                        if (fluidState.is(FluidTags.WATER) && d < (double)((float)pooledMutableBlockPos.getY() + fluidState.getHeight(this.level, pooledMutableBlockPos))) {
                            if (!fluidState.isSource()) {
                                Status var17 = Boat.Status.UNDER_FLOWING_WATER;
                                return var17;
                            }

                            bl = true;
                        }
                    }
                }
            }
        } catch (Throwable var27) {
            var12 = var27;
            throw var27;
        } finally {
            if (pooledMutableBlockPos != null) {
                if (var12 != null) {
                    try {
                        pooledMutableBlockPos.close();
                    } catch (Throwable var26) {
                        var12.addSuppressed(var26);
                    }
                } else {
                    pooledMutableBlockPos.close();
                }
            }

        }

        return bl ? Boat.Status.UNDER_WATER : null;
    }

    private void floatBoat() {
        double d = -0.03999999910593033;
        double e = this.isNoGravity() ? 0.0 : -0.03999999910593033;
        double f = 0.0;
        this.invFriction = 0.05F;
        if (this.oldStatus == Boat.Status.IN_AIR && this.status != Boat.Status.IN_AIR && this.status != Boat.Status.ON_LAND) {
            this.waterLevel = this.getY(1.0);
            this.setPos(this.getX(), (double)(this.getWaterLevelAbove() - this.getBbHeight()) + 0.101, this.getZ());
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.0, 1.0));
            this.lastYd = 0.0;
            this.status = Boat.Status.IN_WATER;
        } else {
            if (this.status == Boat.Status.IN_WATER) {
                f = (this.waterLevel - this.getY()) / (double)this.getBbHeight();
                this.invFriction = 0.9F;
            } else if (this.status == Boat.Status.UNDER_FLOWING_WATER) {
                e = -7.0E-4;
                this.invFriction = 0.9F;
            } else if (this.status == Boat.Status.UNDER_WATER) {
                f = 0.009999999776482582;
                this.invFriction = 0.45F;
            } else if (this.status == Boat.Status.IN_AIR) {
                this.invFriction = 0.9F;
            } else if (this.status == Boat.Status.ON_LAND) {
                this.invFriction = this.landFriction;
                if (this.getControllingPassenger() instanceof Player) {
                    this.landFriction /= 2.0F;
                }
            }

            Vec3 vec3 = this.getDeltaMovement();
            this.setDeltaMovement(vec3.x * (double)this.invFriction, vec3.y + e, vec3.z * (double)this.invFriction);
            this.deltaRotation *= this.invFriction;
            if (f > 0.0) {
                Vec3 vec32 = this.getDeltaMovement();
                this.setDeltaMovement(vec32.x, (vec32.y + f * 0.06153846016296973) * 0.75, vec32.z);
            }
        }

    }

    private void controlBoat() {
        if (this.isVehicle()) {
            float f = 0.0F;
            if (this.inputLeft) {
                --this.deltaRotation;
            }

            if (this.inputRight) {
                ++this.deltaRotation;
            }

            if (this.inputRight != this.inputLeft && !this.inputUp && !this.inputDown) {
                f += 0.005F;
            }

            this.yRot += this.deltaRotation;
            if (this.inputUp) {
                f += 0.04F;
            }

            if (this.inputDown) {
                f -= 0.005F;
            }

            this.setDeltaMovement(this.getDeltaMovement().add((double)(Mth.sin(-this.yRot * 0.017453292F) * f), 0.0, (double)(Mth.cos(this.yRot * 0.017453292F) * f)));
            this.setPaddleState(this.inputRight && !this.inputLeft || this.inputUp, this.inputLeft && !this.inputRight || this.inputUp);
        }
    }

    public void positionRider(Entity entity) {
        if (this.hasPassenger(entity)) {
            float f = 0.0F;
            float g = (float)((this.removed ? 0.009999999776482582 : this.getRideHeight()) + entity.getRidingHeight());
            if (this.getPassengers().size() > 1) {
                int i = this.getPassengers().indexOf(entity);
                if (i == 0) {
                    f = 0.2F;
                } else {
                    f = -0.6F;
                }

                if (entity instanceof Animal) {
                    f = (float)((double)f + 0.2);
                }
            }

            Vec3 vec3 = (new Vec3((double)f, 0.0, 0.0)).yRot(-this.yRot * 0.017453292F - 1.5707964F);
            entity.setPos(this.getX() + vec3.x, this.getY() + (double)g, this.getZ() + vec3.z);
            entity.yRot += this.deltaRotation;
            entity.setYHeadRot(entity.getYHeadRot() + this.deltaRotation);
            this.clampRotation(entity);
            if (entity instanceof Animal && this.getPassengers().size() > 1) {
                int j = entity.getId() % 2 == 0 ? 90 : 270;
                entity.setYBodyRot(((Animal)entity).yBodyRot + (float)j);
                entity.setYHeadRot(entity.getYHeadRot() + (float)j);
            }

        }
    }

    public Vec3 getDismountLocationForPassenger(LivingEntity livingEntity) {
        Vec3 vec3 = getCollisionHorizontalEscapeVector(Math.sqrt((double)(this.getBbWidth() * this.getBbWidth()) * 2.0), (double)livingEntity.getBbWidth(), this.yRot);
        double d = this.getX() + vec3.x;
        double e = this.getBoundingBox().maxY + 0.001;
        double f = this.getZ() + vec3.z;
        BlockPos blockPos = new BlockPos(d, e, f);
        BlockPos blockPos2 = blockPos.below();
        if (!this.level.isWaterAt(blockPos2)) {
            CollisionContext collisionContext = CollisionContext.of(livingEntity);
            AABB aABB = livingEntity.getLocalBoundsForPose(Pose.SWIMMING).move(d, e, f);
            double g = getDismountTargetFloorHeight(this.level, blockPos, collisionContext);
            if (!Double.isInfinite(g) && g < 1.0) {
                AABB aABB2 = aABB.move(d, (double)blockPos.getY() + g, f);
                if (this.level.getBlockCollisions(livingEntity, aABB2).allMatch(VoxelShape::isEmpty)) {
                    return new Vec3(d, (double)blockPos.getY() + g, f);
                }
            } else if (g < 1.0) {
                double h = getDismountTargetFloorHeight(this.level, blockPos2, collisionContext);
                if (!Double.isInfinite(h) && h <= 0.5) {
                    AABB aABB3 = aABB.move(d, (double)blockPos2.getY() + h, f);
                    if (this.level.getBlockCollisions(livingEntity, aABB3).allMatch(VoxelShape::isEmpty)) {
                        return new Vec3(d, (double)blockPos2.getY() + h, f);
                    }
                }
            }
        }

        return new Vec3(this.getX(), e, this.getZ());
    }

    protected void clampRotation(Entity entity) {
        entity.setYBodyRot(this.yRot);
        float f = Mth.wrapDegrees(entity.yRot - this.yRot);
        float g = Mth.clamp(f, -105.0F, 105.0F);
        entity.yRotO += g - f;
        entity.yRot += g - f;
        entity.setYHeadRot(entity.yRot);
    }

    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        compoundTag.putString("Type", this.getBoatType().getName());
    }

    @Environment(EnvType.CLIENT)
    public void onPassengerTurned(Entity entity) {
        this.clampRotation(entity);
    }

    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        if (compoundTag.contains("Type", 8)) {
            this.setType(Boat.Type.byName(compoundTag.getString("Type")));
        }

    }

    public boolean interact(Player player, InteractionHand interactionHand) {
        if (player.isSecondaryUseActive()) {
            return false;
        } else {
            return !this.level.isClientSide && this.outOfControlTicks < 60.0F ? player.startRiding(this) : false;
        }
    }

    protected void checkFallDamage(double d, boolean bl, BlockState blockState, BlockPos blockPos) {
        this.lastYd = this.getDeltaMovement().y;
        if (!this.isPassenger()) {
            if (bl) {
                if (this.fallDistance > 3.0F) {
                    if (this.status != Boat.Status.ON_LAND) {
                        this.fallDistance = 0.0F;
                        return;
                    }

                    this.causeFallDamage(this.fallDistance, 1.0F);
                    if (!this.level.isClientSide && !this.removed) {
                        this.remove();
                        if (this.level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                            int j;
                            for(j = 0; j < 3; ++j) {
                                this.spawnAtLocation(this.getBoatType().getPlanks());
                            }

                            for(j = 0; j < 2; ++j) {
                                this.spawnAtLocation(Items.STICK);
                            }
                        }
                    }
                }

                this.fallDistance = 0.0F;
            } else if (!this.level.getFluidState((new BlockPos(this)).below()).is(FluidTags.WATER) && d < 0.0) {
                this.fallDistance = (float)((double)this.fallDistance - d);
            }

        }
    }

    public boolean getPaddleState(int i) {
        return (Boolean)this.entityData.get(i == 0 ? DATA_ID_PADDLE_LEFT : DATA_ID_PADDLE_RIGHT) && this.getControllingPassenger() != null;
    }

    public void setDamage(float f) {
        this.entityData.set(DATA_ID_DAMAGE, f);
    }

    public float getDamage() {
        return (Float)this.entityData.get(DATA_ID_DAMAGE);
    }

    public void setHurtTime(int i) {
        this.entityData.set(DATA_ID_HURT, i);
    }

    public int getHurtTime() {
        return (Integer)this.entityData.get(DATA_ID_HURT);
    }

    private void setBubbleTime(int i) {
        this.entityData.set(DATA_ID_BUBBLE_TIME, i);
    }

    private int getBubbleTime() {
        return (Integer)this.entityData.get(DATA_ID_BUBBLE_TIME);
    }

    @Environment(EnvType.CLIENT)
    public float getBubbleAngle(float f) {
        return Mth.lerp(f, this.bubbleAngleO, this.bubbleAngle);
    }

    public void setHurtDir(int i) {
        this.entityData.set(DATA_ID_HURTDIR, i);
    }

    public int getHurtDir() {
        return (Integer)this.entityData.get(DATA_ID_HURTDIR);
    }

    public void setType(Type type) {
        this.entityData.set(DATA_ID_TYPE, type.ordinal());
    }

    public Type getBoatType() {
        return Boat.Type.byId((Integer)this.entityData.get(DATA_ID_TYPE));
    }

    protected boolean canAddPassenger(Entity entity) {
        return this.getPassengers().size() < 2 && !this.isUnderLiquid(FluidTags.WATER);
    }

    @Nullable
    public Entity getControllingPassenger() {
        List<Entity> list = this.getPassengers();
        return list.isEmpty() ? null : (Entity)list.get(0);
    }

    @Environment(EnvType.CLIENT)
    public void setInput(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        this.inputLeft = bl;
        this.inputRight = bl2;
        this.inputUp = bl3;
        this.inputDown = bl4;
    }

    public Packet<?> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
    }

    static {
        DATA_ID_HURT = SynchedEntityData.defineId(Boat.class, EntityDataSerializers.INT);
        DATA_ID_HURTDIR = SynchedEntityData.defineId(Boat.class, EntityDataSerializers.INT);
        DATA_ID_DAMAGE = SynchedEntityData.defineId(Boat.class, EntityDataSerializers.FLOAT);
        DATA_ID_TYPE = SynchedEntityData.defineId(Boat.class, EntityDataSerializers.INT);
        DATA_ID_PADDLE_LEFT = SynchedEntityData.defineId(Boat.class, EntityDataSerializers.BOOLEAN);
        DATA_ID_PADDLE_RIGHT = SynchedEntityData.defineId(Boat.class, EntityDataSerializers.BOOLEAN);
        DATA_ID_BUBBLE_TIME = SynchedEntityData.defineId(Boat.class, EntityDataSerializers.INT);
    }

    public static enum Type {
        OAK(Blocks.OAK_PLANKS, "oak"),
        SPRUCE(Blocks.SPRUCE_PLANKS, "spruce"),
        BIRCH(Blocks.BIRCH_PLANKS, "birch"),
        JUNGLE(Blocks.JUNGLE_PLANKS, "jungle"),
        ACACIA(Blocks.ACACIA_PLANKS, "acacia"),
        DARK_OAK(Blocks.DARK_OAK_PLANKS, "dark_oak");

        private final String name;
        private final Block planks;

        private Type(Block block, String string) {
            this.name = string;
            this.planks = block;
        }

        public String getName() {
            return this.name;
        }

        public Block getPlanks() {
            return this.planks;
        }

        public String toString() {
            return this.name;
        }

        public static Type byId(int i) {
            Type[] types = values();
            if (i < 0 || i >= types.length) {
                i = 0;
            }

            return types[i];
        }

        public static Type byName(String string) {
            Type[] types = values();

            for(int i = 0; i < types.length; ++i) {
                if (types[i].getName().equals(string)) {
                    return types[i];
                }
            }

            return types[0];
        }
    }

    public static enum Status {
        IN_WATER,
        UNDER_WATER,
        UNDER_FLOWING_WATER,
        ON_LAND,
        IN_AIR;
    }
}

