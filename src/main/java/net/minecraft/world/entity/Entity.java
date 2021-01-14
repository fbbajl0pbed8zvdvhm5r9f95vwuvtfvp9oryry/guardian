package net.minecraft.world.entity;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.objects.Object2DoubleArrayMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.BlockUtil;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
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

public abstract class Entity implements Nameable, CommandSource {
    protected static final Logger LOGGER = LogManager.getLogger();
    private static final AtomicInteger ENTITY_COUNTER = new AtomicInteger();
    private static final List<ItemStack> EMPTY_LIST = Collections.emptyList();
    private static final AABB INITIAL_AABB = new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
    private static double viewScale = 1.0;
    private final EntityType<?> type;
    private int id = ENTITY_COUNTER.incrementAndGet();
    public boolean blocksBuilding;
    private final List<Entity> passengers = Lists.newArrayList();
    protected int boardingCooldown;
    @Nullable
    private Entity vehicle;
    public boolean forcedLoading;
    public Level level;
    public double xo;
    public double yo;
    public double zo;
    private Vec3 position;
    private BlockPos blockPosition;
    private Vec3 deltaMovement = Vec3.ZERO;
    public float yRot;
    public float xRot;
    public float yRotO;
    public float xRotO;
    private AABB bb = INITIAL_AABB;
    protected boolean onGround;
    public boolean horizontalCollision;
    public boolean verticalCollision;
    public boolean hurtMarked;
    protected Vec3 stuckSpeedMultiplier = Vec3.ZERO;
    public boolean removed;
    public float walkDistO;
    public float walkDist;
    public float moveDist;
    public float fallDistance;
    private float nextStep = 1.0F;
    private float nextFlap = 1.0F;
    public double xOld;
    public double yOld;
    public double zOld;
    public float maxUpStep;
    public boolean noPhysics;
    public float pushthrough;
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
    private static final EntityDataAccessor<Integer> DATA_AIR_SUPPLY_ID = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<Component>> DATA_CUSTOM_NAME = SynchedEntityData.defineId(
        Entity.class, EntityDataSerializers.OPTIONAL_COMPONENT
    );
    private static final EntityDataAccessor<Boolean> DATA_CUSTOM_NAME_VISIBLE = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_SILENT = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_NO_GRAVITY = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Pose> DATA_POSE = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.POSE);
    public boolean inChunk;
    public int xChunk;
    public int yChunk;
    public int zChunk;
    private boolean movedSinceLastChunkCheck;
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
    protected boolean glowing;
    private final Set<String> tags = Sets.newHashSet();
    private boolean forceChunkAddition;
    private final double[] pistonDeltas = new double[]{0.0, 0.0, 0.0};
    private long pistonDeltasGameTime;
    private EntityDimensions dimensions;
    private float eyeHeight;

    public Entity(EntityType<?> type, Level level) {
        this.type = type;
        this.level = level;
        this.dimensions = type.getDimensions();
        this.position = Vec3.ZERO;
        this.blockPosition = BlockPos.ZERO;
        this.packetCoordinates = Vec3.ZERO;
        this.setPos(0.0, 0.0, 0.0);
        this.entityData = new SynchedEntityData(this);
        this.entityData.define(DATA_SHARED_FLAGS_ID, (byte)0);
        this.entityData.define(DATA_AIR_SUPPLY_ID, this.getMaxAirSupply());
        this.entityData.define(DATA_CUSTOM_NAME_VISIBLE, false);
        this.entityData.define(DATA_CUSTOM_NAME, Optional.empty());
        this.entityData.define(DATA_SILENT, false);
        this.entityData.define(DATA_NO_GRAVITY, false);
        this.entityData.define(DATA_POSE, Pose.STANDING);
        this.defineSynchedData();
        this.eyeHeight = this.getEyeHeight(Pose.STANDING, this.dimensions);
    }

    @Environment(EnvType.CLIENT)
    public boolean isColliding(BlockPos pos, BlockState state) {
        VoxelShape voxelShape = state.getCollisionShape(this.level, pos, CollisionContext.of(this));
        VoxelShape voxelShape2 = voxelShape.move(pos.getX(), pos.getY(), pos.getZ());
        return Shapes.joinIsNotEmpty(voxelShape2, Shapes.create(this.getBoundingBox()), BooleanOp.AND);
    }

    @Environment(EnvType.CLIENT)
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

    public void setPacketCoordinates(Vec3 packetCoordinates) {
        this.packetCoordinates = packetCoordinates;
    }

    @Environment(EnvType.CLIENT)
    public Vec3 getPacketCoordinates() {
        return this.packetCoordinates;
    }

    public EntityType<?> getType() {
        return this.type;
    }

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
        this.remove();
    }

    protected abstract void defineSynchedData();

    public SynchedEntityData getEntityData() {
        return this.entityData;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Entity ? ((Entity)other).id == this.id : false;
    }

    @Override
    public int hashCode() {
        return this.id;
    }

    public void remove() {
        this.removed = true;
    }

    @Environment(EnvType.CLIENT)
    protected void resetPos() {
        if (this.level != null) {
            for (double d = this.getY(); d > 0.0 && d < 256.0; d++) {
                this.setPos(this.getX(), d, this.getZ());
                if (this.level.noCollision(this)) {
                    break;
                }
            }

            this.setDeltaMovement(Vec3.ZERO);
            this.xRot = 0.0F;
        }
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
    protected void setRot(float yRot, float xRot) {
        this.yRot = yRot % 360.0F;
        this.xRot = xRot % 360.0F;
    }

    /**
     * Sets the x,y,z of the entity from the given parameters. Also seems to set up a bounding box.
     */
    public void setPos(double x, double y, double z) {
        this.setPosRaw(x, y, z);
        this.setBoundingBox(this.dimensions.makeBoundingBox(x, y, z));
    }

    /**
     * Recomputes this entity's bounding box so that it is positioned at this entity's X/Y/Z.
     */
    protected void reapplyPosition() {
        this.setPos(this.position.x, this.position.y, this.position.z);
    }

    @Environment(EnvType.CLIENT)
    public void turn(double yRot, double xRot) {
        double d = xRot * 0.15;
        double e = yRot * 0.15;
        this.xRot = (float)(this.xRot + d);
        this.yRot = (float)(this.yRot + e);
        this.xRot = Mth.clamp(this.xRot, -90.0F, 90.0F);
        this.xRotO = (float)(this.xRotO + d);
        this.yRotO = (float)(this.yRotO + e);
        this.xRotO = Mth.clamp(this.xRotO, -90.0F, 90.0F);
        if (this.vehicle != null) {
            this.vehicle.onPassengerTurned(this);
        }
    }

    /**
     * Called to update the entity's position/logic.
     */
    public void tick() {
        if (!this.level.isClientSide) {
            this.setSharedFlag(6, this.isGlowing());
        }

        this.baseTick();
    }

    /**
     * Gets called every tick from main Entity class
     */
    public void baseTick() {
        this.level.getProfiler().push("entityBaseTick");
        if (this.isPassenger() && this.getVehicle().removed) {
            this.stopRiding();
        }

        if (this.boardingCooldown > 0) {
            this.boardingCooldown--;
        }

        this.walkDistO = this.walkDist;
        this.xRotO = this.xRot;
        this.yRotO = this.yRot;
        this.handleNetherPortal();
        if (this.canSpawnSprintParticle()) {
            this.spawnSprintParticle();
        }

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
        }

        if (this.isInLava()) {
            this.lavaHurt();
            this.fallDistance *= 0.5F;
        }

        if (this.getY() < -64.0) {
            this.outOfWorld();
        }

        if (!this.level.isClientSide) {
            this.setSharedFlag(0, this.remainingFireTicks > 0);
        }

        this.firstTick = false;
        this.level.getProfiler().pop();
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
    protected void lavaHurt() {
        if (!this.fireImmune()) {
            this.setSecondsOnFire(15);
            this.hurt(DamageSource.LAVA, 4.0F);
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

    public void setRemainingFireTicks(int remainingFireTicks) {
        this.remainingFireTicks = remainingFireTicks;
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
        this.remove();
    }

    /**
     * Checks if the offset position from the entity's current position has a collision with a block or a liquid.
     */
    public boolean isFree(double x, double y, double z) {
        return this.isFree(this.getBoundingBox().move(x, y, z));
    }

    /**
     * Determines if the entity has no collision with a block or a liquid within the specified bounding box.
     */
    private boolean isFree(AABB box) {
        return this.level.noCollision(this, box) && !this.level.containsAnyLiquid(box);
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    public boolean isOnGround() {
        return this.onGround;
    }

    public void move(MoverType type, Vec3 pos) {
        if (this.noPhysics) {
            this.setBoundingBox(this.getBoundingBox().move(pos));
            this.setLocationFromBoundingbox();
        } else {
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
                this.setBoundingBox(this.getBoundingBox().move(vec3));
                this.setLocationFromBoundingbox();
            }

            this.level.getProfiler().pop();
            this.level.getProfiler().push("rest");
            this.horizontalCollision = !Mth.equal(pos.x, vec3.x) || !Mth.equal(pos.z, vec3.z);
            this.verticalCollision = pos.y != vec3.y;
            this.onGround = this.verticalCollision && pos.y < 0.0;
            BlockPos blockPos = this.getOnPos();
            BlockState blockState = this.level.getBlockState(blockPos);
            this.checkFallDamage(vec3.y, this.onGround, blockState, blockPos);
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
                block.stepOn(this.level, blockPos, this);
            }

            if (this.isMovementNoisy() && !this.isPassenger()) {
                double d = vec3.x;
                double e = vec3.y;
                double f = vec3.z;
                if (!block.is(BlockTags.CLIMBABLE)) {
                    e = 0.0;
                }

                this.walkDist = (float)(this.walkDist + Mth.sqrt(getHorizontalDistanceSqr(vec3)) * 0.6);
                this.moveDist = (float)(this.moveDist + Mth.sqrt(d * d + e * e + f * f) * 0.6);
                if (this.moveDist > this.nextStep && !blockState.isAir()) {
                    this.nextStep = this.nextStep();
                    if (this.isInWater()) {
                        Entity entity = this.isVehicle() && this.getControllingPassenger() != null ? this.getControllingPassenger() : this;
                        float g = entity == this ? 0.35F : 0.4F;
                        Vec3 vec33 = entity.getDeltaMovement();
                        float h = Mth.sqrt(vec33.x * vec33.x * 0.2F + vec33.y * vec33.y + vec33.z * vec33.z * 0.2F) * g;
                        if (h > 1.0F) {
                            h = 1.0F;
                        }

                        this.playSwimSound(h);
                    } else {
                        this.playStepSound(blockPos, blockState);
                    }
                } else if (this.moveDist > this.nextFlap && this.makeFlySound() && blockState.isAir()) {
                    this.nextFlap = this.playFlySound(this.moveDist);
                }
            }

            try {
                this.checkInsideBlocks();
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.forThrowable(throwable, "Checking entity block collision");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being checked for collision");
                this.fillCrashReportCategory(crashReportCategory);
                throw new ReportedException(crashReport);
            }

            float i = this.getBlockSpeedFactor();
            this.setDeltaMovement(this.getDeltaMovement().multiply(i, 1.0, i));
            if (this.level
                    .getBlockStatesIfLoaded(this.getBoundingBox().deflate(0.001))
                    .noneMatch(loadedState -> loadedState.is(BlockTags.FIRE) || loadedState.is(Blocks.LAVA))
                && this.remainingFireTicks <= 0) {
                this.setRemainingFireTicks(-this.getFireImmuneTicks());
            }

            if (this.isInWaterRainOrBubble() && this.isOnFire()) {
                this.playSound(SoundEvents.GENERIC_EXTINGUISH_FIRE, 0.7F, 1.6F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                this.setRemainingFireTicks(-this.getFireImmuneTicks());
            }

            this.level.getProfiler().pop();
        }
    }

    protected BlockPos getOnPos() {
        int i = Mth.floor(this.position.x);
        int j = Mth.floor(this.position.y - 0.2F);
        int k = Mth.floor(this.position.z);
        BlockPos blockPos = new BlockPos(i, j, k);
        if (this.level.getBlockState(blockPos).isAir()) {
            BlockPos blockPos2 = blockPos.below();
            BlockState blockState = this.level.getBlockState(blockPos2);
            Block block = blockState.getBlock();
            if (block.is(BlockTags.FENCES) || block.is(BlockTags.WALLS) || block instanceof FenceGateBlock) {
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
        Block block = this.level.getBlockState(this.blockPosition()).getBlock();
        float f = block.getSpeedFactor();
        if (block != Blocks.WATER && block != Blocks.BUBBLE_COLUMN) {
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
                if (getHorizontalDistanceSqr(vec34) > getHorizontalDistanceSqr(vec32)) {
                    vec32 = vec34;
                }
            }

            if (getHorizontalDistanceSqr(vec32) > getHorizontalDistanceSqr(vec3)) {
                return vec32.add(
                    collideBoundingBoxHeuristically(
                        this, new Vec3(0.0, -vec32.y + vec.y, 0.0), aABB.move(vec32), this.level, collisionContext, rewindableStream
                    )
                );
            }
        }

        return vec3;
    }

    public static double getHorizontalDistanceSqr(Vec3 vector) {
        return vector.x * vector.x + vector.z * vector.z;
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

    public void setLocationFromBoundingbox() {
        AABB aABB = this.getBoundingBox();
        this.setPosRaw((aABB.minX + aABB.maxX) / 2.0, aABB.minY, (aABB.minZ + aABB.maxZ) / 2.0);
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
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        if (this.level.hasChunksAt(blockPos, blockPos2)) {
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
                            CrashReportCategory.populateBlockDetails(crashReportCategory, mutableBlockPos, blockState);
                            throw new ReportedException(crashReport);
                        }
                    }
                }
            }
        }
    }

    protected void onInsideBlock(BlockState state) {
    }

    protected void playStepSound(BlockPos pos, BlockState state) {
        if (!state.getMaterial().isLiquid()) {
            BlockState blockState = this.level.getBlockState(pos.above());
            SoundType soundType = blockState.is(Blocks.SNOW) ? blockState.getSoundType() : state.getSoundType();
            this.playSound(soundType.getStepSound(), soundType.getVolume() * 0.15F, soundType.getPitch());
        }
    }

    protected void playSwimSound(float volume) {
        this.playSound(this.getSwimSound(), volume, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
    }

    protected float playFlySound(float volume) {
        return 0.0F;
    }

    protected boolean makeFlySound() {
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

    protected boolean isMovementNoisy() {
        return true;
    }

    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
        if (onGround) {
            if (this.fallDistance > 0.0F) {
                state.getBlock().fallOn(this.level, pos, this, this.fallDistance);
            }

            this.fallDistance = 0.0F;
        } else if (y < 0.0) {
            this.fallDistance = (float)(this.fallDistance - y);
        }
    }

    public boolean fireImmune() {
        return this.getType().fireImmune();
    }

    public boolean causeFallDamage(float fallDistance, float damageMultiplier) {
        if (this.isVehicle()) {
            for (Entity entity : this.getPassengers()) {
                entity.causeFallDamage(fallDistance, damageMultiplier);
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
        Entity entity = this.getVehicle();
        if (entity instanceof Boat) {
            Boat boat = (Boat)entity;
            if (!boat.isUnderWater() && boat.getBoundingBox().maxY >= d && boat.getBoundingBox().minY <= d) {
                return;
            }
        }

        BlockPos blockPos = new BlockPos(this.getX(), d, this.getZ());
        FluidState fluidState = this.level.getFluidState(blockPos);

        for (Tag<Fluid> tag : FluidTags.getWrappers()) {
            if (fluidState.is(tag)) {
                double e = blockPos.getY() + fluidState.getHeight(this.level, blockPos);
                if (e > d) {
                    this.fluidOnEyes = tag;
                }

                return;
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
        float g = Mth.sqrt(vec3.x * vec3.x * 0.2F + vec3.y * vec3.y + vec3.z * vec3.z * 0.2F) * f;
        if (g > 1.0F) {
            g = 1.0F;
        }

        if (g < 0.25) {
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
        Vec3 vec3 = getInputVector(relative, amount, this.yRot);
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
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(this.getX(), 0.0, this.getZ());
        if (this.level.hasChunkAt(mutableBlockPos)) {
            mutableBlockPos.setY(Mth.floor(this.getEyeY()));
            return this.level.getBrightness(mutableBlockPos);
        } else {
            return 0.0F;
        }
    }

    public void setLevel(Level level) {
        this.level = level;
    }

    /**
     * Sets position and rotation, clamping and wrapping params to valid values. Used by network code.
     */
    public void absMoveTo(double x, double y, double z, float yRot, float xRot) {
        this.absMoveTo(x, y, z);
        this.yRot = yRot % 360.0F;
        this.xRot = Mth.clamp(xRot, -90.0F, 90.0F) % 360.0F;
        this.yRotO = this.yRot;
        this.xRotO = this.xRot;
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
        this.moveTo(x, y, z, this.yRot, this.xRot);
    }

    public void moveTo(BlockPos pos, float yRot, float xRot) {
        this.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yRot, xRot);
    }

    /**
     * Sets the location and rotation of the entity in the world.
     */
    public void moveTo(double x, double y, double z, float yRot, float xRot) {
        this.setPosAndOldPos(x, y, z);
        this.yRot = yRot;
        this.xRot = xRot;
        this.reapplyPosition();
    }

    public void setPosAndOldPos(double x, double y, double z) {
        this.setPosRaw(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
        this.xOld = x;
        this.yOld = y;
        this.zOld = z;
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
    public void playerTouch(Player player) {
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
                    f = Mth.sqrt(f);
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
                    d *= 1.0F - this.pushthrough;
                    e *= 1.0F - this.pushthrough;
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
     * Returns the current X rotation of the entity.
     */
    public float getViewXRot(float partialTicks) {
        return partialTicks == 1.0F ? this.xRot : Mth.lerp(partialTicks, this.xRotO, this.xRot);
    }

    /**
     * Returns the current Y rotation of the entity.
     */
    public float getViewYRot(float partialTick) {
        return partialTick == 1.0F ? this.yRot : Mth.lerp(partialTick, this.yRotO, this.yRot);
    }

    /**
     * Calculates the view vector using the X and Y rotation of an entity.
     */
    protected final Vec3 calculateViewVector(float xRot, float yRot) {
        float f = xRot * (float) (Math.PI / 180.0);
        float g = -yRot * (float) (Math.PI / 180.0);
        float h = Mth.cos(g);
        float i = Mth.sin(g);
        float j = Mth.cos(f);
        float k = Mth.sin(f);
        return new Vec3(i * j, -k, h * j);
    }

    public final Vec3 getUpVector(float partialTicks) {
        return this.calculateUpVector(this.getViewXRot(partialTicks), this.getViewYRot(partialTicks));
    }

    protected final Vec3 calculateUpVector(float xRot, float yRot) {
        return this.calculateViewVector(xRot - 90.0F, yRot);
    }

    public final Vec3 getEyePosition(float partialTicks) {
        if (partialTicks == 1.0F) {
            return new Vec3(this.getX(), this.getEyeY(), this.getZ());
        }

        double d = Mth.lerp(partialTicks, this.xo, this.getX());
        double e = Mth.lerp(partialTicks, this.yo, this.getY()) + this.getEyeHeight();
        double f = Mth.lerp(partialTicks, this.zo, this.getZ());
        return new Vec3(d, e, f);
    }

    public HitResult pick(double hitDistance, float partialTicks, boolean hitFluids) {
        Vec3 vec3 = this.getEyePosition(partialTicks);
        Vec3 vec32 = this.getViewVector(partialTicks);
        Vec3 vec33 = vec3.add(vec32.x * hitDistance, vec32.y * hitDistance, vec32.z * hitDistance);
        return this.level.clip(new ClipContext(vec3, vec33, ClipContext.Block.OUTLINE, hitFluids ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE, this));
    }

    @Environment(EnvType.CLIENT)
    public Vec3 getLightProbePosition(float partialTicks) {
        return this.getEyePosition(partialTicks);
    }

    @Environment(EnvType.CLIENT)
    public final Vec3 getPosition(float partialTicks) {
        double d = Mth.lerp(partialTicks, this.xo, this.getX());
        double e = Mth.lerp(partialTicks, this.yo, this.getY());
        double f = Mth.lerp(partialTicks, this.zo, this.getZ());
        return new Vec3(d, e, f);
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

    /**
     * Writes this entity to NBT, unless it has been removed. Also writes this entity's passengers, and the entity type ID (so the produced NBT is sufficient to recreate the entity).
     * 
     * Generally, {@link #writeUnlessPassenger} or {@link #writeWithoutTypeId} should be used instead of this method.
     * 
     * @return True if the entity was written (and the passed compound should be saved)" false if the entity was not written.
     */
    public boolean saveAsPassenger(CompoundTag compound) {
        String string = this.getEncodeId();
        if (!this.removed && string != null) {
            compound.putString("id", string);
            this.saveWithoutId(compound);
            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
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
    @Environment(EnvType.CLIENT)
    public boolean shouldRenderAtSqrDistance(double distance) {
        double d = this.getBoundingBox().getSize();
        if (Double.isNaN(d)) {
            d = 1.0;
        }

        d *= 64.0 * viewScale;
        return distance < d * d;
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
            compound.put("Rotation", this.newFloatList(this.yRot, this.xRot));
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

            if (this.glowing) {
                compound.putBoolean("Glowing", this.glowing);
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
            this.setPosAndOldPos(listTag.getDouble(0), listTag.getDouble(1), listTag.getDouble(2));
            this.yRot = listTag3.getFloat(0);
            this.xRot = listTag3.getFloat(1);
            this.yRotO = this.yRot;
            this.xRotO = this.xRot;
            this.setYHeadRot(this.yRot);
            this.setYBodyRot(this.yRot);
            this.fallDistance = compound.getFloat("FallDistance");
            this.remainingFireTicks = compound.getShort("Fire");
            this.setAirSupply(compound.getShort("Air"));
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

            if (Double.isFinite(this.yRot) && Double.isFinite(this.xRot)) {
                this.reapplyPosition();
                this.setRot(this.yRot, this.xRot);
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
                this.setGlowing(compound.getBoolean("Glowing"));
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
    public ItemEntity spawnAtLocation(ItemLike item, int offsetY) {
        return this.spawnAtLocation(new ItemStack(item), offsetY);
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
        return !this.removed;
    }

    /**
     * Checks if this entity is inside of an opaque block
     */
    public boolean isInWall() {
        if (this.noPhysics) {
            return false;
        }

        float f = 0.1F;
        float g = this.dimensions.width * 0.8F;
        AABB aABB = AABB.ofSize(g, 0.1F, g).move(this.getX(), this.getEyeY(), this.getZ());
        return this.level.getBlockCollisions(this, aABB, (state, pos) -> state.isSuffocating(this.level, pos)).findAny().isPresent();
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

    private void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (this.hasPassenger(passenger)) {
            double d = this.getY() + this.getPassengersRidingOffset() + passenger.getMyRidingOffset();
            callback.accept(passenger, this.getX(), d, this.getZ());
        }
    }

    /**
     * Returns the Y Offset of this entity.
     */
    public double getMyRidingOffset() {
        return 0.0;
    }

    /**
     * Applies this entity's orientation to another entity. Used to update passenger orientation.
     */
    @Environment(EnvType.CLIENT)
    public void onPassengerTurned(Entity entityToUpdate) {
    }

    /**
     * Returns the Y offset from the entity's position for any entity riding this one.
     */
    public double getPassengersRidingOffset() {
        return this.dimensions.height * 0.75;
    }

    public boolean startRiding(Entity vehicle) {
        return this.startRiding(vehicle, false);
    }

    @Environment(EnvType.CLIENT)
    public boolean showVehicleHealth() {
        return this instanceof LivingEntity;
    }

    public boolean startRiding(Entity vehicle, boolean force) {
        for (Entity entity = vehicle; entity.vehicle != null; entity = entity.vehicle) {
            if (entity.vehicle == this) {
                return false;
            }
        }

        if (force || this.canRide(vehicle) && vehicle.canAddPassenger(this)) {
            if (this.isPassenger()) {
                this.stopRiding();
            }

            this.setPose(Pose.STANDING);
            this.vehicle = vehicle;
            this.vehicle.addPassenger(this);
            return true;
        } else {
            return false;
        }
    }

    protected boolean canRide(Entity vehicle) {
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

        if (!this.level.isClientSide && passenger instanceof Player && !(this.getControllingPassenger() instanceof Player)) {
            this.passengers.add(0, passenger);
        } else {
            this.passengers.add(passenger);
        }
    }

    protected void removePassenger(Entity passenger) {
        if (passenger.getVehicle() == this) {
            throw new IllegalStateException("Use x.stopRiding(y), not y.removePassenger(x)");
        }

        this.passengers.remove(passenger);
        passenger.boardingCooldown = 60;
    }

    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().size() < 1;
    }

    public float getPickRadius() {
        return 0.0F;
    }

    /**
     * Sets a target for the client to interpolate towards over the next few ticks
     */
    @Environment(EnvType.CLIENT)
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int lerpSteps, boolean teleport) {
        this.setPos(x, y, z);
        this.setRot(yRot, xRot);
    }

    @Environment(EnvType.CLIENT)
    public void lerpHeadTo(float yaw, int pitch) {
        this.setYHeadRot(yaw);
    }

    /**
     * returns a (normalized) vector of where this entity is looking
     */
    public Vec3 getLookAngle() {
        return this.calculateViewVector(this.xRot, this.yRot);
    }

    /**
     * returns the Entity's pitch and yaw as a Vec2f
     */
    public Vec2 getRotationVector() {
        return new Vec2(this.xRot, this.yRot);
    }

    @Environment(EnvType.CLIENT)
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

    public Iterable<ItemStack> getHandSlots() {
        return EMPTY_LIST;
    }

    /**
     * Updates the entity motion clientside, called by packets from the server
     */
    @Environment(EnvType.CLIENT)
    public void lerpMotion(double x, double y, double z) {
        this.setDeltaMovement(x, y, z);
    }

    /**
     * Handles an entity event fired from {@link net.minecraft.world.level.Level#broadcastEntityEvent}.
     */
    @Environment(EnvType.CLIENT)
    public void handleEntityEvent(byte id) {
        switch (id) {
            case 53:
                HoneyBlock.showSlideParticles(this);
        }
    }

    /**
     * Setups the entity to do the hurt animation. Only used by packets in multiplayer.
     */
    @Environment(EnvType.CLIENT)
    public void animateHurt() {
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
        return !this.getPassengers().isEmpty();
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

    @Environment(EnvType.CLIENT)
    public boolean isVisuallyCrawling() {
        return this.isVisuallySwimming() && !this.isInWater();
    }

    public void setSwimming(boolean swimming) {
        this.setSharedFlag(4, swimming);
    }

    public boolean isGlowing() {
        return this.glowing || this.level.isClientSide && this.getSharedFlag(6);
    }

    public void setGlowing(boolean glowing) {
        this.glowing = glowing;
        if (!this.level.isClientSide) {
            this.setSharedFlag(6, this.glowing);
        }
    }

    public boolean isInvisible() {
        return this.getSharedFlag(5);
    }

    /**
     * Only used by renderer in EntityLivingBase subclasses.
     * Determines if an entity is visible or not to a specific player, if the entity is normally invisible.
     * For EntityLivingBase subclasses, returning false when invisible will render the entity semi-transparent.
     */
    @Environment(EnvType.CLIENT)
    public boolean isInvisibleTo(Player player) {
        if (player.isSpectator()) {
            return false;
        }

        Team team = this.getTeam();
        return team != null && player != null && player.getTeam() == team && team.canSeeFriendlyInvisibles() ? false : this.isInvisible();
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
     * Sets the head's Y rotation of the entity.
     */
    public void setYHeadRot(float yHeadRot) {
    }

    /**
     * Set the body Y rotation of the entity.
     */
    public void setYBodyRot(float yBodyRot) {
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
    public boolean isInvulnerableTo(DamageSource damageSource) {
        return this.invulnerable && damageSource != DamageSource.OUT_OF_WORLD && !damageSource.isCreativePlayer();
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
        this.moveTo(entity.getX(), entity.getY(), entity.getZ(), entity.yRot, entity.xRot);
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
        if (this.level instanceof ServerLevel && !this.removed) {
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
                entity.moveTo(portalInfo.pos.x, portalInfo.pos.y, portalInfo.pos.z, portalInfo.yRot, entity.xRot);
                entity.setDeltaMovement(portalInfo.speed);
                server.addFromAnotherDimension(entity);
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
        this.removed = true;
    }

    @Nullable
    protected PortalInfo findDimensionEntryPoint(ServerLevel destination) {
        boolean bl = this.level.dimension() == Level.END && destination.dimension() == Level.OVERWORLD;
        boolean bl2 = destination.dimension() == Level.END;
        if (!bl && !bl2) {
            boolean bl3 = destination.dimension() == Level.NETHER;
            if (this.level.dimension() != Level.NETHER && !bl3) {
                return null;
            }

            WorldBorder worldBorder = destination.getWorldBorder();
            double d = Math.max(-2.9999872E7, worldBorder.getMinX() + 16.0);
            double e = Math.max(-2.9999872E7, worldBorder.getMinZ() + 16.0);
            double f = Math.min(2.9999872E7, worldBorder.getMaxX() - 16.0);
            double g = Math.min(2.9999872E7, worldBorder.getMaxZ() - 16.0);
            double h = DimensionType.getTeleportationScale(this.level.dimensionType(), destination.dimensionType());
            BlockPos blockPos3 = new BlockPos(Mth.clamp(this.getX() * h, d, f), this.getY(), Mth.clamp(this.getZ() * h, e, g));
            return this.getExitPortal(destination, blockPos3, bl3)
                .map(
                    exitPortal -> {
                        BlockState blockState = this.level.getBlockState(this.portalEntrancePos);
                        Direction.Axis axis;
                        Vec3 vec3;
                        if (blockState.hasProperty(BlockStateProperties.HORIZONTAL_AXIS)) {
                            axis = blockState.getValue(BlockStateProperties.HORIZONTAL_AXIS);
                            BlockUtil.FoundRectangle foundRectangle = BlockUtil.getLargestRectangleAround(
                                this.portalEntrancePos, axis, 21, Direction.Axis.Y, 21, pos -> this.level.getBlockState(pos) == blockState
                            );
                            vec3 = this.getRelativePortalPosition(axis, foundRectangle);
                        } else {
                            axis = Direction.Axis.X;
                            vec3 = new Vec3(0.5, 0.0, 0.0);
                        }

                        return PortalShape.createPortalInfo(
                            destination, exitPortal, axis, vec3, this.getDimensions(this.getPose()), this.getDeltaMovement(), this.yRot, this.xRot
                        );
                    }
                )
                .orElse(null);
        } else {
            BlockPos blockPos;
            if (bl2) {
                blockPos = ServerLevel.END_SPAWN_POINT;
            } else {
                blockPos = destination.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, destination.getSharedSpawnPos());
            }

            return new PortalInfo(new Vec3(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5), this.getDeltaMovement(), this.yRot, this.xRot);
        }
    }

    protected Vec3 getRelativePortalPosition(Direction.Axis axis, BlockUtil.FoundRectangle portal) {
        return PortalShape.getRelativePosition(portal, axis, this.position(), this.getDimensions(this.getPose()));
    }

    /**
     * @param findFrom Position where searching starts from
     */
    protected Optional<BlockUtil.FoundRectangle> getExitPortal(ServerLevel destination, BlockPos findFrom, boolean isToNether) {
        return destination.getPortalForcer().findPortalAround(findFrom, isToNether);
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
            "Entity's Block location", CrashReportCategory.formatLocation(Mth.floor(this.getX()), Mth.floor(this.getY()), Mth.floor(this.getZ()))
        );
        Vec3 vec3 = this.getDeltaMovement();
        category.setDetail("Entity's Momentum", String.format(Locale.ROOT, "%.2f, %.2f, %.2f", vec3.x, vec3.y, vec3.z));
        category.setDetail("Entity's Passengers", () -> this.getPassengers().toString());
        category.setDetail("Entity's Vehicle", () -> this.getVehicle().toString());
    }

    public void setUUID(UUID uniqueId) {
        this.uuid = uniqueId;
        this.stringUUID = this.uuid.toString();
    }

    /**
     * Return whether this entity should be rendered as on fire.
     */
    @Environment(EnvType.CLIENT)
    public boolean displayFireAnimation() {
        return this.isOnFire() && !this.isSpectator();
    }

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

    @Environment(EnvType.CLIENT)
    public static double getViewScale() {
        return viewScale;
    }

    @Environment(EnvType.CLIENT)
    public static void setViewScale(double renderDistWeight) {
        viewScale = renderDistWeight;
    }

    @Override
    public Component getDisplayName() {
        return PlayerTeam.formatNameForTeam(this.getTeam(), this.getName())
            .withStyle(currentStyle -> currentStyle.withHoverEvent(this.createHoverEvent()).withInsertion(this.getStringUUID()));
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

    /**
     * Sets the position of the entity and updates the 'last' variables
     */
    public void teleportTo(double x, double y, double z) {
        if (this.level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)this.level;
            this.moveTo(x, y, z, this.yRot, this.xRot);
            this.getSelfAndPassengers().forEach(currentEntity -> {
                serverLevel.updateChunkPos(currentEntity);
                currentEntity.forceChunkAddition = true;

                for (Entity entity : currentEntity.passengers) {
                    currentEntity.positionRider(entity, Entity::moveTo);
                }
            });
        }
    }

    @Environment(EnvType.CLIENT)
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
        if (entityDimensions2.width < entityDimensions.width) {
            double d = entityDimensions2.width / 2.0;
            this.setBoundingBox(
                new AABB(this.getX() - d, this.getY(), this.getZ() - d, this.getX() + d, this.getY() + entityDimensions2.height, this.getZ() + d)
            );
        } else {
            AABB aABB = this.getBoundingBox();
            this.setBoundingBox(
                new AABB(
                    aABB.minX,
                    aABB.minY,
                    aABB.minZ,
                    aABB.minX + entityDimensions2.width,
                    aABB.minY + entityDimensions2.height,
                    aABB.minZ + entityDimensions2.width
                )
            );
            if (entityDimensions2.width > entityDimensions.width && !this.firstTick && !this.level.isClientSide) {
                float f = entityDimensions.width - entityDimensions2.width;
                this.move(MoverType.SELF, new Vec3(f, 0.0, f));
            }
        }
    }

    /**
     * Gets the horizontal facing direction of this Entity.
     */
    public Direction getDirection() {
        return Direction.fromYRot(this.yRot);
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

    public AABB getBoundingBox() {
        return this.bb;
    }

    protected AABB getBoundingBoxForPose(Pose pose) {
        EntityDimensions entityDimensions = this.getDimensions(pose);
        float f = entityDimensions.width / 2.0F;
        Vec3 vec3 = new Vec3(this.getX() - f, this.getY(), this.getZ() - f);
        Vec3 vec32 = new Vec3(this.getX() + f, this.getY() + entityDimensions.height, this.getZ() + f);
        return new AABB(vec3, vec32);
    }

    /**
     * Gets the bounding box of this Entity, adjusted to take auxiliary entities into account (e.g. the tile contained by a minecart, such as a command block).
     */
    @Environment(EnvType.CLIENT)
    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox();
    }

    public void setBoundingBox(AABB bb) {
        this.bb = bb;
    }

    protected float getEyeHeight(Pose pose, EntityDimensions dimension) {
        return dimension.height * 0.85F;
    }

    @Environment(EnvType.CLIENT)
    public float getEyeHeight(Pose pose) {
        return this.getEyeHeight(pose, this.getDimensions(pose));
    }

    public final float getEyeHeight() {
        return this.eyeHeight;
    }

    public boolean setSlot(int slotIndex, ItemStack stack) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public Vec3 getLeashOffset() {
        return new Vec3(0.0, this.getEyeHeight(), this.getBbWidth() * 0.4F);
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
    public void startSeenByPlayer(ServerPlayer serverPlayer) {
    }

    /**
     * Removes the given player from the list of players tracking this entity. See {@link Entity#addTrackingPlayer} for more information on tracking.
     */
    public void stopSeenByPlayer(ServerPlayer serverPlayer) {
    }

    /**
     * Transforms the entity's current yaw with the given Rotation and returns it. This does not have a side-effect.
     */
    public float rotate(Rotation transformRotation) {
        float f = Mth.wrapDegrees(this.yRot);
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
        float f = Mth.wrapDegrees(this.yRot);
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

    public boolean checkAndResetForcedChunkAdditionFlag() {
        boolean bl = this.forceChunkAddition;
        this.forceChunkAddition = false;
        return bl;
    }

    public boolean checkAndResetUpdateChunkPos() {
        boolean bl = this.movedSinceLastChunkCheck;
        this.movedSinceLastChunkCheck = false;
        return bl;
    }

    /**
     * For vehicles, the first passenger is generally considered the controller and "drives" the vehicle. For example, Pigs, Horses, and Boats are generally "steered" by the controlling passenger.
     */
    @Nullable
    public Entity getControllingPassenger() {
        return null;
    }

    public List<Entity> getPassengers() {
        return this.passengers.isEmpty() ? Collections.emptyList() : Lists.newArrayList(this.passengers);
    }

    public boolean hasPassenger(Entity entity) {
        for (Entity entity2 : this.getPassengers()) {
            if (entity2.equals(entity)) {
                return true;
            }
        }

        return false;
    }

    public boolean hasPassenger(Class<? extends Entity> passengerClass) {
        for (Entity entity : this.getPassengers()) {
            if (passengerClass.isAssignableFrom(entity.getClass())) {
                return true;
            }
        }

        return false;
    }

    public Collection<Entity> getIndirectPassengers() {
        Set<Entity> set = Sets.newHashSet();

        for (Entity entity : this.getPassengers()) {
            set.add(entity);
            entity.fillIndirectPassengers(false, set);
        }

        return set;
    }

    public Stream<Entity> getSelfAndPassengers() {
        return Stream.concat(Stream.of(this), this.passengers.stream().flatMap(Entity::getSelfAndPassengers));
    }

    public boolean hasOnePlayerPassenger() {
        Set<Entity> set = Sets.newHashSet();
        this.fillIndirectPassengers(true, set);
        return set.size() == 1;
    }

    private void fillIndirectPassengers(boolean onlyPlayers, Set<Entity> fillTo) {
        for (Entity entity : this.getPassengers()) {
            if (!onlyPlayers || ServerPlayer.class.isAssignableFrom(entity.getClass())) {
                fillTo.add(entity);
            }

            entity.fillIndirectPassengers(onlyPlayers, fillTo);
        }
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

    public boolean isControlledByLocalInstance() {
        Entity entity = this.getControllingPassenger();
        return entity instanceof Player ? ((Player)entity).isLocalPlayer() : !this.level.isClientSide;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasIndirectPassenger(Entity entity) {
        for (Entity entity2 : this.getPassengers()) {
            if (entity2.equals(entity)) {
                return true;
            }

            if (entity2.hasIndirectPassenger(entity)) {
                return true;
            }
        }

        return false;
    }

    protected static Vec3 getCollisionHorizontalEscapeVector(double vehicleWidth, double passengerWidth, float yRot) {
        double d = (vehicleWidth + passengerWidth + 1.0E-5F) / 2.0;
        float f = -Mth.sin(yRot * (float) (Math.PI / 180.0));
        float g = Mth.cos(yRot * (float) (Math.PI / 180.0));
        float h = Math.max(Math.abs(f), Math.abs(g));
        return new Vec3(f * d / h, 0.0, g * d / h);
    }

    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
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
        double g = Mth.sqrt(d * d + f * f);
        this.xRot = Mth.wrapDegrees((float)(-(Mth.atan2(e, g) * 180.0F / (float)Math.PI)));
        this.yRot = Mth.wrapDegrees((float)(Mth.atan2(f, d) * 180.0F / (float)Math.PI) - 90.0F);
        this.setYHeadRot(this.yRot);
        this.xRotO = this.xRot;
        this.yRotO = this.yRot;
    }

    public boolean updateFluidHeightAndDoFluidPushing(Tag<Fluid> fluidTag, double motionScale) {
        AABB aABB = this.getBoundingBox().deflate(0.001);
        int i = Mth.floor(aABB.minX);
        int j = Mth.ceil(aABB.maxX);
        int k = Mth.floor(aABB.minY);
        int l = Mth.ceil(aABB.maxY);
        int m = Mth.floor(aABB.minZ);
        int n = Mth.ceil(aABB.maxZ);
        if (!this.level.hasChunksAt(i, k, m, j, l, n)) {
            return false;
        }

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

    public double getFluidHeight(Tag<Fluid> fluidTag) {
        return this.fluidHeight.getDouble(fluidTag);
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

    public BlockPos blockPosition() {
        return this.blockPosition;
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

    public final double getX() {
        return this.position.x;
    }

    public double getX(double scale) {
        return this.position.x + this.getBbWidth() * scale;
    }

    public double getRandomX(double scale) {
        return this.getX((2.0 * this.random.nextDouble() - 1.0) * scale);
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
    public void setPosRaw(double x, double y, double z) {
        if (this.position.x != x || this.position.y != y || this.position.z != z) {
            this.position = new Vec3(x, y, z);
            int i = Mth.floor(x);
            int j = Mth.floor(y);
            int k = Mth.floor(z);
            if (i != this.blockPosition.getX() || j != this.blockPosition.getY() || k != this.blockPosition.getZ()) {
                this.blockPosition = new BlockPos(i, j, k);
            }

            this.movedSinceLastChunkCheck = true;
        }
    }

    /**
     * Makes the entity despawn if requirements are reached
     */
    public void checkDespawn() {
    }

    @Environment(EnvType.CLIENT)
    public Vec3 getRopeHoldPosition(float partialTicks) {
        return this.getPosition(partialTicks).add(0.0, this.eyeHeight * 0.7, 0.0);
    }

    @FunctionalInterface
    public interface MoveFunction {
        void accept(Entity entity, double x, double y, double z);
    }
}

