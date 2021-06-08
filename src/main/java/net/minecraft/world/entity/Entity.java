package net.minecraft.world.entity;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.objects.Object2DoubleArrayMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.BlockUtil;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.Tag;
import net.minecraft.util.Mth;
import net.minecraft.util.RewindableStream;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.Nameable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ProtectionEnchantment;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.HoneyBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListenerRegistrar;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class Entity implements Nameable, EntityAccess, CommandSource {
    protected static final Logger LOGGER = LogManager.getLogger();
    public static final String ID_TAG = "id";
    public static final String PASSENGERS_TAG = "Passengers";
    private static final AtomicInteger ENTITY_COUNTER = new AtomicInteger();
    private static final List<ItemStack> EMPTY_LIST = Collections.emptyList();
    public static final int BOARDING_COOLDOWN = 60;
    public static final int TOTAL_AIR_SUPPLY = 300;
    public static final int MAX_ENTITY_TAG_COUNT = 1024;
    public static final double DELTA_AFFECTED_BY_BLOCKS_BELOW = 0.5000001;
    public static final float BREATHING_DISTANCE_BELOW_EYES = 0.11111111F;
    public static final int BASE_TICKS_REQUIRED_TO_FREEZE = 140;
    public static final int FREEZE_HURT_FREQUENCY = 40;
    private static final AABB INITIAL_AABB = new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
    private static final double WATER_FLOW_SCALE = 0.014;
    private static final double LAVA_FAST_FLOW_SCALE = 0.007;
    private static final double LAVA_SLOW_FLOW_SCALE = 0.0023333333333333335;
    public static final String UUID_TAG = "UUID";
    private static double viewScale = 1.0;
    private final EntityType<?> type;
    private int id = ENTITY_COUNTER.incrementAndGet();
    public boolean blocksBuilding;
    private ImmutableList<Entity> passengers = ImmutableList.of();
    protected int boardingCooldown;
    @Nullable
    private Entity vehicle;
    public Level level;
    public double xo;
    public double yo;
    public double zo;
    private Vec3 position;
    private BlockPos blockPosition;
    private Vec3 deltaMovement = Vec3.ZERO;
    private float yRot;
    private float xRot;
    public float yRotO;
    public float xRotO;
    private AABB bb = INITIAL_AABB;
    protected boolean onGround;
    public boolean horizontalCollision;
    public boolean verticalCollision;
    public boolean hurtMarked;
    protected Vec3 stuckSpeedMultiplier = Vec3.ZERO;
    @Nullable
    private Entity.RemovalReason removalReason;
    public static final float DEFAULT_BB_WIDTH = 0.6F;
    public static final float DEFAULT_BB_HEIGHT = 1.8F;
    public float walkDistO;
    public float walkDist;
    public float moveDist;
    public float flyDist;
    public float fallDistance;
    private float nextStep = 1.0F;
    public double xOld;
    public double yOld;
    public double zOld;
    public float maxUpStep;
    public boolean noPhysics;
    protected final Random random = new Random();
    public int tickCount;
    private int remainingFireTicks = -this.getFireImmuneTicks();
    protected boolean wasTouchingWater;
    protected Object2DoubleMap<Tag<Fluid>> fluidHeight = new Object2DoubleArrayMap<>(2);
    protected boolean wasEyeInWater;
    @Nullable
    protected Tag<Fluid> fluidOnEyes;
    public int invulnerableTime;
    protected boolean firstTick = true;
    protected final SynchedEntityData entityData;
    protected static final EntityDataAccessor<Byte> DATA_SHARED_FLAGS_ID = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BYTE);
    protected static final int FLAG_ONFIRE = 0;
    private static final int FLAG_SHIFT_KEY_DOWN = 1;
    private static final int FLAG_SPRINTING = 3;
    private static final int FLAG_SWIMMING = 4;
    private static final int FLAG_INVISIBLE = 5;
    protected static final int FLAG_GLOWING = 6;
    protected static final int FLAG_FALL_FLYING = 7;
    private static final EntityDataAccessor<Integer> DATA_AIR_SUPPLY_ID = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<Component>> DATA_CUSTOM_NAME = SynchedEntityData.defineId(
        Entity.class, EntityDataSerializers.OPTIONAL_COMPONENT
    );
    private static final EntityDataAccessor<Boolean> DATA_CUSTOM_NAME_VISIBLE = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_SILENT = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_NO_GRAVITY = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Pose> DATA_POSE = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.POSE);
    private static final EntityDataAccessor<Integer> DATA_TICKS_FROZEN = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.INT);
    private EntityInLevelCallback levelCallback = EntityInLevelCallback.NULL;
    private Vec3 packetCoordinates;
    public boolean noCulling;
    public boolean hasImpulse;
    private int portalCooldown;
    protected boolean isInsidePortal;
    protected int portalTime;
    protected BlockPos portalEntrancePos;
    private boolean invulnerable;
    protected UUID uuid = Mth.createInsecureUUID(this.random);
    protected String stringUUID = this.uuid.toString();
    private boolean hasGlowingTag;
    private final Set<String> tags = Sets.newHashSet();
    private final double[] pistonDeltas = new double[]{0.0, 0.0, 0.0};
    private long pistonDeltasGameTime;
    private EntityDimensions dimensions;
    private float eyeHeight;
    public boolean isInPowderSnow;
    public boolean wasInPowderSnow;
    public boolean wasOnFire;
    private float crystalSoundIntensity;
    private int lastCrystalSoundPlayTick;
    private boolean hasVisualFire;

    public Entity(EntityType<?> entityType, Level level) {
        this.type = entityType;
        this.level = level;
        this.dimensions = entityType.getDimensions();
        this.position = Vec3.ZERO;
        this.blockPosition = BlockPos.ZERO;
        this.packetCoordinates = Vec3.ZERO;
        this.entityData = new SynchedEntityData(this);
        this.entityData.define(DATA_SHARED_FLAGS_ID, (byte)0);
        this.entityData.define(DATA_AIR_SUPPLY_ID, this.getMaxAirSupply());
        this.entityData.define(DATA_CUSTOM_NAME_VISIBLE, false);
        this.entityData.define(DATA_CUSTOM_NAME, Optional.empty());
        this.entityData.define(DATA_SILENT, false);
        this.entityData.define(DATA_NO_GRAVITY, false);
        this.entityData.define(DATA_POSE, Pose.STANDING);
        this.entityData.define(DATA_TICKS_FROZEN, 0);
        this.defineSynchedData();
        this.setPos(0.0, 0.0, 0.0);
        this.eyeHeight = this.getEyeHeight(Pose.STANDING, this.dimensions);
    }

    public boolean isColliding(BlockPos blockPos, BlockState blockState) {
        VoxelShape voxelShape = blockState.getCollisionShape(this.level, blockPos, CollisionContext.of(this));
        VoxelShape voxelShape2 = voxelShape.move(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        return Shapes.joinIsNotEmpty(voxelShape2, Shapes.create(this.getBoundingBox()), BooleanOp.AND);
    }

    public int getTeamColor() {
        Team team = this.getTeam();
        return team != null && team.getColor().getColor() != null ? team.getColor().getColor() : 16777215;
    }

    /**
     * Returns true if the player is in spectator mode.
     */
    public boolean isSpectator() {
        return false;
    }

    public final void unRide() {
        if (this.isVehicle()) {
            this.ejectPassengers();
        }

        if (this.isPassenger()) {
            this.stopRiding();
        }
    }

    public void setPacketCoordinates(double x, double y, double z) {
        this.setPacketCoordinates(new Vec3(x, y, z));
    }

    public void setPacketCoordinates(Vec3 vec3) {
        this.packetCoordinates = vec3;
    }

    public Vec3 getPacketCoordinates() {
        return this.packetCoordinates;
    }

    public EntityType<?> getType() {
        return this.type;
    }

    @Override
    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Set<String> getTags() {
        return this.tags;
    }

    public boolean addTag(String tag) {
        return this.tags.size() >= 1024 ? false : this.tags.add(tag);
    }

    public boolean removeTag(String tag) {
        return this.tags.remove(tag);
    }

    /**
     * Called by the /kill command.
     */
    public void kill() {
        this.remove(Entity.RemovalReason.KILLED);
    }

    public final void discard() {
        this.remove(Entity.RemovalReason.DISCARDED);
    }

    protected abstract void defineSynchedData();

    public SynchedEntityData getEntityData() {
        return this.entityData;
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof Entity ? ((Entity)object).id == this.id : false;
    }

    @Override
    public int hashCode() {
        return this.id;
    }

    public void remove(Entity.RemovalReason removalReason) {
        this.setRemoved(removalReason);
        if (removalReason == Entity.RemovalReason.KILLED) {
            this.gameEvent(GameEvent.ENTITY_KILLED);
        }
    }

    public void onClientRemoval() {
    }

    public void setPose(Pose pose) {
        this.entityData.set(DATA_POSE, pose);
    }

    public Pose getPose() {
        return this.entityData.get(DATA_POSE);
    }

    public boolean closerThan(Entity entity, double distance) {
        double d = entity.position.x - this.position.x;
        double e = entity.position.y - this.position.y;
        double f = entity.position.z - this.position.z;
        return d * d + e * e + f * f < distance * distance;
    }

    /**
     * Sets the rotation of the entity.
     */
    protected void setRot(float yaw, float pitch) {
        this.setYRot(yaw % 360.0F);
        this.setXRot(pitch % 360.0F);
    }

    public final void setPos(Vec3 vec3) {
        this.setPos(vec3.x(), vec3.y(), vec3.z());
    }

    /**
     * Sets the x,y,z of the entity from the given parameters. Also seems to set up a bounding box.
     */
    public void setPos(double x, double y, double z) {
        this.setPosRaw(x, y, z);
        this.setBoundingBox(this.makeBoundingBox());
    }

    protected AABB makeBoundingBox() {
        return this.dimensions.makeBoundingBox(this.position);
    }

    /**
     * Recomputes this entity's bounding box so that it is positioned at this entity's X/Y/Z.
     */
    protected void reapplyPosition() {
        this.setPos(this.position.x, this.position.y, this.position.z);
    }

    public void turn(double yaw, double pitch) {
        float f = (float)pitch * 0.15F;
        float g = (float)yaw * 0.15F;
        this.setXRot(this.getXRot() + f);
        this.setYRot(this.getYRot() + g);
        this.setXRot(Mth.clamp(this.getXRot(), -90.0F, 90.0F));
        this.xRotO += f;
        this.yRotO += g;
        this.xRotO = Mth.clamp(this.xRotO, -90.0F, 90.0F);
        if (this.vehicle != null) {
            this.vehicle.onPassengerTurned(this);
        }
    }

    /**
     * Called to update the entity's position/logic.
     */
    public void tick() {
        this.baseTick();
    }

    /**
     * Gets called every tick from main Entity class
     */
    public void baseTick() {
        this.level.getProfiler().push("entityBaseTick");
        if (this.isPassenger() && this.getVehicle().isRemoved()) {
            this.stopRiding();
        }

        if (this.boardingCooldown > 0) {
            this.boardingCooldown--;
        }

        this.walkDistO = this.walkDist;
        this.xRotO = this.getXRot();
        this.yRotO = this.getYRot();
        this.handleNetherPortal();
        if (this.canSpawnSprintParticle()) {
            this.spawnSprintParticle();
        }

        this.wasInPowderSnow = this.isInPowderSnow;
        this.isInPowderSnow = false;
        this.updateInWaterStateAndDoFluidPushing();
        this.updateFluidOnEyes();
        this.updateSwimming();
        if (this.level.isClientSide) {
            this.clearFire();
        } else if (this.remainingFireTicks > 0) {
            if (this.fireImmune()) {
                this.setRemainingFireTicks(this.remainingFireTicks - 4);
                if (this.remainingFireTicks < 0) {
                    this.clearFire();
                }
            } else {
                if (this.remainingFireTicks % 20 == 0 && !this.isInLava()) {
                    this.hurt(DamageSource.ON_FIRE, 1.0F);
                }

                this.setRemainingFireTicks(this.remainingFireTicks - 1);
            }

            if (this.getTicksFrozen() > 0) {
                this.setTicksFrozen(0);
                this.level.levelEvent(null, 1009, this.blockPosition, 1);
            }
        }

        if (this.isInLava()) {
            this.lavaHurt();
            this.fallDistance *= 0.5F;
        }

        this.checkOutOfWorld();
        if (!this.level.isClientSide) {
            this.setSharedFlagOnFire(this.remainingFireTicks > 0);
        }

        this.firstTick = false;
        this.level.getProfiler().pop();
    }

    public void setSharedFlagOnFire(boolean bl) {
        this.setSharedFlag(0, bl || this.hasVisualFire);
    }

    public void checkOutOfWorld() {
        if (this.getY() < this.level.getMinBuildHeight() - 64) {
            this.outOfWorld();
        }
    }

    public void setPortalCooldown() {
        this.portalCooldown = this.getDimensionChangingDelay();
    }

    public boolean isOnPortalCooldown() {
        return this.portalCooldown > 0;
    }

    /**
     * Decrements the counter for the remaining time until the entity may use a portal again.
     */
    protected void processPortalCooldown() {
        if (this.isOnPortalCooldown()) {
            this.portalCooldown--;
        }
    }

    /**
     * Return the amount of time this entity should stay in a portal before being transported.
     */
    public int getPortalWaitTime() {
        return 0;
    }

    /**
     * Called whenever the entity is walking inside of lava.
     */
    public void lavaHurt() {
        if (!this.fireImmune()) {
            this.setSecondsOnFire(15);
            if (this.hurt(DamageSource.LAVA, 4.0F)) {
                this.playSound(SoundEvents.GENERIC_BURN, 0.4F, 2.0F + this.random.nextFloat() * 0.4F);
            }
        }
    }

    /**
     * Sets entity to burn for x amount of seconds, cannot lower amount of existing fire.
     */
    public void setSecondsOnFire(int seconds) {
        int i = seconds * 20;
        if (this instanceof LivingEntity) {
            i = ProtectionEnchantment.getFireAfterDampener((LivingEntity)this, i);
        }

        if (this.remainingFireTicks < i) {
            this.setRemainingFireTicks(i);
        }
    }

    public void setRemainingFireTicks(int ticks) {
        this.remainingFireTicks = ticks;
    }

    public int getRemainingFireTicks() {
        return this.remainingFireTicks;
    }

    /**
     * Removes fire from entity.
     */
    public void clearFire() {
        this.setRemainingFireTicks(0);
    }

    /**
     * sets the dead flag. Used when you fall off the bottom of the world.
     */
    protected void outOfWorld() {
        this.discard();
    }

    /**
     * Checks if the offset position from the entity's current position is inside of a liquid.
     */
    public boolean isFree(double x, double y, double z) {
        return this.isFree(this.getBoundingBox().move(x, y, z));
    }

    /**
     * Determines if a liquid is present within the specified AxisAlignedBB.
     */
    private boolean isFree(AABB bb) {
        return this.level.noCollision(this, bb) && !this.level.containsAnyLiquid(bb);
    }

    public void setOnGround(boolean grounded) {
        this.onGround = grounded;
    }

    public boolean isOnGround() {
        return this.onGround;
    }

    public void move(MoverType type, Vec3 pos) {
        if (this.noPhysics) {
            this.setPos(this.getX() + pos.x, this.getY() + pos.y, this.getZ() + pos.z);
        } else {
            this.wasOnFire = this.isOnFire();
            if (type == MoverType.PISTON) {
                pos = this.limitPistonMovement(pos);
                if (pos.equals(Vec3.ZERO)) {
                    return;
                }
            }

            this.level.getProfiler().push("move");
            if (this.stuckSpeedMultiplier.lengthSqr() > 1.0E-7) {
                pos = pos.multiply(this.stuckSpeedMultiplier);
                this.stuckSpeedMultiplier = Vec3.ZERO;
                this.setDeltaMovement(Vec3.ZERO);
            }

            pos = this.maybeBackOffFromEdge(pos, type);
            Vec3 vec3 = this.collide(pos);
            if (vec3.lengthSqr() > 1.0E-7) {
                this.setPos(this.getX() + vec3.x, this.getY() + vec3.y, this.getZ() + vec3.z);
            }

            this.level.getProfiler().pop();
            this.level.getProfiler().push("rest");
            this.horizontalCollision = !Mth.equal(pos.x, vec3.x) || !Mth.equal(pos.z, vec3.z);
            this.verticalCollision = pos.y != vec3.y;
            this.onGround = this.verticalCollision && pos.y < 0.0;
            BlockPos blockPos = this.getOnPos();
            BlockState blockState = this.level.getBlockState(blockPos);
            this.checkFallDamage(vec3.y, this.onGround, blockState, blockPos);
            if (this.isRemoved()) {
                this.level.getProfiler().pop();
            } else {
                Vec3 vec32 = this.getDeltaMovement();
                if (pos.x != vec3.x) {
                    this.setDeltaMovement(0.0, vec32.y, vec32.z);
                }

                if (pos.z != vec3.z) {
                    this.setDeltaMovement(vec32.x, vec32.y, 0.0);
                }

                Block block = blockState.getBlock();
                if (pos.y != vec3.y) {
                    block.updateEntityAfterFallOn(this.level, this);
                }

                if (this.onGround && !this.isSteppingCarefully()) {
                    block.stepOn(this.level, blockPos, blockState, this);
                }

                Entity.MovementEmission movementEmission = this.getMovementEmission();
                if (movementEmission.emitsAnything() && !this.isPassenger()) {
                    double d = vec3.x;
                    double e = vec3.y;
                    double f = vec3.z;
                    this.flyDist = (float)(this.flyDist + vec3.length() * 0.6);
                    if (!blockState.is(BlockTags.CLIMBABLE) && !blockState.is(Blocks.POWDER_SNOW)) {
                        e = 0.0;
                    }

                    this.walkDist = this.walkDist + (float)vec3.horizontalDistance() * 0.6F;
                    this.moveDist = this.moveDist + (float)Math.sqrt(d * d + e * e + f * f) * 0.6F;
                    if (this.moveDist > this.nextStep && !blockState.isAir()) {
                        this.nextStep = this.nextStep();
                        if (this.isInWater()) {
                            if (movementEmission.emitsSounds()) {
                                Entity entity = this.isVehicle() && this.getControllingPassenger() != null ? this.getControllingPassenger() : this;
                                float g = entity == this ? 0.35F : 0.4F;
                                Vec3 vec33 = entity.getDeltaMovement();
                                float h = Math.min(1.0F, (float)Math.sqrt(vec33.x * vec33.x * 0.2F + vec33.y * vec33.y + vec33.z * vec33.z * 0.2F) * g);
                                this.playSwimSound(h);
                            }

                            if (movementEmission.emitsEvents()) {
                                this.gameEvent(GameEvent.SWIM);
                            }
                        } else {
                            if (movementEmission.emitsSounds()) {
                                this.playAmethystStepSound(blockState);
                                this.playStepSound(blockPos, blockState);
                            }

                            if (movementEmission.emitsEvents() && !blockState.is(BlockTags.OCCLUDES_VIBRATION_SIGNALS)) {
                                this.gameEvent(GameEvent.STEP);
                            }
                        }
                    } else if (blockState.isAir()) {
                        this.processFlappingMovement();
                    }
                }

                this.tryCheckInsideBlocks();
                float i = this.getBlockSpeedFactor();
                this.setDeltaMovement(this.getDeltaMovement().multiply(i, 1.0, i));
                if (this.level
                    .getBlockStatesIfLoaded(this.getBoundingBox().deflate(1.0E-6))
                    .noneMatch(blockStatex -> blockStatex.is(BlockTags.FIRE) || blockStatex.is(Blocks.LAVA))) {
                    if (this.remainingFireTicks <= 0) {
                        this.setRemainingFireTicks(-this.getFireImmuneTicks());
                    }

                    if (this.wasOnFire && (this.isInPowderSnow || this.isInWaterRainOrBubble())) {
                        this.playEntityOnFireExtinguishedSound();
                    }
                }

                if (this.isOnFire() && (this.isInPowderSnow || this.isInWaterRainOrBubble())) {
                    this.setRemainingFireTicks(-this.getFireImmuneTicks());
                }

                this.level.getProfiler().pop();
            }
        }
    }

    protected void tryCheckInsideBlocks() {
        try {
            this.checkInsideBlocks();
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, "Checking entity block collision");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being checked for collision");
            this.fillCrashReportCategory(crashReportCategory);
            throw new ReportedException(crashReport);
        }
    }

    protected void playEntityOnFireExtinguishedSound() {
        this.playSound(SoundEvents.GENERIC_EXTINGUISH_FIRE, 0.7F, 1.6F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
    }

    protected void processFlappingMovement() {
        if (this.isFlapping()) {
            this.onFlap();
            if (this.getMovementEmission().emitsEvents()) {
                this.gameEvent(GameEvent.FLAP);
            }
        }
    }

    public BlockPos getOnPos() {
        int i = Mth.floor(this.position.x);
        int j = Mth.floor(this.position.y - 0.2F);
        int k = Mth.floor(this.position.z);
        BlockPos blockPos = new BlockPos(i, j, k);
        if (this.level.getBlockState(blockPos).isAir()) {
            BlockPos blockPos2 = blockPos.below();
            BlockState blockState = this.level.getBlockState(blockPos2);
            if (blockState.is(BlockTags.FENCES) || blockState.is(BlockTags.WALLS) || blockState.getBlock() instanceof FenceGateBlock) {
                return blockPos2;
            }
        }

        return blockPos;
    }

    protected float getBlockJumpFactor() {
        float f = this.level.getBlockState(this.blockPosition()).getBlock().getJumpFactor();
        float g = this.level.getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getBlock().getJumpFactor();
        return f == 1.0 ? g : f;
    }

    protected float getBlockSpeedFactor() {
        BlockState blockState = this.level.getBlockState(this.blockPosition());
        float f = blockState.getBlock().getSpeedFactor();
        if (!blockState.is(Blocks.WATER) && !blockState.is(Blocks.BUBBLE_COLUMN)) {
            return f == 1.0 ? this.level.getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getBlock().getSpeedFactor() : f;
        } else {
            return f;
        }
    }

    protected BlockPos getBlockPosBelowThatAffectsMyMovement() {
        return new BlockPos(this.position.x, this.getBoundingBox().minY - 0.5000001, this.position.z);
    }

    protected Vec3 maybeBackOffFromEdge(Vec3 vec, MoverType mover) {
        return vec;
    }

    protected Vec3 limitPistonMovement(Vec3 pos) {
        if (pos.lengthSqr() <= 1.0E-7) {
            return pos;
        }

        long l = this.level.getGameTime();
        if (l != this.pistonDeltasGameTime) {
            Arrays.fill(this.pistonDeltas, 0.0);
            this.pistonDeltasGameTime = l;
        }

        if (pos.x != 0.0) {
            double d = this.applyPistonMovementRestriction(Direction.Axis.X, pos.x);
            return Math.abs(d) <= 1.0E-5F ? Vec3.ZERO : new Vec3(d, 0.0, 0.0);
        } else if (pos.y != 0.0) {
            double e = this.applyPistonMovementRestriction(Direction.Axis.Y, pos.y);
            return Math.abs(e) <= 1.0E-5F ? Vec3.ZERO : new Vec3(0.0, e, 0.0);
        } else if (pos.z != 0.0) {
            double f = this.applyPistonMovementRestriction(Direction.Axis.Z, pos.z);
            return Math.abs(f) <= 1.0E-5F ? Vec3.ZERO : new Vec3(0.0, 0.0, f);
        } else {
            return Vec3.ZERO;
        }
    }

    private double applyPistonMovementRestriction(Direction.Axis axis, double distance) {
        int i = axis.ordinal();
        double d = Mth.clamp(distance + this.pistonDeltas[i], -0.51, 0.51);
        distance = d - this.pistonDeltas[i];
        this.pistonDeltas[i] = d;
        return distance;
    }

    /**
     * Given a motion vector, return an updated vector that takes into account restrictions such as collisions (from all directions) and step-up from stepHeight
     */
    private Vec3 collide(Vec3 vec) {
        AABB aABB = this.getBoundingBox();
        CollisionContext collisionContext = CollisionContext.of(this);
        VoxelShape voxelShape = this.level.getWorldBorder().getCollisionShape();
        Stream<VoxelShape> stream = Shapes.joinIsNotEmpty(voxelShape, Shapes.create(aABB.deflate(1.0E-7)), BooleanOp.AND)
            ? Stream.empty()
            : Stream.of(voxelShape);
        Stream<VoxelShape> stream2 = this.level.getEntityCollisions(this, aABB.expandTowards(vec), entity -> true);
        RewindableStream<VoxelShape> rewindableStream = new RewindableStream<>(Stream.concat(stream2, stream));
        Vec3 vec3 = vec.lengthSqr() == 0.0 ? vec : collideBoundingBoxHeuristically(this, vec, aABB, this.level, collisionContext, rewindableStream);
        boolean bl = vec.x != vec3.x;
        boolean bl2 = vec.y != vec3.y;
        boolean bl3 = vec.z != vec3.z;
        boolean bl4 = this.onGround || bl2 && vec.y < 0.0;
        if (this.maxUpStep > 0.0F && bl4 && (bl || bl3)) {
            Vec3 vec32 = collideBoundingBoxHeuristically(this, new Vec3(vec.x, this.maxUpStep, vec.z), aABB, this.level, collisionContext, rewindableStream);
            Vec3 vec33 = collideBoundingBoxHeuristically(
                this, new Vec3(0.0, this.maxUpStep, 0.0), aABB.expandTowards(vec.x, 0.0, vec.z), this.level, collisionContext, rewindableStream
            );
            if (vec33.y < this.maxUpStep) {
                Vec3 vec34 = collideBoundingBoxHeuristically(
                        this, new Vec3(vec.x, 0.0, vec.z), aABB.move(vec33), this.level, collisionContext, rewindableStream
                    )
                    .add(vec33);
                if (vec34.horizontalDistanceSqr() > vec32.horizontalDistanceSqr()) {
                    vec32 = vec34;
                }
            }

            if (vec32.horizontalDistanceSqr() > vec3.horizontalDistanceSqr()) {
                return vec32.add(
                    collideBoundingBoxHeuristically(
                        this, new Vec3(0.0, -vec32.y + vec.y, 0.0), aABB.move(vec32), this.level, collisionContext, rewindableStream
                    )
                );
            }
        }

        return vec3;
    }

    public static Vec3 collideBoundingBoxHeuristically(
        @Nullable Entity entity, Vec3 vec, AABB collisionBox, Level level, CollisionContext context, RewindableStream<VoxelShape> potentialHits
    ) {
        boolean bl = vec.x == 0.0;
        boolean bl2 = vec.y == 0.0;
        boolean bl3 = vec.z == 0.0;
        if ((!bl || !bl2) && (!bl || !bl3) && (!bl2 || !bl3)) {
            RewindableStream<VoxelShape> rewindableStream = new RewindableStream<>(
                Stream.concat(potentialHits.getStream(), level.getBlockCollisions(entity, collisionBox.expandTowards(vec)))
            );
            return collideBoundingBoxLegacy(vec, collisionBox, rewindableStream);
        } else {
            return collideBoundingBox(vec, collisionBox, level, context, potentialHits);
        }
    }

    public static Vec3 collideBoundingBoxLegacy(Vec3 vec, AABB collisionBox, RewindableStream<VoxelShape> potentialHits) {
        double d = vec.x;
        double e = vec.y;
        double f = vec.z;
        if (e != 0.0) {
            e = Shapes.collide(Direction.Axis.Y, collisionBox, potentialHits.getStream(), e);
            if (e != 0.0) {
                collisionBox = collisionBox.move(0.0, e, 0.0);
            }
        }

        boolean bl = Math.abs(d) < Math.abs(f);
        if (bl && f != 0.0) {
            f = Shapes.collide(Direction.Axis.Z, collisionBox, potentialHits.getStream(), f);
            if (f != 0.0) {
                collisionBox = collisionBox.move(0.0, 0.0, f);
            }
        }

        if (d != 0.0) {
            d = Shapes.collide(Direction.Axis.X, collisionBox, potentialHits.getStream(), d);
            if (!bl && d != 0.0) {
                collisionBox = collisionBox.move(d, 0.0, 0.0);
            }
        }

        if (!bl && f != 0.0) {
            f = Shapes.collide(Direction.Axis.Z, collisionBox, potentialHits.getStream(), f);
        }

        return new Vec3(d, e, f);
    }

    public static Vec3 collideBoundingBox(
        Vec3 vec, AABB collisionBox, LevelReader level, CollisionContext selectionContext, RewindableStream<VoxelShape> potentialHits
    ) {
        double d = vec.x;
        double e = vec.y;
        double f = vec.z;
        if (e != 0.0) {
            e = Shapes.collide(Direction.Axis.Y, collisionBox, level, e, selectionContext, potentialHits.getStream());
            if (e != 0.0) {
                collisionBox = collisionBox.move(0.0, e, 0.0);
            }
        }

        boolean bl = Math.abs(d) < Math.abs(f);
        if (bl && f != 0.0) {
            f = Shapes.collide(Direction.Axis.Z, collisionBox, level, f, selectionContext, potentialHits.getStream());
            if (f != 0.0) {
                collisionBox = collisionBox.move(0.0, 0.0, f);
            }
        }

        if (d != 0.0) {
            d = Shapes.collide(Direction.Axis.X, collisionBox, level, d, selectionContext, potentialHits.getStream());
            if (!bl && d != 0.0) {
                collisionBox = collisionBox.move(d, 0.0, 0.0);
            }
        }

        if (!bl && f != 0.0) {
            f = Shapes.collide(Direction.Axis.Z, collisionBox, level, f, selectionContext, potentialHits.getStream());
        }

        return new Vec3(d, e, f);
    }

    protected float nextStep() {
        return (int)this.moveDist + 1;
    }

    protected SoundEvent getSwimSound() {
        return SoundEvents.GENERIC_SWIM;
    }

    protected SoundEvent getSwimSplashSound() {
        return SoundEvents.GENERIC_SPLASH;
    }

    protected SoundEvent getSwimHighSpeedSplashSound() {
        return SoundEvents.GENERIC_SPLASH;
    }

    protected void checkInsideBlocks() {
        AABB aABB = this.getBoundingBox();
        BlockPos blockPos = new BlockPos(aABB.minX + 0.001, aABB.minY + 0.001, aABB.minZ + 0.001);
        BlockPos blockPos2 = new BlockPos(aABB.maxX - 0.001, aABB.maxY - 0.001, aABB.maxZ - 0.001);
        if (this.level.hasChunksAt(blockPos, blockPos2)) {
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

            for (int i = blockPos.getX(); i <= blockPos2.getX(); i++) {
                for (int j = blockPos.getY(); j <= blockPos2.getY(); j++) {
                    for (int k = blockPos.getZ(); k <= blockPos2.getZ(); k++) {
                        mutableBlockPos.set(i, j, k);
                        BlockState blockState = this.level.getBlockState(mutableBlockPos);

                        try {
                            blockState.entityInside(this.level, mutableBlockPos, this);
                            this.onInsideBlock(blockState);
                        } catch (Throwable throwable) {
                            CrashReport crashReport = CrashReport.forThrowable(throwable, "Colliding entity with block");
                            CrashReportCategory crashReportCategory = crashReport.addCategory("Block being collided with");
                            CrashReportCategory.populateBlockDetails(crashReportCategory, this.level, mutableBlockPos, blockState);
                            throw new ReportedException(crashReport);
                        }
                    }
                }
            }
        }
    }

    protected void onInsideBlock(BlockState state) {
    }

    public void gameEvent(GameEvent gameEvent, @Nullable Entity entity, BlockPos blockPos) {
        this.level.gameEvent(entity, gameEvent, blockPos);
    }

    public void gameEvent(GameEvent gameEvent, @Nullable Entity entity) {
        this.gameEvent(gameEvent, entity, this.blockPosition);
    }

    public void gameEvent(GameEvent gameEvent, BlockPos blockPos) {
        this.gameEvent(gameEvent, this, blockPos);
    }

    public void gameEvent(GameEvent gameEvent) {
        this.gameEvent(gameEvent, this.blockPosition);
    }

    protected void playStepSound(BlockPos pos, BlockState block) {
        if (!block.getMaterial().isLiquid()) {
            BlockState blockState = this.level.getBlockState(pos.above());
            SoundType soundType = blockState.is(BlockTags.INSIDE_STEP_SOUND_BLOCKS) ? blockState.getSoundType() : block.getSoundType();
            this.playSound(soundType.getStepSound(), soundType.getVolume() * 0.15F, soundType.getPitch());
        }
    }

    private void playAmethystStepSound(BlockState blockState) {
        if (blockState.is(BlockTags.CRYSTAL_SOUND_BLOCKS) && this.tickCount >= this.lastCrystalSoundPlayTick + 20) {
            this.crystalSoundIntensity = (float)(this.crystalSoundIntensity * Math.pow(0.997F, this.tickCount - this.lastCrystalSoundPlayTick));
            this.crystalSoundIntensity = Math.min(1.0F, this.crystalSoundIntensity + 0.07F);
            float f = 0.5F + this.crystalSoundIntensity * this.random.nextFloat() * 1.2F;
            float g = 0.1F + this.crystalSoundIntensity * 1.2F;
            this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, g, f);
            this.lastCrystalSoundPlayTick = this.tickCount;
        }
    }

    protected void playSwimSound(float volume) {
        this.playSound(this.getSwimSound(), volume, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
    }

    protected void onFlap() {
    }

    protected boolean isFlapping() {
        return false;
    }

    public void playSound(SoundEvent sound, float volume, float pitch) {
        if (!this.isSilent()) {
            this.level.playSound(null, this.getX(), this.getY(), this.getZ(), sound, this.getSoundSource(), volume, pitch);
        }
    }

    /**
     * @return True if this entity will not play sounds
     */
    public boolean isSilent() {
        return this.entityData.get(DATA_SILENT);
    }

    /**
     * When set to true the entity will not play sounds.
     */
    public void setSilent(boolean isSilent) {
        this.entityData.set(DATA_SILENT, isSilent);
    }

    public boolean isNoGravity() {
        return this.entityData.get(DATA_NO_GRAVITY);
    }

    public void setNoGravity(boolean noGravity) {
        this.entityData.set(DATA_NO_GRAVITY, noGravity);
    }

    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.ALL;
    }

    public boolean occludesVibrations() {
        return false;
    }

    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
        if (onGround) {
            if (this.fallDistance > 0.0F) {
                state.getBlock().fallOn(this.level, state, pos, this, this.fallDistance);
                if (!state.is(BlockTags.OCCLUDES_VIBRATION_SIGNALS)) {
                    this.gameEvent(GameEvent.HIT_GROUND);
                }
            }

            this.fallDistance = 0.0F;
        } else if (y < 0.0) {
            this.fallDistance = (float)(this.fallDistance - y);
        }
    }

    public boolean fireImmune() {
        return this.getType().fireImmune();
    }

    public boolean causeFallDamage(float f, float g, DamageSource damageSource) {
        if (this.isVehicle()) {
            for (Entity entity : this.getPassengers()) {
                entity.causeFallDamage(f, g, damageSource);
            }
        }

        return false;
    }

    /**
     * Checks if this entity is inside water (if inWater field is true as a result of handleWaterMovement() returning true)
     */
    public boolean isInWater() {
        return this.wasTouchingWater;
    }

    private boolean isInRain() {
        BlockPos blockPos = this.blockPosition();
        return this.level.isRainingAt(blockPos) || this.level.isRainingAt(new BlockPos(blockPos.getX(), this.getBoundingBox().maxY, blockPos.getZ()));
    }

    private boolean isInBubbleColumn() {
        return this.level.getBlockState(this.blockPosition()).is(Blocks.BUBBLE_COLUMN);
    }

    /**
     * Checks if this entity is either in water or on an open air block in rain (used in wolves).
     */
    public boolean isInWaterOrRain() {
        return this.isInWater() || this.isInRain();
    }

    public boolean isInWaterRainOrBubble() {
        return this.isInWater() || this.isInRain() || this.isInBubbleColumn();
    }

    public boolean isInWaterOrBubble() {
        return this.isInWater() || this.isInBubbleColumn();
    }

    public boolean isUnderWater() {
        return this.wasEyeInWater && this.isInWater();
    }

    public void updateSwimming() {
        if (this.isSwimming()) {
            this.setSwimming(this.isSprinting() && this.isInWater() && !this.isPassenger());
        } else {
            this.setSwimming(this.isSprinting() && this.isUnderWater() && !this.isPassenger());
        }
    }

    protected boolean updateInWaterStateAndDoFluidPushing() {
        this.fluidHeight.clear();
        this.updateInWaterStateAndDoWaterCurrentPushing();
        double d = this.level.dimensionType().ultraWarm() ? 0.007 : 0.0023333333333333335;
        boolean bl = this.updateFluidHeightAndDoFluidPushing(FluidTags.LAVA, d);
        return this.isInWater() || bl;
    }

    void updateInWaterStateAndDoWaterCurrentPushing() {
        if (this.getVehicle() instanceof Boat) {
            this.wasTouchingWater = false;
        } else if (this.updateFluidHeightAndDoFluidPushing(FluidTags.WATER, 0.014)) {
            if (!this.wasTouchingWater && !this.firstTick) {
                this.doWaterSplashEffect();
            }

            this.fallDistance = 0.0F;
            this.wasTouchingWater = true;
            this.clearFire();
        } else {
            this.wasTouchingWater = false;
        }
    }

    private void updateFluidOnEyes() {
        this.wasEyeInWater = this.isEyeInFluid(FluidTags.WATER);
        this.fluidOnEyes = null;
        double d = this.getEyeY() - 0.11111111F;
        if (!(this.getVehicle() instanceof Boat boat && !boat.isUnderWater() && boat.getBoundingBox().maxY >= d && boat.getBoundingBox().minY <= d)) {
            BlockPos blockPos = new BlockPos(this.getX(), d, this.getZ());
            FluidState fluidState = this.level.getFluidState(blockPos);

            for (Tag<Fluid> tag : FluidTags.getStaticTags()) {
                if (fluidState.is(tag)) {
                    double e = blockPos.getY() + fluidState.getHeight(this.level, blockPos);
                    if (e > d) {
                        this.fluidOnEyes = tag;
                    }

                    return;
                }
            }
        }
    }

    /**
     * Plays the {@link #getSplashSound() splash sound}, and the {@link ParticleType#WATER_BUBBLE} and {@link ParticleType#WATER_SPLASH} particles.
     */
    protected void doWaterSplashEffect() {
        Entity entity = this.isVehicle() && this.getControllingPassenger() != null ? this.getControllingPassenger() : this;
        float f = entity == this ? 0.2F : 0.9F;
        Vec3 vec3 = entity.getDeltaMovement();
        float g = Math.min(1.0F, (float)Math.sqrt(vec3.x * vec3.x * 0.2F + vec3.y * vec3.y + vec3.z * vec3.z * 0.2F) * f);
        if (g < 0.25F) {
            this.playSound(this.getSwimSplashSound(), g, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
        } else {
            this.playSound(this.getSwimHighSpeedSplashSound(), g, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
        }

        float h = Mth.floor(this.getY());

        for (int i = 0; i < 1.0F + this.dimensions.width * 20.0F; i++) {
            double d = (this.random.nextDouble() * 2.0 - 1.0) * this.dimensions.width;
            double e = (this.random.nextDouble() * 2.0 - 1.0) * this.dimensions.width;
            this.level.addParticle(ParticleTypes.BUBBLE, this.getX() + d, h + 1.0F, this.getZ() + e, vec3.x, vec3.y - this.random.nextDouble() * 0.2F, vec3.z);
        }

        for (int j = 0; j < 1.0F + this.dimensions.width * 20.0F; j++) {
            double k = (this.random.nextDouble() * 2.0 - 1.0) * this.dimensions.width;
            double l = (this.random.nextDouble() * 2.0 - 1.0) * this.dimensions.width;
            this.level.addParticle(ParticleTypes.SPLASH, this.getX() + k, h + 1.0F, this.getZ() + l, vec3.x, vec3.y, vec3.z);
        }

        this.gameEvent(GameEvent.SPLASH);
    }

    protected BlockState getBlockStateOn() {
        return this.level.getBlockState(this.getOnPos());
    }

    public boolean canSpawnSprintParticle() {
        return this.isSprinting() && !this.isInWater() && !this.isSpectator() && !this.isCrouching() && !this.isInLava() && this.isAlive();
    }

    protected void spawnSprintParticle() {
        int i = Mth.floor(this.getX());
        int j = Mth.floor(this.getY() - 0.2F);
        int k = Mth.floor(this.getZ());
        BlockPos blockPos = new BlockPos(i, j, k);
        BlockState blockState = this.level.getBlockState(blockPos);
        if (blockState.getRenderShape() != RenderShape.INVISIBLE) {
            Vec3 vec3 = this.getDeltaMovement();
            this.level
                .addParticle(
                    new BlockParticleOption(ParticleTypes.BLOCK, blockState),
                    this.getX() + (this.random.nextDouble() - 0.5) * this.dimensions.width,
                    this.getY() + 0.1,
                    this.getZ() + (this.random.nextDouble() - 0.5) * this.dimensions.width,
                    vec3.x * -4.0,
                    1.5,
                    vec3.z * -4.0
                );
        }
    }

    public boolean isEyeInFluid(Tag<Fluid> tag) {
        return this.fluidOnEyes == tag;
    }

    public boolean isInLava() {
        return !this.firstTick && this.fluidHeight.getDouble(FluidTags.LAVA) > 0.0;
    }

    public void moveRelative(float amount, Vec3 relative) {
        Vec3 vec3 = getInputVector(relative, amount, this.getYRot());
        this.setDeltaMovement(this.getDeltaMovement().add(vec3));
    }

    private static Vec3 getInputVector(Vec3 relative, float motionScaler, float facing) {
        double d = relative.lengthSqr();
        if (d < 1.0E-7) {
            return Vec3.ZERO;
        }

        Vec3 vec3 = (d > 1.0 ? relative.normalize() : relative).scale(motionScaler);
        float f = Mth.sin(facing * (float) (Math.PI / 180.0));
        float g = Mth.cos(facing * (float) (Math.PI / 180.0));
        return new Vec3(vec3.x * g - vec3.z * f, vec3.y, vec3.z * g + vec3.x * f);
    }

    /**
     * Gets how bright this entity is.
     */
    public float getBrightness() {
        return this.level.hasChunkAt(this.getBlockX(), this.getBlockZ())
            ? this.level.getBrightness(new BlockPos(this.getX(), this.getEyeY(), this.getZ()))
            : 0.0F;
    }

    /**
     * Sets position and rotation, clamping and wrapping params to valid values. Used by network code.
     */
    public void absMoveTo(double x, double y, double z, float yaw, float pitch) {
        this.absMoveTo(x, y, z);
        this.setYRot(yaw % 360.0F);
        this.setXRot(Mth.clamp(pitch, -90.0F, 90.0F) % 360.0F);
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
    }

    public void absMoveTo(double x, double y, double z) {
        double d = Mth.clamp(x, -3.0E7, 3.0E7);
        double e = Mth.clamp(z, -3.0E7, 3.0E7);
        this.xo = d;
        this.yo = y;
        this.zo = e;
        this.setPos(d, y, e);
    }

    public void moveTo(Vec3 vec) {
        this.moveTo(vec.x, vec.y, vec.z);
    }

    public void moveTo(double x, double y, double z) {
        this.moveTo(x, y, z, this.getYRot(), this.getXRot());
    }

    public void moveTo(BlockPos pos, float rotationYaw, float rotationPitch) {
        this.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, rotationYaw, rotationPitch);
    }

    /**
     * Sets the location and Yaw/Pitch of an entity in the world
     */
    public void moveTo(double x, double y, double z, float yaw, float pitch) {
        this.setPosRaw(x, y, z);
        this.setYRot(yaw);
        this.setXRot(pitch);
        this.setOldPosAndRot();
        this.reapplyPosition();
    }

    public final void setOldPosAndRot() {
        double d = this.getX();
        double e = this.getY();
        double f = this.getZ();
        this.xo = d;
        this.yo = e;
        this.zo = f;
        this.xOld = d;
        this.yOld = e;
        this.zOld = f;
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
    }

    /**
     * Returns the distance to the entity.
     */
    public float distanceTo(Entity entity) {
        float f = (float)(this.getX() - entity.getX());
        float g = (float)(this.getY() - entity.getY());
        float h = (float)(this.getZ() - entity.getZ());
        return Mth.sqrt(f * f + g * g + h * h);
    }

    /**
     * Gets the squared distance to the position.
     */
    public double distanceToSqr(double x, double y, double z) {
        double d = this.getX() - x;
        double e = this.getY() - y;
        double f = this.getZ() - z;
        return d * d + e * e + f * f;
    }

    /**
     * Returns the squared distance to the entity.
     */
    public double distanceToSqr(Entity entity) {
        return this.distanceToSqr(entity.position());
    }

    public double distanceToSqr(Vec3 vec) {
        double d = this.getX() - vec.x;
        double e = this.getY() - vec.y;
        double f = this.getZ() - vec.z;
        return d * d + e * e + f * f;
    }

    /**
     * Called by a player entity when they collide with an entity
     */
    public void playerTouch(Player entity) {
    }

    /**
     * Applies a velocity to the entities, to push them away from eachother.
     */
    public void push(Entity entity) {
        if (!this.isPassengerOfSameVehicle(entity)) {
            if (!entity.noPhysics && !this.noPhysics) {
                double d = entity.getX() - this.getX();
                double e = entity.getZ() - this.getZ();
                double f = Mth.absMax(d, e);
                if (f >= 0.01F) {
                    f = Math.sqrt(f);
                    d /= f;
                    e /= f;
                    double g = 1.0 / f;
                    if (g > 1.0) {
                        g = 1.0;
                    }

                    d *= g;
                    e *= g;
                    d *= 0.05F;
                    e *= 0.05F;
                    if (!this.isVehicle()) {
                        this.push(-d, 0.0, -e);
                    }

                    if (!entity.isVehicle()) {
                        entity.push(d, 0.0, e);
                    }
                }
            }
        }
    }

    /**
     * Adds to the current velocity of the entity, and sets {@link #isAirBorne} to true.
     */
    public void push(double x, double y, double z) {
        this.setDeltaMovement(this.getDeltaMovement().add(x, y, z));
        this.hasImpulse = true;
    }

    /**
     * Marks this entity's velocity as changed, so that it can be re-synced with the client later
     */
    protected void markHurt() {
        this.hurtMarked = true;
    }

    /**
     * Called when the entity is attacked.
     */
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
            return false;
        }

        this.markHurt();
        return false;
    }

    /**
     * interpolated look vector
     */
    public final Vec3 getViewVector(float partialTicks) {
        return this.calculateViewVector(this.getViewXRot(partialTicks), this.getViewYRot(partialTicks));
    }

    /**
     * Gets the current pitch of the entity.
     */
    public float getViewXRot(float partialTicks) {
        return partialTicks == 1.0F ? this.getXRot() : Mth.lerp(partialTicks, this.xRotO, this.getXRot());
    }

    /**
     * Gets the current yaw of the entity
     */
    public float getViewYRot(float partialTicks) {
        return partialTicks == 1.0F ? this.getYRot() : Mth.lerp(partialTicks, this.yRotO, this.getYRot());
    }

    /**
     * Creates a Vec3 using the pitch and yaw of the entities rotation.
     */
    protected final Vec3 calculateViewVector(float pitch, float yaw) {
        float f = pitch * (float) (Math.PI / 180.0);
        float g = -yaw * (float) (Math.PI / 180.0);
        float h = Mth.cos(g);
        float i = Mth.sin(g);
        float j = Mth.cos(f);
        float k = Mth.sin(f);
        return new Vec3(i * j, -k, h * j);
    }

    public final Vec3 getUpVector(float partialTicks) {
        return this.calculateUpVector(this.getViewXRot(partialTicks), this.getViewYRot(partialTicks));
    }

    protected final Vec3 calculateUpVector(float pitch, float yaw) {
        return this.calculateViewVector(pitch - 90.0F, yaw);
    }

    public final Vec3 getEyePosition() {
        return new Vec3(this.getX(), this.getEyeY(), this.getZ());
    }

    public final Vec3 getEyePosition(float partialTicks) {
        double d = Mth.lerp(partialTicks, this.xo, this.getX());
        double e = Mth.lerp(partialTicks, this.yo, this.getY()) + this.getEyeHeight();
        double f = Mth.lerp(partialTicks, this.zo, this.getZ());
        return new Vec3(d, e, f);
    }

    public Vec3 getLightProbePosition(float partialTicks) {
        return this.getEyePosition(partialTicks);
    }

    public final Vec3 getPosition(float partialTicks) {
        double d = Mth.lerp(partialTicks, this.xo, this.getX());
        double e = Mth.lerp(partialTicks, this.yo, this.getY());
        double f = Mth.lerp(partialTicks, this.zo, this.getZ());
        return new Vec3(d, e, f);
    }

    public HitResult pick(double rayTraceDistance, float partialTicks, boolean rayTraceFluids) {
        Vec3 vec3 = this.getEyePosition(partialTicks);
        Vec3 vec32 = this.getViewVector(partialTicks);
        Vec3 vec33 = vec3.add(vec32.x * rayTraceDistance, vec32.y * rayTraceDistance, vec32.z * rayTraceDistance);
        return this.level.clip(new ClipContext(vec3, vec33, ClipContext.Block.OUTLINE, rayTraceFluids ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE, this));
    }

    /**
     * Returns true if other Entities should be prevented from moving through this Entity.
     */
    public boolean isPickable() {
        return false;
    }

    /**
     * Returns true if this entity should push and be pushed by other entities when colliding.
     */
    public boolean isPushable() {
        return false;
    }

    public void awardKillScore(Entity killed, int scoreValue, DamageSource damageSource) {
        if (killed instanceof ServerPlayer) {
            CriteriaTriggers.ENTITY_KILLED_PLAYER.trigger((ServerPlayer)killed, this, damageSource);
        }
    }

    public boolean shouldRender(double x, double y, double z) {
        double d = this.getX() - x;
        double e = this.getY() - y;
        double f = this.getZ() - z;
        double g = d * d + e * e + f * f;
        return this.shouldRenderAtSqrDistance(g);
    }

    /**
     * Checks if the entity is in range to render.
     */
    public boolean shouldRenderAtSqrDistance(double distance) {
        double d = this.getBoundingBox().getSize();
        if (Double.isNaN(d)) {
            d = 1.0;
        }

        d *= 64.0 * viewScale;
        return distance < d * d;
    }

    /**
     * Writes this entity to NBT, unless it has been removed. Also writes this entity's passengers, and the entity type ID (so the produced NBT is sufficient to recreate the entity).
     * 
     * Generally, {@link #writeUnlessPassenger} or {@link #writeWithoutTypeId} should be used instead of this method.
     * 
     * @return True if the entity was written (and the passed compound should be saved)" false if the entity was not written.
     */
    public boolean saveAsPassenger(CompoundTag compound) {
        if (this.removalReason != null && !this.removalReason.shouldSave()) {
            return false;
        }

        String string = this.getEncodeId();
        if (string == null) {
            return false;
        }

        compound.putString("id", string);
        this.saveWithoutId(compound);
        return true;
    }

    /**
     * Writes this entity to NBT, unless it has been removed or it is a passenger. Also writes this entity's passengers, and the entity type ID (so the produced NBT is sufficient to recreate the entity).
     * To always write the entity, use {@link #writeWithoutTypeId}.
     * 
     * @return True if the entity was written (and the passed compound should be saved)" false if the entity was not written.
     */
    public boolean save(CompoundTag compound) {
        return this.isPassenger() ? false : this.saveAsPassenger(compound);
    }

    /**
     * Writes this entity, including passengers, to NBT, regardless as to whether or not it is removed or a passenger. Does <b>not</b> include the entity's type ID, so the NBT is insufficient to recreate the entity using {@link AnvilChunkLoader#readWorldEntity}. Use {@link #writeUnlessPassenger} for that purpose.
     */
    public CompoundTag saveWithoutId(CompoundTag compound) {
        try {
            if (this.vehicle != null) {
                compound.put("Pos", this.newDoubleList(this.vehicle.getX(), this.getY(), this.vehicle.getZ()));
            } else {
                compound.put("Pos", this.newDoubleList(this.getX(), this.getY(), this.getZ()));
            }

            Vec3 vec3 = this.getDeltaMovement();
            compound.put("Motion", this.newDoubleList(vec3.x, vec3.y, vec3.z));
            compound.put("Rotation", this.newFloatList(this.getYRot(), this.getXRot()));
            compound.putFloat("FallDistance", this.fallDistance);
            compound.putShort("Fire", (short)this.remainingFireTicks);
            compound.putShort("Air", (short)this.getAirSupply());
            compound.putBoolean("OnGround", this.onGround);
            compound.putBoolean("Invulnerable", this.invulnerable);
            compound.putInt("PortalCooldown", this.portalCooldown);
            compound.putUUID("UUID", this.getUUID());
            Component component = this.getCustomName();
            if (component != null) {
                compound.putString("CustomName", Component.Serializer.toJson(component));
            }

            if (this.isCustomNameVisible()) {
                compound.putBoolean("CustomNameVisible", this.isCustomNameVisible());
            }

            if (this.isSilent()) {
                compound.putBoolean("Silent", this.isSilent());
            }

            if (this.isNoGravity()) {
                compound.putBoolean("NoGravity", this.isNoGravity());
            }

            if (this.hasGlowingTag) {
                compound.putBoolean("Glowing", true);
            }

            int i = this.getTicksFrozen();
            if (i > 0) {
                compound.putInt("TicksFrozen", this.getTicksFrozen());
            }

            if (this.hasVisualFire) {
                compound.putBoolean("HasVisualFire", this.hasVisualFire);
            }

            if (!this.tags.isEmpty()) {
                ListTag listTag = new ListTag();

                for (String string : this.tags) {
                    listTag.add(StringTag.valueOf(string));
                }

                compound.put("Tags", listTag);
            }

            this.addAdditionalSaveData(compound);
            if (this.isVehicle()) {
                ListTag listTag2 = new ListTag();

                for (Entity entity : this.getPassengers()) {
                    CompoundTag compoundTag = new CompoundTag();
                    if (entity.saveAsPassenger(compoundTag)) {
                        listTag2.add(compoundTag);
                    }
                }

                if (!listTag2.isEmpty()) {
                    compound.put("Passengers", listTag2);
                }
            }

            return compound;
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, "Saving entity NBT");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being saved");
            this.fillCrashReportCategory(crashReportCategory);
            throw new ReportedException(crashReport);
        }
    }

    /**
     * Reads the entity from NBT (calls an abstract helper method to read specialized data)
     */
    public void load(CompoundTag compound) {
        try {
            ListTag listTag = compound.getList("Pos", 6);
            ListTag listTag2 = compound.getList("Motion", 6);
            ListTag listTag3 = compound.getList("Rotation", 5);
            double d = listTag2.getDouble(0);
            double e = listTag2.getDouble(1);
            double f = listTag2.getDouble(2);
            this.setDeltaMovement(Math.abs(d) > 10.0 ? 0.0 : d, Math.abs(e) > 10.0 ? 0.0 : e, Math.abs(f) > 10.0 ? 0.0 : f);
            this.setPosRaw(listTag.getDouble(0), listTag.getDouble(1), listTag.getDouble(2));
            this.setYRot(listTag3.getFloat(0));
            this.setXRot(listTag3.getFloat(1));
            this.setOldPosAndRot();
            this.setYHeadRot(this.getYRot());
            this.setYBodyRot(this.getYRot());
            this.fallDistance = compound.getFloat("FallDistance");
            this.remainingFireTicks = compound.getShort("Fire");
            if (compound.contains("Air")) {
                this.setAirSupply(compound.getShort("Air"));
            }

            this.onGround = compound.getBoolean("OnGround");
            this.invulnerable = compound.getBoolean("Invulnerable");
            this.portalCooldown = compound.getInt("PortalCooldown");
            if (compound.hasUUID("UUID")) {
                this.uuid = compound.getUUID("UUID");
                this.stringUUID = this.uuid.toString();
            }

            if (!Double.isFinite(this.getX()) || !Double.isFinite(this.getY()) || !Double.isFinite(this.getZ())) {
                throw new IllegalStateException("Entity has invalid position");
            }

            if (Double.isFinite(this.getYRot()) && Double.isFinite(this.getXRot())) {
                this.reapplyPosition();
                this.setRot(this.getYRot(), this.getXRot());
                if (compound.contains("CustomName", 8)) {
                    String string = compound.getString("CustomName");

                    try {
                        this.setCustomName(Component.Serializer.fromJson(string));
                    } catch (Exception exception) {
                        LOGGER.warn("Failed to parse entity custom name {}", string, exception);
                    }
                }

                this.setCustomNameVisible(compound.getBoolean("CustomNameVisible"));
                this.setSilent(compound.getBoolean("Silent"));
                this.setNoGravity(compound.getBoolean("NoGravity"));
                this.setGlowingTag(compound.getBoolean("Glowing"));
                this.setTicksFrozen(compound.getInt("TicksFrozen"));
                this.hasVisualFire = compound.getBoolean("HasVisualFire");
                if (compound.contains("Tags", 9)) {
                    this.tags.clear();
                    ListTag listTag4 = compound.getList("Tags", 8);
                    int i = Math.min(listTag4.size(), 1024);

                    for (int j = 0; j < i; j++) {
                        this.tags.add(listTag4.getString(j));
                    }
                }

                this.readAdditionalSaveData(compound);
                if (this.repositionEntityAfterLoad()) {
                    this.reapplyPosition();
                }
            } else {
                throw new IllegalStateException("Entity has invalid rotation");
            }
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, "Loading entity NBT");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being loaded");
            this.fillCrashReportCategory(crashReportCategory);
            throw new ReportedException(crashReport);
        }
    }

    protected boolean repositionEntityAfterLoad() {
        return true;
    }

    /**
     * Returns the string that identifies this Entity's class
     */
    @Nullable
    protected final String getEncodeId() {
        EntityType<?> entityType = this.getType();
        ResourceLocation resourceLocation = EntityType.getKey(entityType);
        return entityType.canSerialize() && resourceLocation != null ? resourceLocation.toString() : null;
    }

    /**
     * (abstract) Protected helper method to read subclass entity data from NBT.
     */
    protected abstract void readAdditionalSaveData(CompoundTag compound);

    protected abstract void addAdditionalSaveData(CompoundTag compound);

    /**
     * creates a NBT list from the array of doubles passed to this function
     */
    protected ListTag newDoubleList(double... numbers) {
        ListTag listTag = new ListTag();

        for (double d : numbers) {
            listTag.add(DoubleTag.valueOf(d));
        }

        return listTag;
    }

    /**
     * Returns a new NBTTagList filled with the specified floats
     */
    protected ListTag newFloatList(float... numbers) {
        ListTag listTag = new ListTag();

        for (float f : numbers) {
            listTag.add(FloatTag.valueOf(f));
        }

        return listTag;
    }

    @Nullable
    public ItemEntity spawnAtLocation(ItemLike item) {
        return this.spawnAtLocation(item, 0);
    }

    @Nullable
    public ItemEntity spawnAtLocation(ItemLike item, int offset) {
        return this.spawnAtLocation(new ItemStack(item), offset);
    }

    @Nullable
    public ItemEntity spawnAtLocation(ItemStack stack) {
        return this.spawnAtLocation(stack, 0.0F);
    }

    /**
     * Drops an item at the position of the entity.
     */
    @Nullable
    public ItemEntity spawnAtLocation(ItemStack stack, float offsetY) {
        if (stack.isEmpty()) {
            return null;
        }

        if (this.level.isClientSide) {
            return null;
        }

        ItemEntity itemEntity = new ItemEntity(this.level, this.getX(), this.getY() + offsetY, this.getZ(), stack);
        itemEntity.setDefaultPickUpDelay();
        this.level.addFreshEntity(itemEntity);
        return itemEntity;
    }

    /**
     * Returns true if the entity has not been {@link #removed}.
     */
    public boolean isAlive() {
        return !this.isRemoved();
    }

    /**
     * Checks if this entity is inside of an opaque block
     */
    public boolean isInWall() {
        if (this.noPhysics) {
            return false;
        }

        float f = this.dimensions.width * 0.8F;
        AABB aABB = AABB.ofSize(this.getEyePosition(), f, 1.0E-6, f);
        return this.level.getBlockCollisions(this, aABB, (blockState, blockPos) -> blockState.isSuffocating(this.level, blockPos)).findAny().isPresent();
    }

    public InteractionResult interact(Player player, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    public boolean canCollideWith(Entity entity) {
        return entity.canBeCollidedWith() && !this.isPassengerOfSameVehicle(entity);
    }

    public boolean canBeCollidedWith() {
        return false;
    }

    /**
     * Handles updating while riding another entity
     */
    public void rideTick() {
        this.setDeltaMovement(Vec3.ZERO);
        this.tick();
        if (this.isPassenger()) {
            this.getVehicle().positionRider(this);
        }
    }

    public void positionRider(Entity passenger) {
        this.positionRider(passenger, Entity::setPos);
    }

    private void positionRider(Entity entity, Entity.MoveFunction callback) {
        if (this.hasPassenger(entity)) {
            double d = this.getY() + this.getPassengersRidingOffset() + entity.getMyRidingOffset();
            callback.accept(entity, this.getX(), d, this.getZ());
        }
    }

    /**
     * Applies this entity's orientation (pitch/yaw) to another entity. Used to update passenger orientation.
     */
    public void onPassengerTurned(Entity entityToUpdate) {
    }

    /**
     * Returns the Y Offset of this entity.
     */
    public double getMyRidingOffset() {
        return 0.0;
    }

    /**
     * Returns the Y offset from the entity's position for any entity riding this one.
     */
    public double getPassengersRidingOffset() {
        return this.dimensions.height * 0.75;
    }

    public boolean startRiding(Entity entity) {
        return this.startRiding(entity, false);
    }

    public boolean showVehicleHealth() {
        return this instanceof LivingEntity;
    }

    public boolean startRiding(Entity entity, boolean force) {
        if (entity == this.vehicle) {
            return false;
        }

        for (Entity entity2 = entity; entity2.vehicle != null; entity2 = entity2.vehicle) {
            if (entity2.vehicle == this) {
                return false;
            }
        }

        if (force || this.canRide(entity) && entity.canAddPassenger(this)) {
            if (this.isPassenger()) {
                this.stopRiding();
            }

            this.setPose(Pose.STANDING);
            this.vehicle = entity;
            this.vehicle.addPassenger(this);
            entity.getIndirectPassengersStream()
                .filter(entityx -> entityx instanceof ServerPlayer)
                .forEach(entityx -> CriteriaTriggers.START_RIDING_TRIGGER.trigger((ServerPlayer)entityx));
            return true;
        } else {
            return false;
        }
    }

    protected boolean canRide(Entity entity) {
        return !this.isShiftKeyDown() && this.boardingCooldown <= 0;
    }

    protected boolean canEnterPose(Pose pose) {
        return this.level.noCollision(this, this.getBoundingBoxForPose(pose).deflate(1.0E-7));
    }

    /**
     * Dismounts all entities riding this entity from this entity.
     */
    public void ejectPassengers() {
        for (int i = this.passengers.size() - 1; i >= 0; i--) {
            this.passengers.get(i).stopRiding();
        }
    }

    public void removeVehicle() {
        if (this.vehicle != null) {
            Entity entity = this.vehicle;
            this.vehicle = null;
            entity.removePassenger(this);
        }
    }

    /**
     * Dismounts this entity from the entity it is riding.
     */
    public void stopRiding() {
        this.removeVehicle();
    }

    protected void addPassenger(Entity passenger) {
        if (passenger.getVehicle() != this) {
            throw new IllegalStateException("Use x.startRiding(y), not y.addPassenger(x)");
        }

        if (this.passengers.isEmpty()) {
            this.passengers = ImmutableList.of(passenger);
        } else {
            List<Entity> list = Lists.newArrayList(this.passengers);
            if (!this.level.isClientSide && passenger instanceof Player && !(this.getControllingPassenger() instanceof Player)) {
                list.add(0, passenger);
            } else {
                list.add(passenger);
            }

            this.passengers = ImmutableList.copyOf(list);
        }
    }

    protected void removePassenger(Entity passenger) {
        if (passenger.getVehicle() == this) {
            throw new IllegalStateException("Use x.stopRiding(y), not y.removePassenger(x)");
        }

        if (this.passengers.size() == 1 && this.passengers.get(0) == passenger) {
            this.passengers = ImmutableList.of();
        } else {
            this.passengers = this.passengers.stream().filter(entity2 -> entity2 != passenger).collect(ImmutableList.toImmutableList());
        }

        passenger.boardingCooldown = 60;
    }

    protected boolean canAddPassenger(Entity passenger) {
        return this.passengers.isEmpty();
    }

    /**
     * Sets a target for the client to interpolate towards over the next few ticks
     */
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int posRotationIncrements, boolean teleport) {
        this.setPos(x, y, z);
        this.setRot(yaw, pitch);
    }

    public void lerpHeadTo(float yaw, int pitch) {
        this.setYHeadRot(yaw);
    }

    public float getPickRadius() {
        return 0.0F;
    }

    /**
     * returns a (normalized) vector of where this entity is looking
     */
    public Vec3 getLookAngle() {
        return this.calculateViewVector(this.getXRot(), this.getYRot());
    }

    /**
     * returns the Entity's pitch and yaw as a Vec2f
     */
    public Vec2 getRotationVector() {
        return new Vec2(this.getXRot(), this.getYRot());
    }

    public Vec3 getForward() {
        return Vec3.directionFromRotation(this.getRotationVector());
    }

    /**
     * Marks the entity as being inside a portal, activating teleportation logic in onEntityUpdate() in the following tick(s).
     */
    public void handleInsidePortal(BlockPos pos) {
        if (this.isOnPortalCooldown()) {
            this.setPortalCooldown();
        } else {
            if (!this.level.isClientSide && !pos.equals(this.portalEntrancePos)) {
                this.portalEntrancePos = pos.immutable();
            }

            this.isInsidePortal = true;
        }
    }

    protected void handleNetherPortal() {
        if (this.level instanceof ServerLevel) {
            int i = this.getPortalWaitTime();
            ServerLevel serverLevel = (ServerLevel)this.level;
            if (this.isInsidePortal) {
                MinecraftServer minecraftServer = serverLevel.getServer();
                ResourceKey<Level> resourceKey = this.level.dimension() == Level.NETHER ? Level.OVERWORLD : Level.NETHER;
                ServerLevel serverLevel2 = minecraftServer.getLevel(resourceKey);
                if (serverLevel2 != null && minecraftServer.isNetherEnabled() && !this.isPassenger() && this.portalTime++ >= i) {
                    this.level.getProfiler().push("portal");
                    this.portalTime = i;
                    this.setPortalCooldown();
                    this.changeDimension(serverLevel2);
                    this.level.getProfiler().pop();
                }

                this.isInsidePortal = false;
            } else {
                if (this.portalTime > 0) {
                    this.portalTime -= 4;
                }

                if (this.portalTime < 0) {
                    this.portalTime = 0;
                }
            }

            this.processPortalCooldown();
        }
    }

    /**
     * Return the amount of cooldown before this entity can use a portal again.
     */
    public int getDimensionChangingDelay() {
        return 300;
    }

    /**
     * Updates the entity motion clientside, called by packets from the server
     */
    public void lerpMotion(double x, double y, double z) {
        this.setDeltaMovement(x, y, z);
    }

    /**
     * Handler for {@link World#setEntityState}
     */
    public void handleEntityEvent(byte id) {
        switch (id) {
            case 53:
                HoneyBlock.showSlideParticles(this);
        }
    }

    /**
     * Setups the entity to do the hurt animation. Only used by packets in multiplayer.
     */
    public void animateHurt() {
    }

    public Iterable<ItemStack> getHandSlots() {
        return EMPTY_LIST;
    }

    public Iterable<ItemStack> getArmorSlots() {
        return EMPTY_LIST;
    }

    public Iterable<ItemStack> getAllSlots() {
        return Iterables.concat(this.getHandSlots(), this.getArmorSlots());
    }

    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
    }

    /**
     * Returns true if the entity is on fire. Used by render to add the fire effect on rendering.
     */
    public boolean isOnFire() {
        boolean bl = this.level != null && this.level.isClientSide;
        return !this.fireImmune() && (this.remainingFireTicks > 0 || bl && this.getSharedFlag(0));
    }

    public boolean isPassenger() {
        return this.getVehicle() != null;
    }

    /**
     * If at least 1 entity is riding this one
     */
    public boolean isVehicle() {
        return !this.passengers.isEmpty();
    }

    public boolean rideableUnderWater() {
        return true;
    }

    public void setShiftKeyDown(boolean keyDown) {
        this.setSharedFlag(1, keyDown);
    }

    public boolean isShiftKeyDown() {
        return this.getSharedFlag(1);
    }

    public boolean isSteppingCarefully() {
        return this.isShiftKeyDown();
    }

    public boolean isSuppressingBounce() {
        return this.isShiftKeyDown();
    }

    public boolean isDiscrete() {
        return this.isShiftKeyDown();
    }

    public boolean isDescending() {
        return this.isShiftKeyDown();
    }

    public boolean isCrouching() {
        return this.getPose() == Pose.CROUCHING;
    }

    /**
     * Get if the Entity is sprinting.
     */
    public boolean isSprinting() {
        return this.getSharedFlag(3);
    }

    /**
     * Set sprinting switch for Entity.
     */
    public void setSprinting(boolean sprinting) {
        this.setSharedFlag(3, sprinting);
    }

    public boolean isSwimming() {
        return this.getSharedFlag(4);
    }

    public boolean isVisuallySwimming() {
        return this.getPose() == Pose.SWIMMING;
    }

    public boolean isVisuallyCrawling() {
        return this.isVisuallySwimming() && !this.isInWater();
    }

    public void setSwimming(boolean swimming) {
        this.setSharedFlag(4, swimming);
    }

    public final boolean hasGlowingTag() {
        return this.hasGlowingTag;
    }

    public final void setGlowingTag(boolean bl) {
        this.hasGlowingTag = bl;
        this.setSharedFlag(6, this.isCurrentlyGlowing());
    }

    public boolean isCurrentlyGlowing() {
        return this.level.isClientSide() ? this.getSharedFlag(6) : this.hasGlowingTag;
    }

    public boolean isInvisible() {
        return this.getSharedFlag(5);
    }

    /**
     * Only used by renderer in EntityLivingBase subclasses.
     * Determines if an entity is visible or not to a specific player, if the entity is normally invisible.
     * For EntityLivingBase subclasses, returning false when invisible will render the entity semi-transparent.
     */
    public boolean isInvisibleTo(Player player) {
        if (player.isSpectator()) {
            return false;
        }

        Team team = this.getTeam();
        return team != null && player != null && player.getTeam() == team && team.canSeeFriendlyInvisibles() ? false : this.isInvisible();
    }

    @Nullable
    public GameEventListenerRegistrar getGameEventListenerRegistrar() {
        return null;
    }

    @Nullable
    public Team getTeam() {
        return this.level.getScoreboard().getPlayersTeam(this.getScoreboardName());
    }

    /**
     * Returns whether this Entity is on the same team as the given Entity.
     */
    public boolean isAlliedTo(Entity entity) {
        return this.isAlliedTo(entity.getTeam());
    }

    /**
     * Returns whether this Entity is on the given scoreboard team.
     */
    public boolean isAlliedTo(Team team) {
        return this.getTeam() != null ? this.getTeam().isAlliedTo(team) : false;
    }

    public void setInvisible(boolean invisible) {
        this.setSharedFlag(5, invisible);
    }

    /**
     * Returns true if the flag is active for the entity. Known flags: 0: burning 1: sneaking 2: unused 3: sprinting 4: swimming 5: invisible 6: glowing 7: elytra flying
     */
    protected boolean getSharedFlag(int flag) {
        return (this.entityData.get(DATA_SHARED_FLAGS_ID) & 1 << flag) != 0;
    }

    /**
     * Enable or disable a entity flag, see getEntityFlag to read the know flags.
     */
    protected void setSharedFlag(int flag, boolean set) {
        byte b = this.entityData.get(DATA_SHARED_FLAGS_ID);
        if (set) {
            this.entityData.set(DATA_SHARED_FLAGS_ID, (byte)(b | 1 << flag));
        } else {
            this.entityData.set(DATA_SHARED_FLAGS_ID, (byte)(b & ~(1 << flag)));
        }
    }

    public int getMaxAirSupply() {
        return 300;
    }

    public int getAirSupply() {
        return this.entityData.get(DATA_AIR_SUPPLY_ID);
    }

    public void setAirSupply(int air) {
        this.entityData.set(DATA_AIR_SUPPLY_ID, air);
    }

    public int getTicksFrozen() {
        return this.entityData.get(DATA_TICKS_FROZEN);
    }

    public void setTicksFrozen(int i) {
        this.entityData.set(DATA_TICKS_FROZEN, i);
    }

    public float getPercentFrozen() {
        int i = this.getTicksRequiredToFreeze();
        return (float)Math.min(this.getTicksFrozen(), i) / i;
    }

    public boolean isFullyFrozen() {
        return this.getTicksFrozen() >= this.getTicksRequiredToFreeze();
    }

    public int getTicksRequiredToFreeze() {
        return 140;
    }

    public void thunderHit(ServerLevel level, LightningBolt lightning) {
        this.setRemainingFireTicks(this.remainingFireTicks + 1);
        if (this.remainingFireTicks == 0) {
            this.setSecondsOnFire(8);
        }

        this.hurt(DamageSource.LIGHTNING_BOLT, 5.0F);
    }

    public void onAboveBubbleCol(boolean downwards) {
        Vec3 vec3 = this.getDeltaMovement();
        double d;
        if (downwards) {
            d = Math.max(-0.9, vec3.y - 0.03);
        } else {
            d = Math.min(1.8, vec3.y + 0.1);
        }

        this.setDeltaMovement(vec3.x, d, vec3.z);
    }

    public void onInsideBubbleColumn(boolean downwards) {
        Vec3 vec3 = this.getDeltaMovement();
        double d;
        if (downwards) {
            d = Math.max(-0.3, vec3.y - 0.03);
        } else {
            d = Math.min(0.7, vec3.y + 0.06);
        }

        this.setDeltaMovement(vec3.x, d, vec3.z);
        this.fallDistance = 0.0F;
    }

    public void killed(ServerLevel level, LivingEntity killedEntity) {
    }

    protected void moveTowardsClosestSpace(double x, double y, double z) {
        BlockPos blockPos = new BlockPos(x, y, z);
        Vec3 vec3 = new Vec3(x - blockPos.getX(), y - blockPos.getY(), z - blockPos.getZ());
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        Direction direction = Direction.UP;
        double d = Double.MAX_VALUE;

        for (Direction direction2 : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP}) {
            mutableBlockPos.setWithOffset(blockPos, direction2);
            if (!this.level.getBlockState(mutableBlockPos).isCollisionShapeFullBlock(this.level, mutableBlockPos)) {
                double e = vec3.get(direction2.getAxis());
                double f = direction2.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1.0 - e : e;
                if (f < d) {
                    d = f;
                    direction = direction2;
                }
            }
        }

        float g = this.random.nextFloat() * 0.2F + 0.1F;
        float h = direction.getAxisDirection().getStep();
        Vec3 vec32 = this.getDeltaMovement().scale(0.75);
        if (direction.getAxis() == Direction.Axis.X) {
            this.setDeltaMovement(h * g, vec32.y, vec32.z);
        } else if (direction.getAxis() == Direction.Axis.Y) {
            this.setDeltaMovement(vec32.x, h * g, vec32.z);
        } else if (direction.getAxis() == Direction.Axis.Z) {
            this.setDeltaMovement(vec32.x, vec32.y, h * g);
        }
    }

    public void makeStuckInBlock(BlockState state, Vec3 motionMultiplier) {
        this.fallDistance = 0.0F;
        this.stuckSpeedMultiplier = motionMultiplier;
    }

    private static Component removeAction(Component name) {
        MutableComponent mutableComponent = name.plainCopy().setStyle(name.getStyle().withClickEvent(null));

        for (Component component : name.getSiblings()) {
            mutableComponent.append(removeAction(component));
        }

        return mutableComponent;
    }

    @Override
    public Component getName() {
        Component component = this.getCustomName();
        return component != null ? removeAction(component) : this.getTypeName();
    }

    protected Component getTypeName() {
        return this.type.getDescription();
    }

    /**
     * Returns true if Entity argument is equal to this Entity
     */
    public boolean is(Entity entity) {
        return this == entity;
    }

    public float getYHeadRot() {
        return 0.0F;
    }

    /**
     * Sets the head's yaw rotation of the entity.
     */
    public void setYHeadRot(float rotation) {
    }

    /**
     * Set the render yaw offset
     */
    public void setYBodyRot(float offset) {
    }

    /**
     * Returns true if it's possible to attack this entity with an item.
     */
    public boolean isAttackable() {
        return true;
    }

    /**
     * Called when a player attacks an entity. If this returns true the attack will not happen.
     */
    public boolean skipAttackInteraction(Entity entity) {
        return false;
    }

    @Override
    public String toString() {
        return String.format(
            Locale.ROOT,
            "%s['%s'/%d, l='%s', x=%.2f, y=%.2f, z=%.2f]",
            this.getClass().getSimpleName(),
            this.getName().getString(),
            this.id,
            this.level == null ? "~NULL~" : this.level.toString(),
            this.getX(),
            this.getY(),
            this.getZ()
        );
    }

    /**
     * Returns whether this Entity is invulnerable to the given DamageSource.
     */
    public boolean isInvulnerableTo(DamageSource source) {
        return this.isRemoved() || this.invulnerable && source != DamageSource.OUT_OF_WORLD && !source.isCreativePlayer();
    }

    public boolean isInvulnerable() {
        return this.invulnerable;
    }

    /**
     * Sets whether this Entity is invulnerable.
     */
    public void setInvulnerable(boolean isInvulnerable) {
        this.invulnerable = isInvulnerable;
    }

    /**
     * Sets this entity's location and angles to the location and angles of the passed in entity.
     */
    public void copyPosition(Entity entity) {
        this.moveTo(entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), entity.getXRot());
    }

    /**
     * Prepares this entity in new dimension by copying NBT data from entity in old dimension
     */
    public void restoreFrom(Entity entity) {
        CompoundTag compoundTag = entity.saveWithoutId(new CompoundTag());
        compoundTag.remove("Dimension");
        this.load(compoundTag);
        this.portalCooldown = entity.portalCooldown;
        this.portalEntrancePos = entity.portalEntrancePos;
    }

    @Nullable
    public Entity changeDimension(ServerLevel server) {
        if (this.level instanceof ServerLevel && !this.isRemoved()) {
            this.level.getProfiler().push("changeDimension");
            this.unRide();
            this.level.getProfiler().push("reposition");
            PortalInfo portalInfo = this.findDimensionEntryPoint(server);
            if (portalInfo == null) {
                return null;
            }

            this.level.getProfiler().popPush("reloading");
            Entity entity = this.getType().create(server);
            if (entity != null) {
                entity.restoreFrom(this);
                entity.moveTo(portalInfo.pos.x, portalInfo.pos.y, portalInfo.pos.z, portalInfo.yRot, entity.getXRot());
                entity.setDeltaMovement(portalInfo.speed);
                server.addDuringTeleport(entity);
                if (server.dimension() == Level.END) {
                    ServerLevel.makeObsidianPlatform(server);
                }
            }

            this.removeAfterChangingDimensions();
            this.level.getProfiler().pop();
            ((ServerLevel)this.level).resetEmptyTime();
            server.resetEmptyTime();
            this.level.getProfiler().pop();
            return entity;
        } else {
            return null;
        }
    }

    protected void removeAfterChangingDimensions() {
        this.setRemoved(Entity.RemovalReason.CHANGED_DIMENSION);
    }

    @Nullable
    protected PortalInfo findDimensionEntryPoint(ServerLevel serverLevel) {
        boolean bl = this.level.dimension() == Level.END && serverLevel.dimension() == Level.OVERWORLD;
        boolean bl2 = serverLevel.dimension() == Level.END;
        if (!bl && !bl2) {
            boolean bl3 = serverLevel.dimension() == Level.NETHER;
            if (this.level.dimension() != Level.NETHER && !bl3) {
                return null;
            }

            WorldBorder worldBorder = serverLevel.getWorldBorder();
            double d = Math.max(-2.9999872E7, worldBorder.getMinX() + 16.0);
            double e = Math.max(-2.9999872E7, worldBorder.getMinZ() + 16.0);
            double f = Math.min(2.9999872E7, worldBorder.getMaxX() - 16.0);
            double g = Math.min(2.9999872E7, worldBorder.getMaxZ() - 16.0);
            double h = DimensionType.getTeleportationScale(this.level.dimensionType(), serverLevel.dimensionType());
            BlockPos blockPos3 = new BlockPos(Mth.clamp(this.getX() * h, d, f), this.getY(), Mth.clamp(this.getZ() * h, e, g));
            return this.getExitPortal(serverLevel, blockPos3, bl3)
                .map(
                    foundRectangle -> {
                        BlockState blockState = this.level.getBlockState(this.portalEntrancePos);
                        Direction.Axis axis;
                        Vec3 vec3;
                        if (blockState.hasProperty(BlockStateProperties.HORIZONTAL_AXIS)) {
                            axis = blockState.getValue(BlockStateProperties.HORIZONTAL_AXIS);
                            BlockUtil.FoundRectangle foundRectangle2 = BlockUtil.getLargestRectangleAround(
                                this.portalEntrancePos, axis, 21, Direction.Axis.Y, 21, blockPos -> this.level.getBlockState(blockPos) == blockState
                            );
                            vec3 = this.getRelativePortalPosition(axis, foundRectangle2);
                        } else {
                            axis = Direction.Axis.X;
                            vec3 = new Vec3(0.5, 0.0, 0.0);
                        }

                        return PortalShape.createPortalInfo(
                            serverLevel,
                            foundRectangle,
                            axis,
                            vec3,
                            this.getDimensions(this.getPose()),
                            this.getDeltaMovement(),
                            this.getYRot(),
                            this.getXRot()
                        );
                    }
                )
                .orElse(null);
        } else {
            BlockPos blockPos;
            if (bl2) {
                blockPos = ServerLevel.END_SPAWN_POINT;
            } else {
                blockPos = serverLevel.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, serverLevel.getSharedSpawnPos());
            }

            return new PortalInfo(
                new Vec3(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5), this.getDeltaMovement(), this.getYRot(), this.getXRot()
            );
        }
    }

    protected Vec3 getRelativePortalPosition(Direction.Axis axis, BlockUtil.FoundRectangle foundRectangle) {
        return PortalShape.getRelativePosition(foundRectangle, axis, this.position(), this.getDimensions(this.getPose()));
    }

    protected Optional<BlockUtil.FoundRectangle> getExitPortal(ServerLevel serverLevel, BlockPos blockPos, boolean bl) {
        return serverLevel.getPortalForcer().findPortalAround(blockPos, bl);
    }

    /**
     * Returns false if this Entity can't move between dimensions. True if it can.
     */
    public boolean canChangeDimensions() {
        return true;
    }

    /**
     * Explosion resistance of a block relative to this entity
     */
    public float getBlockExplosionResistance(
        Explosion explosion, BlockGetter level, BlockPos pos, BlockState blockState, FluidState fluidState, float explosionPower
    ) {
        return explosionPower;
    }

    public boolean shouldBlockExplode(Explosion explosion, BlockGetter level, BlockPos pos, BlockState blockState, float explosionPower) {
        return true;
    }

    /**
     * The maximum height from where the entity is alowed to jump (used in pathfinder)
     */
    public int getMaxFallDistance() {
        return 3;
    }

    /**
     * Return whether this entity should NOT trigger a pressure plate or a tripwire.
     */
    public boolean isIgnoringBlockTriggers() {
        return false;
    }

    public void fillCrashReportCategory(CrashReportCategory category) {
        category.setDetail("Entity Type", () -> EntityType.getKey(this.getType()) + " (" + this.getClass().getCanonicalName() + ")");
        category.setDetail("Entity ID", this.id);
        category.setDetail("Entity Name", () -> this.getName().getString());
        category.setDetail("Entity's Exact location", String.format(Locale.ROOT, "%.2f, %.2f, %.2f", this.getX(), this.getY(), this.getZ()));
        category.setDetail(
            "Entity's Block location", CrashReportCategory.formatLocation(this.level, Mth.floor(this.getX()), Mth.floor(this.getY()), Mth.floor(this.getZ()))
        );
        Vec3 vec3 = this.getDeltaMovement();
        category.setDetail("Entity's Momentum", String.format(Locale.ROOT, "%.2f, %.2f, %.2f", vec3.x, vec3.y, vec3.z));
        category.setDetail("Entity's Passengers", () -> this.getPassengers().toString());
        category.setDetail("Entity's Vehicle", () -> String.valueOf(this.getVehicle()));
    }

    /**
     * Return whether this entity should be rendered as on fire.
     */
    public boolean displayFireAnimation() {
        return this.isOnFire() && !this.isSpectator();
    }

    public void setUUID(UUID uniqueId) {
        this.uuid = uniqueId;
        this.stringUUID = this.uuid.toString();
    }

    @Override
    public UUID getUUID() {
        return this.uuid;
    }

    public String getStringUUID() {
        return this.stringUUID;
    }

    /**
     * Returns a String to use as this entity's name in the scoreboard/entity selector systems
     */
    public String getScoreboardName() {
        return this.stringUUID;
    }

    public boolean isPushedByFluid() {
        return true;
    }

    public static double getViewScale() {
        return viewScale;
    }

    public static void setViewScale(double renderDistWeight) {
        viewScale = renderDistWeight;
    }

    @Override
    public Component getDisplayName() {
        return PlayerTeam.formatNameForTeam(this.getTeam(), this.getName())
            .withStyle(style -> style.withHoverEvent(this.createHoverEvent()).withInsertion(this.getStringUUID()));
    }

    public void setCustomName(@Nullable Component name) {
        this.entityData.set(DATA_CUSTOM_NAME, Optional.ofNullable(name));
    }

    @Nullable
    @Override
    public Component getCustomName() {
        return this.entityData.get(DATA_CUSTOM_NAME).orElse(null);
    }

    @Override
    public boolean hasCustomName() {
        return this.entityData.get(DATA_CUSTOM_NAME).isPresent();
    }

    public void setCustomNameVisible(boolean alwaysRenderNameTag) {
        this.entityData.set(DATA_CUSTOM_NAME_VISIBLE, alwaysRenderNameTag);
    }

    public boolean isCustomNameVisible() {
        return this.entityData.get(DATA_CUSTOM_NAME_VISIBLE);
    }

    /**
     * Teleports the entity, forcing the destination to stay loaded for a short time
     */
    public final void teleportToWithTicket(double x, double y, double z) {
        if (this.level instanceof ServerLevel) {
            ChunkPos chunkPos = new ChunkPos(new BlockPos(x, y, z));
            ((ServerLevel)this.level).getChunkSource().addRegionTicket(TicketType.POST_TELEPORT, chunkPos, 0, this.getId());
            this.level.getChunk(chunkPos.x, chunkPos.z);
            this.teleportTo(x, y, z);
        }
    }

    public void dismountTo(double d, double e, double f) {
        this.teleportTo(d, e, f);
    }

    /**
     * Sets the position of the entity and updates the 'last' variables
     */
    public void teleportTo(double x, double y, double z) {
        if (this.level instanceof ServerLevel) {
            this.moveTo(x, y, z, this.getYRot(), this.getXRot());
            this.getSelfAndPassengers().forEach(entity -> {
                for (Entity entity2 : entity.passengers) {
                    entity.positionRider(entity2, Entity::moveTo);
                }
            });
        }
    }

    public boolean shouldShowName() {
        return this.isCustomNameVisible();
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (DATA_POSE.equals(key)) {
            this.refreshDimensions();
        }
    }

    public void refreshDimensions() {
        EntityDimensions entityDimensions = this.dimensions;
        Pose pose = this.getPose();
        EntityDimensions entityDimensions2 = this.getDimensions(pose);
        this.dimensions = entityDimensions2;
        this.eyeHeight = this.getEyeHeight(pose, entityDimensions2);
        this.reapplyPosition();
        boolean bl = entityDimensions2.width <= 4.0 && entityDimensions2.height <= 4.0;
        if (!this.level.isClientSide
            && !this.firstTick
            && !this.noPhysics
            && bl
            && (entityDimensions2.width > entityDimensions.width || entityDimensions2.height > entityDimensions.height)
            && !(this instanceof Player)) {
            Vec3 vec3 = this.position().add(0.0, entityDimensions.height / 2.0, 0.0);
            double d = Math.max(0.0F, entityDimensions2.width - entityDimensions.width) + 1.0E-6;
            double e = Math.max(0.0F, entityDimensions2.height - entityDimensions.height) + 1.0E-6;
            VoxelShape voxelShape = Shapes.create(AABB.ofSize(vec3, d, e, d));
            this.level
                .findFreePosition(this, voxelShape, vec3, entityDimensions2.width, entityDimensions2.height, entityDimensions2.width)
                .ifPresent(vec3x -> this.setPos(vec3x.add(0.0, -entityDimensions2.height / 2.0, 0.0)));
        }
    }

    /**
     * Gets the horizontal facing direction of this Entity.
     */
    public Direction getDirection() {
        return Direction.fromYRot(this.getYRot());
    }

    /**
     * Gets the horizontal facing direction of this Entity, adjusted to take specially-treated entity types into account.
     */
    public Direction getMotionDirection() {
        return this.getDirection();
    }

    protected HoverEvent createHoverEvent() {
        return new HoverEvent(HoverEvent.Action.SHOW_ENTITY, new HoverEvent.EntityTooltipInfo(this.getType(), this.getUUID(), this.getName()));
    }

    public boolean broadcastToPlayer(ServerPlayer player) {
        return true;
    }

    @Override
    public final AABB getBoundingBox() {
        return this.bb;
    }

    /**
     * Gets the bounding box of this Entity, adjusted to take auxiliary entities into account (e.g. the tile contained by a minecart, such as a command block).
     */
    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox();
    }

    protected AABB getBoundingBoxForPose(Pose pose) {
        EntityDimensions entityDimensions = this.getDimensions(pose);
        float f = entityDimensions.width / 2.0F;
        Vec3 vec3 = new Vec3(this.getX() - f, this.getY(), this.getZ() - f);
        Vec3 vec32 = new Vec3(this.getX() + f, this.getY() + entityDimensions.height, this.getZ() + f);
        return new AABB(vec3, vec32);
    }

    public final void setBoundingBox(AABB bb) {
        this.bb = bb;
    }

    protected float getEyeHeight(Pose pose, EntityDimensions size) {
        return size.height * 0.85F;
    }

    public float getEyeHeight(Pose pose) {
        return this.getEyeHeight(pose, this.getDimensions(pose));
    }

    public final float getEyeHeight() {
        return this.eyeHeight;
    }

    public Vec3 getLeashOffset() {
        return new Vec3(0.0, this.getEyeHeight(), this.getBbWidth() * 0.4F);
    }

    public SlotAccess getSlot(int i) {
        return SlotAccess.NULL;
    }

    /**
     * Send a chat message to the CommandSender
     */
    @Override
    public void sendMessage(Component component, UUID senderUUID) {
    }

    /**
     * Get the world, if available. <b>{@code null} is not allowed!</b> If you are not an entity in the world, return the overworld
     */
    public Level getCommandSenderWorld() {
        return this.level;
    }

    /**
     * Get the Minecraft server instance
     */
    @Nullable
    public MinecraftServer getServer() {
        return this.level.getServer();
    }

    /**
     * Applies the given player interaction to this Entity.
     */
    public InteractionResult interactAt(Player player, Vec3 vec, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    public boolean ignoreExplosion() {
        return false;
    }

    public void doEnchantDamageEffects(LivingEntity livingEntity, Entity entity) {
        if (entity instanceof LivingEntity) {
            EnchantmentHelper.doPostHurtEffects((LivingEntity)entity, livingEntity);
        }

        EnchantmentHelper.doPostDamageEffects(livingEntity, entity);
    }

    /**
     * Add the given player to the list of players tracking this entity. For instance, a player may track a boss in order to view its associated boss bar.
     */
    public void startSeenByPlayer(ServerPlayer player) {
    }

    /**
     * Removes the given player from the list of players tracking this entity. See {@link Entity#addTrackingPlayer} for more information on tracking.
     */
    public void stopSeenByPlayer(ServerPlayer player) {
    }

    /**
     * Transforms the entity's current yaw with the given Rotation and returns it. This does not have a side-effect.
     */
    public float rotate(Rotation transformRotation) {
        float f = Mth.wrapDegrees(this.getYRot());
        switch (transformRotation) {
            case CLOCKWISE_180:
                return f + 180.0F;
            case COUNTERCLOCKWISE_90:
                return f + 270.0F;
            case CLOCKWISE_90:
                return f + 90.0F;
            default:
                return f;
        }
    }

    /**
     * Transforms the entity's current yaw with the given Mirror and returns it. This does not have a side-effect.
     */
    public float mirror(Mirror transformMirror) {
        float f = Mth.wrapDegrees(this.getYRot());
        switch (transformMirror) {
            case LEFT_RIGHT:
                return -f;
            case FRONT_BACK:
                return 180.0F - f;
            default:
                return f;
        }
    }

    /**
     * Checks if players can use this entity to access operator (permission level 2) commands either directly or indirectly, such as give or setblock. A similar method exists for entities at {@link net.minecraft.tileentity.TileEntity#onlyOpsCanSetNbt()}.<p>For example, {@link net.minecraft.entity.item.EntityMinecartCommandBlock#ignoreItemEntityData() command block minecarts} and {@link net.minecraft.entity.item.EntityMinecartMobSpawner#ignoreItemEntityData() mob spawner minecarts} (spawning command block minecarts or drops) are considered accessible.</p>@return true if this entity offers ways for unauthorized players to use restricted commands
     */
    public boolean onlyOpCanSetNbt() {
        return false;
    }

    /**
     * For vehicles, the first passenger is generally considered the controller and "drives" the vehicle. For example, Pigs, Horses, and Boats are generally "steered" by the controlling passenger.
     */
    @Nullable
    public Entity getControllingPassenger() {
        return null;
    }

    public final List<Entity> getPassengers() {
        return this.passengers;
    }

    @Nullable
    public Entity getFirstPassenger() {
        return this.passengers.isEmpty() ? null : this.passengers.get(0);
    }

    public boolean hasPassenger(Entity entity) {
        return this.passengers.contains(entity);
    }

    public boolean hasPassenger(Predicate<Entity> predicate) {
        for (Entity entity : this.passengers) {
            if (predicate.test(entity)) {
                return true;
            }
        }

        return false;
    }

    private Stream<Entity> getIndirectPassengersStream() {
        return this.passengers.stream().flatMap(Entity::getSelfAndPassengers);
    }

    @Override
    public Stream<Entity> getSelfAndPassengers() {
        return Stream.concat(Stream.of(this), this.getIndirectPassengersStream());
    }

    @Override
    public Stream<Entity> getPassengersAndSelf() {
        return Stream.concat(this.passengers.stream().flatMap(Entity::getPassengersAndSelf), Stream.of(this));
    }

    public Iterable<Entity> getIndirectPassengers() {
        return () -> this.getIndirectPassengersStream().iterator();
    }

    public boolean hasExactlyOnePlayerPassenger() {
        return this.getIndirectPassengersStream().filter(entity -> entity instanceof Player).count() == 1L;
    }

    public Entity getRootVehicle() {
        Entity entity = this;

        while (entity.isPassenger()) {
            entity = entity.getVehicle();
        }

        return entity;
    }

    public boolean isPassengerOfSameVehicle(Entity entity) {
        return this.getRootVehicle() == entity.getRootVehicle();
    }

    public boolean hasIndirectPassenger(Entity entity) {
        return this.getIndirectPassengersStream().anyMatch(entity2 -> entity2 == entity);
    }

    public boolean isControlledByLocalInstance() {
        Entity entity = this.getControllingPassenger();
        return entity instanceof Player ? ((Player)entity).isLocalPlayer() : !this.level.isClientSide;
    }

    protected static Vec3 getCollisionHorizontalEscapeVector(double mountWidth, double riderWidth, float yaw) {
        double d = (mountWidth + riderWidth + 1.0E-5F) / 2.0;
        float f = -Mth.sin(yaw * (float) (Math.PI / 180.0));
        float g = Mth.cos(yaw * (float) (Math.PI / 180.0));
        float h = Math.max(Math.abs(f), Math.abs(g));
        return new Vec3(f * d / h, 0.0, g * d / h);
    }

    public Vec3 getDismountLocationForPassenger(LivingEntity livingEntity) {
        return new Vec3(this.getX(), this.getBoundingBox().maxY, this.getZ());
    }

    /**
     * Get entity this is riding
     */
    @Nullable
    public Entity getVehicle() {
        return this.vehicle;
    }

    public PushReaction getPistonPushReaction() {
        return PushReaction.NORMAL;
    }

    public SoundSource getSoundSource() {
        return SoundSource.NEUTRAL;
    }

    protected int getFireImmuneTicks() {
        return 1;
    }

    public CommandSourceStack createCommandSourceStack() {
        return new CommandSourceStack(
            this,
            this.position(),
            this.getRotationVector(),
            this.level instanceof ServerLevel ? (ServerLevel)this.level : null,
            this.getPermissionLevel(),
            this.getName().getString(),
            this.getDisplayName(),
            this.level.getServer(),
            this
        );
    }

    protected int getPermissionLevel() {
        return 0;
    }

    public boolean hasPermissions(int level) {
        return this.getPermissionLevel() >= level;
    }

    @Override
    public boolean acceptsSuccess() {
        return this.level.getGameRules().getBoolean(GameRules.RULE_SENDCOMMANDFEEDBACK);
    }

    @Override
    public boolean acceptsFailure() {
        return true;
    }

    @Override
    public boolean shouldInformAdmins() {
        return true;
    }

    public void lookAt(EntityAnchorArgument.Anchor anchor, Vec3 target) {
        Vec3 vec3 = anchor.apply(this);
        double d = target.x - vec3.x;
        double e = target.y - vec3.y;
        double f = target.z - vec3.z;
        double g = Math.sqrt(d * d + f * f);
        this.setXRot(Mth.wrapDegrees((float)(-(Mth.atan2(e, g) * 180.0F / (float)Math.PI))));
        this.setYRot(Mth.wrapDegrees((float)(Mth.atan2(f, d) * 180.0F / (float)Math.PI) - 90.0F));
        this.setYHeadRot(this.getYRot());
        this.xRotO = this.getXRot();
        this.yRotO = this.getYRot();
    }

    public boolean updateFluidHeightAndDoFluidPushing(Tag<Fluid> fluidTag, double motionScale) {
        if (this.touchingUnloadedChunk()) {
            return false;
        }

        AABB aABB = this.getBoundingBox().deflate(0.001);
        int i = Mth.floor(aABB.minX);
        int j = Mth.ceil(aABB.maxX);
        int k = Mth.floor(aABB.minY);
        int l = Mth.ceil(aABB.maxY);
        int m = Mth.floor(aABB.minZ);
        int n = Mth.ceil(aABB.maxZ);
        double d = 0.0;
        boolean bl = this.isPushedByFluid();
        boolean bl2 = false;
        Vec3 vec3 = Vec3.ZERO;
        int o = 0;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int p = i; p < j; p++) {
            for (int q = k; q < l; q++) {
                for (int r = m; r < n; r++) {
                    mutableBlockPos.set(p, q, r);
                    FluidState fluidState = this.level.getFluidState(mutableBlockPos);
                    if (fluidState.is(fluidTag)) {
                        double e = q + fluidState.getHeight(this.level, mutableBlockPos);
                        if (e >= aABB.minY) {
                            bl2 = true;
                            d = Math.max(e - aABB.minY, d);
                            if (bl) {
                                Vec3 vec32 = fluidState.getFlow(this.level, mutableBlockPos);
                                if (d < 0.4) {
                                    vec32 = vec32.scale(d);
                                }

                                vec3 = vec3.add(vec32);
                                o++;
                            }
                        }
                    }
                }
            }
        }

        if (vec3.length() > 0.0) {
            if (o > 0) {
                vec3 = vec3.scale(1.0 / o);
            }

            if (!(this instanceof Player)) {
                vec3 = vec3.normalize();
            }

            Vec3 vec33 = this.getDeltaMovement();
            vec3 = vec3.scale(motionScale * 1.0);
            double f = 0.003;
            if (Math.abs(vec33.x) < 0.003 && Math.abs(vec33.z) < 0.003 && vec3.length() < 0.0045000000000000005) {
                vec3 = vec3.normalize().scale(0.0045000000000000005);
            }

            this.setDeltaMovement(this.getDeltaMovement().add(vec3));
        }

        this.fluidHeight.put(fluidTag, d);
        return bl2;
    }

    public boolean touchingUnloadedChunk() {
        AABB aABB = this.getBoundingBox().inflate(1.0);
        int i = Mth.floor(aABB.minX);
        int j = Mth.ceil(aABB.maxX);
        int k = Mth.floor(aABB.minZ);
        int l = Mth.ceil(aABB.maxZ);
        return !this.level.hasChunksAt(i, k, j, l);
    }

    public double getFluidHeight(Tag<Fluid> tag) {
        return this.fluidHeight.getDouble(tag);
    }

    public double getFluidJumpThreshold() {
        return this.getEyeHeight() < 0.4 ? 0.0 : 0.4;
    }

    public final float getBbWidth() {
        return this.dimensions.width;
    }

    public final float getBbHeight() {
        return this.dimensions.height;
    }

    public abstract Packet<?> getAddEntityPacket();

    public EntityDimensions getDimensions(Pose pose) {
        return this.type.getDimensions();
    }

    public Vec3 position() {
        return this.position;
    }

    @Override
    public BlockPos blockPosition() {
        return this.blockPosition;
    }

    public BlockState getFeetBlockState() {
        return this.level.getBlockState(this.blockPosition());
    }

    public BlockPos eyeBlockPosition() {
        return new BlockPos(this.getEyePosition(1.0F));
    }

    public ChunkPos chunkPosition() {
        return new ChunkPos(this.blockPosition);
    }

    public Vec3 getDeltaMovement() {
        return this.deltaMovement;
    }

    public void setDeltaMovement(Vec3 motion) {
        this.deltaMovement = motion;
    }

    public void setDeltaMovement(double x, double y, double z) {
        this.setDeltaMovement(new Vec3(x, y, z));
    }

    public final int getBlockX() {
        return this.blockPosition.getX();
    }

    public final double getX() {
        return this.position.x;
    }

    public double getX(double scale) {
        return this.position.x + this.getBbWidth() * scale;
    }

    public double getRandomX(double scale) {
        return this.getX((2.0 * this.random.nextDouble() - 1.0) * scale);
    }

    public final int getBlockY() {
        return this.blockPosition.getY();
    }

    public final double getY() {
        return this.position.y;
    }

    public double getY(double scale) {
        return this.position.y + this.getBbHeight() * scale;
    }

    public double getRandomY() {
        return this.getY(this.random.nextDouble());
    }

    public double getEyeY() {
        return this.position.y + this.eyeHeight;
    }

    public final int getBlockZ() {
        return this.blockPosition.getZ();
    }

    public final double getZ() {
        return this.position.z;
    }

    public double getZ(double scale) {
        return this.position.z + this.getBbWidth() * scale;
    }

    public double getRandomZ(double scale) {
        return this.getZ((2.0 * this.random.nextDouble() - 1.0) * scale);
    }

    /**
     * Directly updates the {@link #posX}, {@link posY}, and {@link posZ} fields, without performing any collision checks, updating the bounding box position, or sending any packets. In general, this is not what you want and {@link #setPosition} is better, as that handles the bounding box.
     */
    public final void setPosRaw(double x, double y, double z) {
        if (this.position.x != x || this.position.y != y || this.position.z != z) {
            this.position = new Vec3(x, y, z);
            int i = Mth.floor(x);
            int j = Mth.floor(y);
            int k = Mth.floor(z);
            if (i != this.blockPosition.getX() || j != this.blockPosition.getY() || k != this.blockPosition.getZ()) {
                this.blockPosition = new BlockPos(i, j, k);
            }

            this.levelCallback.onMove();
            GameEventListenerRegistrar gameEventListenerRegistrar = this.getGameEventListenerRegistrar();
            if (gameEventListenerRegistrar != null) {
                gameEventListenerRegistrar.onListenerMove(this.level);
            }
        }
    }

    /**
     * Makes the entity despawn if requirements are reached
     */
    public void checkDespawn() {
    }

    public Vec3 getRopeHoldPosition(float partialTicks) {
        return this.getPosition(partialTicks).add(0.0, this.eyeHeight * 0.7, 0.0);
    }

    public void recreateFromPacket(ClientboundAddEntityPacket clientboundAddEntityPacket) {
        int i = clientboundAddEntityPacket.getId();
        double d = clientboundAddEntityPacket.getX();
        double e = clientboundAddEntityPacket.getY();
        double f = clientboundAddEntityPacket.getZ();
        this.setPacketCoordinates(d, e, f);
        this.moveTo(d, e, f);
        this.setXRot(clientboundAddEntityPacket.getxRot() * 360 / 256.0F);
        this.setYRot(clientboundAddEntityPacket.getyRot() * 360 / 256.0F);
        this.setId(i);
        this.setUUID(clientboundAddEntityPacket.getUUID());
    }

    @Nullable
    public ItemStack getPickResult() {
        return null;
    }

    public void setIsInPowderSnow(boolean bl) {
        this.isInPowderSnow = bl;
    }

    public boolean canFreeze() {
        return !EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES.contains(this.getType());
    }

    public float getYRot() {
        return this.yRot;
    }

    public void setYRot(float f) {
        if (!Float.isFinite(f)) {
            Util.logAndPauseIfInIde("Invalid entity rotation: " + f + ", discarding.");
        } else {
            this.yRot = f;
        }
    }

    public float getXRot() {
        return this.xRot;
    }

    public void setXRot(float f) {
        if (!Float.isFinite(f)) {
            Util.logAndPauseIfInIde("Invalid entity rotation: " + f + ", discarding.");
        } else {
            this.xRot = f;
        }
    }

    public final boolean isRemoved() {
        return this.removalReason != null;
    }

    @Nullable
    public Entity.RemovalReason getRemovalReason() {
        return this.removalReason;
    }

    @Override
    public final void setRemoved(Entity.RemovalReason removalReason) {
        if (this.removalReason == null) {
            this.removalReason = removalReason;
        }

        if (this.removalReason.shouldDestroy()) {
            this.stopRiding();
        }

        this.getPassengers().forEach(Entity::stopRiding);
        this.levelCallback.onRemove(removalReason);
    }

    protected void unsetRemoved() {
        this.removalReason = null;
    }

    @Override
    public void setLevelCallback(EntityInLevelCallback entityInLevelCallback) {
        this.levelCallback = entityInLevelCallback;
    }

    @Override
    public boolean shouldBeSaved() {
        if (this.removalReason != null && !this.removalReason.shouldSave()) {
            return false;
        } else {
            return this.isPassenger() ? false : !this.isVehicle() || !this.hasExactlyOnePlayerPassenger();
        }
    }

    @Override
    public boolean isAlwaysTicking() {
        return false;
    }

    public boolean mayInteract(Level level, BlockPos blockPos) {
        return true;
    }

    @FunctionalInterface
    public interface MoveFunction {
        void accept(Entity entity, double d, double e, double f);
    }

    public enum MovementEmission {
        NONE(false, false),
        SOUNDS(true, false),
        EVENTS(false, true),
        ALL(true, true);

        final boolean sounds;
        final boolean events;

        MovementEmission(boolean bl, boolean bl2) {
            this.sounds = bl;
            this.events = bl2;
        }

        public boolean emitsAnything() {
            return this.events || this.sounds;
        }

        public boolean emitsEvents() {
            return this.events;
        }

        public boolean emitsSounds() {
            return this.sounds;
        }
    }

    public enum RemovalReason {
        KILLED(true, false),
        DISCARDED(true, false),
        UNLOADED_TO_CHUNK(false, true),
        UNLOADED_WITH_PLAYER(false, false),
        CHANGED_DIMENSION(false, false);

        private final boolean destroy;
        private final boolean save;

        RemovalReason(boolean bl, boolean bl2) {
            this.destroy = bl;
            this.save = bl2;
        }

        public boolean shouldDestroy() {
            return this.destroy;
        }

        public boolean shouldSave() {
            return this.save;
        }
    }
}

