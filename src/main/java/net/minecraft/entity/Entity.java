package net.minecraft.entity;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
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
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.PortalBlock;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.shape.BooleanOp;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.command.argument.AnchorArgument;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.ProtectionEnchantment;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.BlockParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityMoveS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.FluidTags;
import net.minecraft.tag.Tag;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_61669465;
import net.minecraft.unmapped.C_70593968;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.GameRules;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.Nameable;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.explosion.Explosion;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class Entity implements Nameable, CommandSource {
    protected static final Logger LOGGER = LogManager.getLogger();
    private static final AtomicInteger nextNetworkId = new AtomicInteger();
    private static final List<ItemStack> EMPTY_LIST = Collections.emptyList();
    private static final Box INITIAL_SHAPE = new Box(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
    private static double viewDistanceScaling = 1.0;
    private final EntityType<?> type;
    private int networkId = nextNetworkId.incrementAndGet();
    public boolean blocksBuilding;
    private final List<Entity> passengers = Lists.newArrayList();
    protected int boardingCooldown;
    private Entity mount;
    public boolean teleporting;
    public World world;
    public double lastX;
    public double lastY;
    public double lastZ;
    public double x;
    public double y;
    public double z;
    private Vec3d f_56406465 = Vec3d.ZERO;
    public float yaw;
    public float pitch;
    public float lastYaw;
    public float lastPitch;
    private Box shape = INITIAL_SHAPE;
    public boolean onGround;
    public boolean collidingHorizontally;
    public boolean collidingVertically;
    public boolean colliding;
    public boolean damaged;
    protected Vec3d f_74350999 = Vec3d.ZERO;
    public boolean removed;
    public float lastWalkDistance;
    public float walkDistance;
    public float distanceMoved;
    public float fallDistance;
    private float blocksWalkedOn = 1.0F;
    private float distanceBeforeNextFlap = 1.0F;
    public double prevX;
    public double prevY;
    public double prevZ;
    public float stepHeight;
    public boolean noClip;
    public float pushSpeedReduction;
    protected final Random random = new Random();
    public int ticks;
    private int onFireTimer = -this.getImmuneToFireTime();
    protected boolean inWater;
    protected double f_85121000;
    protected boolean submergedInWater;
    protected boolean f_01064147;
    public int invulnerableTimer;
    protected boolean firstTick = true;
    protected final SyncedData syncedData;
    protected static final DataAttribute<Byte> SHARED_FLAGS = SyncedData.registerSerializer(Entity.class, DataSerializers.BYTE);
    private static final DataAttribute<Integer> BREATH = SyncedData.registerSerializer(Entity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Optional<Text>> CUSTOM_NAME = SyncedData.registerSerializer(Entity.class, DataSerializers.OPTIONAL_TEXT_SERIALIZER);
    private static final DataAttribute<Boolean> CUSTOM_NAME_VISIBLE = SyncedData.registerSerializer(Entity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Boolean> SILENT = SyncedData.registerSerializer(Entity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Boolean> NO_GRAVITY = SyncedData.registerSerializer(Entity.class, DataSerializers.BOOLEAN);
    protected static final DataAttribute<C_76709098> f_34878948 = SyncedData.registerSerializer(Entity.class, DataSerializers.f_52804809);
    public boolean inChunk;
    public int chunkX;
    public int chunkY;
    public int chunkZ;
    @Environment(EnvType.CLIENT)
    public long lastKnownX;
    @Environment(EnvType.CLIENT)
    public long lastKnownY;
    @Environment(EnvType.CLIENT)
    public long lastKnownZ;
    public boolean ignoreCameraFrustum;
    public boolean velocityDirty;
    public int portalCooldown;
    protected boolean inPortal;
    protected int portalTime;
    public DimensionType dimension;
    protected BlockPos lastPortalPos;
    protected Vec3d lastPortalOffset;
    protected Direction lastPortalFacing;
    private boolean invulnerable;
    protected UUID uuid = MathHelper.nextUuid(this.random);
    protected String uuidString = this.uuid.toString();
    protected boolean isGlowing;
    private final Set<String> commandTags = Sets.newHashSet();
    private boolean teleported;
    private final double[] pistonMovementDelta = new double[]{0.0, 0.0, 0.0};
    private long f_96684349;
    private C_40419101 f_71099921;
    private float f_79674871;

    public Entity(EntityType<?> entityType, World world) {
        this.type = entityType;
        this.world = world;
        this.f_71099921 = entityType.m_75399695();
        this.setPosition(0.0, 0.0, 0.0);
        if (world != null) {
            this.dimension = world.dimension.getType();
        }

        this.syncedData = new SyncedData(this);
        this.syncedData.register(SHARED_FLAGS, (byte)0);
        this.syncedData.register(BREATH, this.getMaxBreath());
        this.syncedData.register(CUSTOM_NAME_VISIBLE, false);
        this.syncedData.register(CUSTOM_NAME, Optional.empty());
        this.syncedData.register(SILENT, false);
        this.syncedData.register(NO_GRAVITY, false);
        this.syncedData.register(f_34878948, C_76709098.STANDING);
        this.registerSyncedData();
        this.f_79674871 = this.m_42089492(C_76709098.STANDING, this.f_71099921);
    }

    public boolean isSpectator() {
        return false;
    }

    public final void m_98350750() {
        if (this.hasPassengers()) {
            this.yeetPassengers();
        }

        if (this.isRiding()) {
            this.stopRiding();
        }
    }

    @Environment(EnvType.CLIENT)
    public void m_33357175(double d, double e, double f) {
        this.lastKnownX = EntityMoveS2CPacket.m_84703404(d);
        this.lastKnownY = EntityMoveS2CPacket.m_84703404(e);
        this.lastKnownZ = EntityMoveS2CPacket.m_84703404(f);
    }

    public EntityType<?> getType() {
        return this.type;
    }

    public int getNetworkId() {
        return this.networkId;
    }

    public void setNetworkId(int i) {
        this.networkId = i;
    }

    public Set<String> getCommandTags() {
        return this.commandTags;
    }

    public boolean addCommandTag(String string) {
        return this.commandTags.size() >= 1024 ? false : this.commandTags.add(string);
    }

    public boolean removeScoreboardTag(String string) {
        return this.commandTags.remove(string);
    }

    public void discard() {
        this.remove();
    }

    protected abstract void registerSyncedData();

    public SyncedData getSyncedData() {
        return this.syncedData;
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof Entity ? ((Entity)object).networkId == this.networkId : false;
    }

    @Override
    public int hashCode() {
        return this.networkId;
    }

    public void remove() {
        this.removed = true;
    }

    @Environment(EnvType.CLIENT)
    protected void resetPos() {
        if (this.world != null) {
            while (this.y > 0.0 && this.y < 256.0) {
                this.setPosition(this.x, this.y, this.z);
                if (this.world.m_96742420(this)) {
                    break;
                }

                this.y++;
            }

            this.m_28162558(Vec3d.ZERO);
            this.pitch = 0.0F;
        }
    }

    protected void m_59065105(C_76709098 c_76709098) {
        this.syncedData.set(f_34878948, c_76709098);
    }

    public C_76709098 m_87790814() {
        return this.syncedData.get(f_34878948);
    }

    protected void setRotation(float f, float g) {
        this.yaw = f % 360.0F;
        this.pitch = g % 360.0F;
    }

    public void setPosition(double d, double e, double f) {
        this.x = d;
        this.y = e;
        this.z = f;
        float g = this.f_71099921.f_94317505 / 2.0F;
        float h = this.f_71099921.f_84971353;
        this.setShape(new Box(d - g, e, f - g, d + g, e + h, f + g));
    }

    @Environment(EnvType.CLIENT)
    public void updateLocalPlayerCamera(double d, double e) {
        double f = e * 0.15;
        double g = d * 0.15;
        this.pitch = (float)(this.pitch + f);
        this.yaw = (float)(this.yaw + g);
        this.pitch = MathHelper.clamp(this.pitch, -90.0F, 90.0F);
        this.lastPitch = (float)(this.lastPitch + f);
        this.lastYaw = (float)(this.lastYaw + g);
        this.lastPitch = MathHelper.clamp(this.lastPitch, -90.0F, 90.0F);
        if (this.mount != null) {
            this.mount.onPassengerLookAround(this);
        }
    }

    public void tick() {
        if (!this.world.isClient) {
            this.setFlag(6, this.isGlowing());
        }

        this.baseTick();
    }

    public void baseTick() {
        this.world.m_29372137().push("entityBaseTick");
        if (this.isRiding() && this.getMount().removed) {
            this.stopRiding();
        }

        if (this.boardingCooldown > 0) {
            this.boardingCooldown--;
        }

        this.lastWalkDistance = this.walkDistance;
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.lastPitch = this.pitch;
        this.lastYaw = this.yaw;
        this.m_07400438();
        this.tickSprintingEffect();
        this.m_03231680();
        if (this.world.isClient) {
            this.extinguish();
        } else if (this.onFireTimer > 0) {
            if (this.isImmuneToFire()) {
                this.onFireTimer -= 4;
                if (this.onFireTimer < 0) {
                    this.extinguish();
                }
            } else {
                if (this.onFireTimer % 20 == 0) {
                    this.takeDamage(DamageSource.ON_FIRE, 1.0F);
                }

                this.onFireTimer--;
            }
        }

        if (this.isInLava()) {
            this.takeLavaDamage();
            this.fallDistance *= 0.5F;
        }

        if (this.y < -64.0) {
            this.voidTick();
        }

        if (!this.world.isClient) {
            this.setFlag(0, this.onFireTimer > 0);
        }

        this.firstTick = false;
        this.world.m_29372137().pop();
    }

    protected void tickPortalCooldown() {
        if (this.portalCooldown > 0) {
            this.portalCooldown--;
        }
    }

    public int getMaxNetherPortalTime() {
        return 1;
    }

    protected void takeLavaDamage() {
        if (!this.isImmuneToFire()) {
            this.setOnFireFor(15);
            this.takeDamage(DamageSource.LAVA, 4.0F);
        }
    }

    public void setOnFireFor(int i) {
        int j = i * 20;
        if (this instanceof LivingEntity) {
            j = ProtectionEnchantment.modifyOnFireTimer((LivingEntity)this, j);
        }

        if (this.onFireTimer < j) {
            this.onFireTimer = j;
        }
    }

    public void m_46492249(int i) {
        this.onFireTimer = i;
    }

    public int m_21897470() {
        return this.onFireTimer;
    }

    public void extinguish() {
        this.onFireTimer = 0;
    }

    protected void voidTick() {
        this.remove();
    }

    public boolean canMove(double d, double e, double f) {
        return this.doesNotCollide(this.getShape().moved(d, e, f));
    }

    private boolean doesNotCollide(Box box) {
        return this.world.hasNoCollisions(this, box) && !this.world.containsFluid(box);
    }

    public void move(MoverType moverType, Vec3d vec3d) {
        if (this.noClip) {
            this.setShape(this.getShape().move(vec3d));
            this.setPositionFromShape();
        } else {
            if (moverType == MoverType.PISTON) {
                vec3d = this.m_19881916(vec3d);
                if (vec3d.equals(Vec3d.ZERO)) {
                    return;
                }
            }

            this.world.m_29372137().push("move");
            if (this.f_74350999.squaredDistanceToOrigin() > 1.0E-7) {
                vec3d = vec3d.m_24245547(this.f_74350999);
                this.f_74350999 = Vec3d.ZERO;
                this.m_28162558(Vec3d.ZERO);
            }

            vec3d = this.m_91740517(vec3d, moverType);
            Vec3d vec3d2 = this.m_72373519(vec3d);
            if (vec3d2.squaredDistanceToOrigin() > 1.0E-7) {
                this.setShape(this.getShape().move(vec3d2));
                this.setPositionFromShape();
            }

            this.world.m_29372137().pop();
            this.world.m_29372137().push("rest");
            this.collidingHorizontally = !MathHelper.m_68886716(vec3d.x, vec3d2.x) || !MathHelper.m_68886716(vec3d.z, vec3d2.z);
            this.collidingVertically = vec3d.y != vec3d2.y;
            this.onGround = this.collidingVertically && vec3d.y < 0.0;
            this.colliding = this.collidingHorizontally || this.collidingVertically;
            int i = MathHelper.floor(this.x);
            int j = MathHelper.floor(this.y - 0.2F);
            int k = MathHelper.floor(this.z);
            BlockPos blockPos = new BlockPos(i, j, k);
            BlockState blockState = this.world.getBlockState(blockPos);
            if (blockState.isAir()) {
                BlockPos blockPos2 = blockPos.down();
                BlockState blockState2 = this.world.getBlockState(blockPos2);
                Block block = blockState2.getBlock();
                if (block.is(BlockTags.FENCES) || block.is(BlockTags.WALLS) || block instanceof FenceGateBlock) {
                    blockState = blockState2;
                    blockPos = blockPos2;
                }
            }

            this.checkFallDamage(vec3d2.y, this.onGround, blockState, blockPos);
            Vec3d vec3d3 = this.m_94091929();
            if (vec3d.x != vec3d2.x) {
                this.m_32166403(0.0, vec3d3.y, vec3d3.z);
            }

            if (vec3d.z != vec3d2.z) {
                this.m_32166403(vec3d3.x, vec3d3.y, 0.0);
            }

            Block block2 = blockState.getBlock();
            if (vec3d.y != vec3d2.y) {
                block2.beforeCollision(this.world, this);
            }

            if (this.makesSteps() && (!this.onGround || !this.isSneaking() || !(this instanceof PlayerEntity)) && !this.isRiding()) {
                double d = vec3d2.x;
                double e = vec3d2.y;
                double f = vec3d2.z;
                if (block2 != Blocks.LADDER && block2 != Blocks.SCAFFOLDING) {
                    e = 0.0;
                }

                if (this.onGround) {
                    block2.onSteppedOn(this.world, blockPos, this);
                }

                this.walkDistance = (float)(this.walkDistance + MathHelper.sqrt(m_23572928(vec3d2)) * 0.6);
                this.distanceMoved = (float)(this.distanceMoved + MathHelper.sqrt(d * d + e * e + f * f) * 0.6);
                if (this.distanceMoved > this.blocksWalkedOn && !blockState.isAir()) {
                    this.blocksWalkedOn = this.calculateNextStepSoundDistance();
                    if (this.isInWater()) {
                        Entity entity = this.hasPassengers() && this.getControllingPassenger() != null ? this.getControllingPassenger() : this;
                        float g = entity == this ? 0.35F : 0.4F;
                        Vec3d vec3d4 = entity.m_94091929();
                        float h = MathHelper.sqrt(vec3d4.x * vec3d4.x * 0.2F + vec3d4.y * vec3d4.y + vec3d4.z * vec3d4.z * 0.2F) * g;
                        if (h > 1.0F) {
                            h = 1.0F;
                        }

                        this.playSwimSound(h);
                    } else {
                        this.playStepSound(blockPos, blockState);
                    }
                } else if (this.distanceMoved > this.distanceBeforeNextFlap && this.makesFlapSounds() && blockState.isAir()) {
                    this.distanceBeforeNextFlap = this.playFlapSound(this.distanceMoved);
                }
            }

            try {
                this.f_01064147 = false;
                this.checkBlockCollisions();
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Checking entity block collision");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being checked for collision");
                this.populateCrashReport(crashReportCategory);
                throw new CrashException(crashReport);
            }

            boolean bl = this.isWetOrInBubbleColumn();
            if (this.world.containsFireSource(this.getShape().contract(0.001))) {
                if (!bl) {
                    this.onFireTimer++;
                    if (this.onFireTimer == 0) {
                        this.setOnFireFor(8);
                    }
                }

                this.takeFireDamage(1);
            } else if (this.onFireTimer <= 0) {
                this.onFireTimer = -this.getImmuneToFireTime();
            }

            if (bl && this.isOnFire()) {
                this.playSound(SoundEvents.ENTITY_GENERIC_EXTINGUISH_FIRE, 0.7F, 1.6F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                this.onFireTimer = -this.getImmuneToFireTime();
            }

            this.world.m_29372137().pop();
        }
    }

    protected Vec3d m_91740517(Vec3d vec3d, MoverType moverType) {
        if (this instanceof PlayerEntity && (moverType == MoverType.SELF || moverType == MoverType.PLAYER) && this.onGround && this.isSneaking()) {
            double d = vec3d.x;
            double e = vec3d.z;
            double f = 0.05;

            while (d != 0.0 && this.world.hasNoCollisions(this, this.getShape().moved(d, -this.stepHeight, 0.0))) {
                if (d < 0.05 && d >= -0.05) {
                    d = 0.0;
                } else if (d > 0.0) {
                    d -= 0.05;
                } else {
                    d += 0.05;
                }
            }

            while (e != 0.0 && this.world.hasNoCollisions(this, this.getShape().moved(0.0, -this.stepHeight, e))) {
                if (e < 0.05 && e >= -0.05) {
                    e = 0.0;
                } else if (e > 0.0) {
                    e -= 0.05;
                } else {
                    e += 0.05;
                }
            }

            while (d != 0.0 && e != 0.0 && this.world.hasNoCollisions(this, this.getShape().moved(d, -this.stepHeight, e))) {
                if (d < 0.05 && d >= -0.05) {
                    d = 0.0;
                } else if (d > 0.0) {
                    d -= 0.05;
                } else {
                    d += 0.05;
                }

                if (e < 0.05 && e >= -0.05) {
                    e = 0.0;
                } else if (e > 0.0) {
                    e -= 0.05;
                } else {
                    e += 0.05;
                }
            }

            vec3d = new Vec3d(d, vec3d.y, e);
        }

        return vec3d;
    }

    protected Vec3d m_19881916(Vec3d vec3d) {
        if (vec3d.squaredDistanceToOrigin() <= 1.0E-7) {
            return vec3d;
        }

        long l = this.world.getTime();
        if (l != this.f_96684349) {
            Arrays.fill(this.pistonMovementDelta, 0.0);
            this.f_96684349 = l;
        }

        if (vec3d.x != 0.0) {
            double d = this.m_94421288(Direction.Axis.X, vec3d.x);
            return Math.abs(d) <= 1.0E-5F ? Vec3d.ZERO : new Vec3d(d, 0.0, 0.0);
        } else if (vec3d.y != 0.0) {
            double e = this.m_94421288(Direction.Axis.Y, vec3d.y);
            return Math.abs(e) <= 1.0E-5F ? Vec3d.ZERO : new Vec3d(0.0, e, 0.0);
        } else if (vec3d.z != 0.0) {
            double f = this.m_94421288(Direction.Axis.Z, vec3d.z);
            return Math.abs(f) <= 1.0E-5F ? Vec3d.ZERO : new Vec3d(0.0, 0.0, f);
        } else {
            return Vec3d.ZERO;
        }
    }

    private double m_94421288(Direction.Axis axis, double d) {
        int i = axis.ordinal();
        double e = MathHelper.clamp(d + this.pistonMovementDelta[i], -0.51, 0.51);
        d = e - this.pistonMovementDelta[i];
        this.pistonMovementDelta[i] = e;
        return d;
    }

    private Vec3d m_72373519(Vec3d vec3d) {
        Box box = this.getShape();
        C_76113457 c_76113457 = C_76113457.m_90894710(this);
        VoxelShape voxelShape = this.world.getWorldBorder().m_91823398();
        Stream<VoxelShape> stream = VoxelShapes.overlap(voxelShape, VoxelShapes.block(box.contract(1.0E-7)), BooleanOp.AND)
            ? Stream.empty()
            : Stream.of(voxelShape);
        Stream<VoxelShape> stream2 = this.world.m_73815603(this, box.m_78709828(vec3d), ImmutableSet.of());
        C_70593968<VoxelShape> c_70593968 = new C_70593968<>(Stream.concat(stream2, stream));
        Vec3d vec3d2 = vec3d.squaredDistanceToOrigin() == 0.0 ? vec3d : m_64271959(this, vec3d, box, this.world, c_76113457, c_70593968);
        boolean bl = vec3d.x != vec3d2.x;
        boolean bl2 = vec3d.y != vec3d2.y;
        boolean bl3 = vec3d.z != vec3d2.z;
        boolean bl4 = this.onGround || bl2 && vec3d.y < 0.0;
        if (this.stepHeight > 0.0F && bl4 && (bl || bl3)) {
            Vec3d vec3d3 = m_64271959(this, new Vec3d(vec3d.x, this.stepHeight, vec3d.z), box, this.world, c_76113457, c_70593968);
            Vec3d vec3d4 = m_64271959(this, new Vec3d(0.0, this.stepHeight, 0.0), box.expanded(vec3d.x, 0.0, vec3d.z), this.world, c_76113457, c_70593968);
            if (vec3d4.y < this.stepHeight) {
                Vec3d vec3d5 = m_64271959(this, new Vec3d(vec3d.x, 0.0, vec3d.z), box.move(vec3d4), this.world, c_76113457, c_70593968).add(vec3d4);
                if (m_23572928(vec3d5) > m_23572928(vec3d3)) {
                    vec3d3 = vec3d5;
                }
            }

            if (m_23572928(vec3d3) > m_23572928(vec3d2)) {
                return vec3d3.add(m_64271959(this, new Vec3d(0.0, -vec3d3.y + vec3d.y, 0.0), box.move(vec3d3), this.world, c_76113457, c_70593968));
            }
        }

        return vec3d2;
    }

    public static double m_23572928(Vec3d vec3d) {
        return vec3d.x * vec3d.x + vec3d.z * vec3d.z;
    }

    public static Vec3d m_64271959(@Nullable Entity entity, Vec3d vec3d, Box box, World world, C_76113457 c_76113457, C_70593968<VoxelShape> c_70593968) {
        boolean bl = vec3d.x == 0.0;
        boolean bl2 = vec3d.y == 0.0;
        boolean bl3 = vec3d.z == 0.0;
        if ((!bl || !bl2) && (!bl || !bl3) && (!bl2 || !bl3)) {
            C_70593968<VoxelShape> c_705939682 = new C_70593968<>(Stream.concat(c_70593968.m_11038035(), world.m_89603854(entity, box.m_78709828(vec3d))));
            return m_79801352(vec3d, box, c_705939682);
        } else {
            return m_73670363(vec3d, box, world, c_76113457, c_70593968);
        }
    }

    public static Vec3d m_79801352(Vec3d vec3d, Box box, C_70593968<VoxelShape> c_70593968) {
        double d = vec3d.x;
        double e = vec3d.y;
        double f = vec3d.z;
        if (e != 0.0) {
            e = VoxelShapes.calculateMaxOffset(Direction.Axis.Y, box, c_70593968.m_11038035(), e);
            if (e != 0.0) {
                box = box.moved(0.0, e, 0.0);
            }
        }

        boolean bl = Math.abs(d) < Math.abs(f);
        if (bl && f != 0.0) {
            f = VoxelShapes.calculateMaxOffset(Direction.Axis.Z, box, c_70593968.m_11038035(), f);
            if (f != 0.0) {
                box = box.moved(0.0, 0.0, f);
            }
        }

        if (d != 0.0) {
            d = VoxelShapes.calculateMaxOffset(Direction.Axis.X, box, c_70593968.m_11038035(), d);
            if (!bl && d != 0.0) {
                box = box.moved(d, 0.0, 0.0);
            }
        }

        if (!bl && f != 0.0) {
            f = VoxelShapes.calculateMaxOffset(Direction.Axis.Z, box, c_70593968.m_11038035(), f);
        }

        return new Vec3d(d, e, f);
    }

    public static Vec3d m_73670363(Vec3d vec3d, Box box, WorldView worldView, C_76113457 c_76113457, C_70593968<VoxelShape> c_70593968) {
        double d = vec3d.x;
        double e = vec3d.y;
        double f = vec3d.z;
        if (e != 0.0) {
            e = VoxelShapes.m_10425781(Direction.Axis.Y, box, worldView, e, c_76113457, c_70593968.m_11038035());
            if (e != 0.0) {
                box = box.moved(0.0, e, 0.0);
            }
        }

        boolean bl = Math.abs(d) < Math.abs(f);
        if (bl && f != 0.0) {
            f = VoxelShapes.m_10425781(Direction.Axis.Z, box, worldView, f, c_76113457, c_70593968.m_11038035());
            if (f != 0.0) {
                box = box.moved(0.0, 0.0, f);
            }
        }

        if (d != 0.0) {
            d = VoxelShapes.m_10425781(Direction.Axis.X, box, worldView, d, c_76113457, c_70593968.m_11038035());
            if (!bl && d != 0.0) {
                box = box.moved(d, 0.0, 0.0);
            }
        }

        if (!bl && f != 0.0) {
            f = VoxelShapes.m_10425781(Direction.Axis.Z, box, worldView, f, c_76113457, c_70593968.m_11038035());
        }

        return new Vec3d(d, e, f);
    }

    protected float calculateNextStepSoundDistance() {
        return (int)this.distanceMoved + 1;
    }

    public void setPositionFromShape() {
        Box box = this.getShape();
        this.x = (box.minX + box.maxX) / 2.0;
        this.y = box.minY;
        this.z = (box.minZ + box.maxZ) / 2.0;
    }

    protected SoundEvent getSwimSound() {
        return SoundEvents.ENTITY_GENERIC_SWIM;
    }

    protected SoundEvent getSplashSound() {
        return SoundEvents.ENTITY_GENERIC_SPLASH;
    }

    protected SoundEvent getHighSpeedSplashSound() {
        return SoundEvents.ENTITY_GENERIC_SPLASH;
    }

    protected void checkBlockCollisions() {
        Box box = this.getShape();

        try (
            BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.of(box.minX + 0.001, box.minY + 0.001, box.minZ + 0.001);
            BlockPos.PooledMutable pooledMutable2 = BlockPos.PooledMutable.of(box.maxX - 0.001, box.maxY - 0.001, box.maxZ - 0.001);
            BlockPos.PooledMutable pooledMutable3 = BlockPos.PooledMutable.origin();
        ) {
            if (this.world.isAreaLoaded(pooledMutable, pooledMutable2)) {
                for (int i = pooledMutable.getX(); i <= pooledMutable2.getX(); i++) {
                    for (int j = pooledMutable.getY(); j <= pooledMutable2.getY(); j++) {
                        for (int k = pooledMutable.getZ(); k <= pooledMutable2.getZ(); k++) {
                            pooledMutable3.set(i, j, k);
                            BlockState blockState = this.world.getBlockState(pooledMutable3);

                            try {
                                blockState.onEntityCollision(this.world, pooledMutable3, this);
                                this.onBlockCollision(blockState);
                            } catch (Throwable throwable) {
                                CrashReport crashReport = CrashReport.of(throwable, "Colliding entity with block");
                                CrashReportCategory crashReportCategory = crashReport.addCategory("Block being collided with");
                                CrashReportCategory.addBlockDetails(crashReportCategory, pooledMutable3, blockState);
                                throw new CrashException(crashReport);
                            }
                        }
                    }
                }
            }
        }
    }

    protected void onBlockCollision(BlockState blockState) {
    }

    protected void playStepSound(BlockPos blockPos, BlockState blockState) {
        if (!blockState.getMaterial().isLiquid()) {
            BlockState blockState2 = this.world.getBlockState(blockPos.up());
            BlockSounds blockSounds = blockState2.getBlock() == Blocks.SNOW_LAYER ? blockState2.m_40112543() : blockState.m_40112543();
            this.playSound(blockSounds.getStepping(), blockSounds.getVolume() * 0.15F, blockSounds.getPitch());
        }
    }

    protected void playSwimSound(float f) {
        this.playSound(this.getSwimSound(), f, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
    }

    protected float playFlapSound(float f) {
        return 0.0F;
    }

    protected boolean makesFlapSounds() {
        return false;
    }

    public void playSound(SoundEvent soundEvent, float f, float g) {
        if (!this.isSilent()) {
            this.world.playSound(null, this.x, this.y, this.z, soundEvent, this.getSoundCategory(), f, g);
        }
    }

    public boolean isSilent() {
        return this.syncedData.get(SILENT);
    }

    public void setSilent(boolean bl) {
        this.syncedData.set(SILENT, bl);
    }

    public boolean isNoGravity() {
        return this.syncedData.get(NO_GRAVITY);
    }

    public void setNoGravity(boolean bl) {
        this.syncedData.set(NO_GRAVITY, bl);
    }

    protected boolean makesSteps() {
        return true;
    }

    protected void checkFallDamage(double d, boolean bl, BlockState blockState, BlockPos blockPos) {
        if (bl) {
            if (this.fallDistance > 0.0F) {
                blockState.getBlock().onFallenOn(this.world, blockPos, this, this.fallDistance);
            }

            this.fallDistance = 0.0F;
        } else if (d < 0.0) {
            this.fallDistance = (float)(this.fallDistance - d);
        }
    }

    @Nullable
    public Box getCollisionShape() {
        return null;
    }

    protected void takeFireDamage(int i) {
        if (!this.isImmuneToFire()) {
            this.takeDamage(DamageSource.FIRE, i);
        }
    }

    public final boolean isImmuneToFire() {
        return this.getType().m_03533563();
    }

    public void takeFallDamage(float f, float g) {
        if (this.hasPassengers()) {
            for (Entity entity : this.getPassengers()) {
                entity.takeFallDamage(f, g);
            }
        }
    }

    public boolean isInWater() {
        return this.inWater;
    }

    private boolean isInWaterOrRain() {
        try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.of(this)) {
            return this.world.isRaining(pooledMutable) || this.world.isRaining(pooledMutable.set(this.x, this.y + this.f_71099921.f_84971353, this.z));
        }
    }

    private boolean isInsideBubbleColumn() {
        return this.world.getBlockState(new BlockPos(this)).getBlock() == Blocks.BUBBLE_COLUMN;
    }

    public boolean isTouchingWaterOrRain() {
        return this.isInWater() || this.isInWaterOrRain();
    }

    public boolean isWetOrInBubbleColumn() {
        return this.isInWater() || this.isInWaterOrRain() || this.isInsideBubbleColumn();
    }

    public boolean isInWaterOrInBubbleColumn() {
        return this.isInWater() || this.isInsideBubbleColumn();
    }

    public boolean isSubmergedInWater() {
        return this.submergedInWater && this.isInWater();
    }

    private void m_03231680() {
        this.checkWaterState();
        this.m_61708540();
        this.updateSwimming();
    }

    public void updateSwimming() {
        if (this.isSwimming()) {
            this.setSwimming(this.isSprinting() && this.isInWater() && !this.isRiding());
        } else {
            this.setSwimming(this.isSprinting() && this.isSubmergedInWater() && !this.isRiding());
        }
    }

    public boolean checkWaterState() {
        if (this.getMount() instanceof BoatEntity) {
            this.inWater = false;
        } else if (this.m_69693160(FluidTags.WATER)) {
            if (!this.inWater && !this.firstTick) {
                this.doSplashEffect();
            }

            this.fallDistance = 0.0F;
            this.inWater = true;
            this.extinguish();
        } else {
            this.inWater = false;
        }

        return this.inWater;
    }

    private void m_61708540() {
        this.submergedInWater = this.m_69330161(FluidTags.WATER, true);
    }

    protected void doSplashEffect() {
        Entity entity = this.hasPassengers() && this.getControllingPassenger() != null ? this.getControllingPassenger() : this;
        float f = entity == this ? 0.2F : 0.9F;
        Vec3d vec3d = entity.m_94091929();
        float g = MathHelper.sqrt(vec3d.x * vec3d.x * 0.2F + vec3d.y * vec3d.y + vec3d.z * vec3d.z * 0.2F) * f;
        if (g > 1.0F) {
            g = 1.0F;
        }

        if (g < 0.25) {
            this.playSound(this.getSplashSound(), g, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
        } else {
            this.playSound(this.getHighSpeedSplashSound(), g, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
        }

        float h = MathHelper.floor(this.getShape().minY);

        for (int i = 0; i < 1.0F + this.f_71099921.f_94317505 * 20.0F; i++) {
            float j = (this.random.nextFloat() * 2.0F - 1.0F) * this.f_71099921.f_94317505;
            float k = (this.random.nextFloat() * 2.0F - 1.0F) * this.f_71099921.f_94317505;
            this.world.addParticle(ParticleTypes.BUBBLE, this.x + j, h + 1.0F, this.z + k, vec3d.x, vec3d.y - this.random.nextFloat() * 0.2F, vec3d.z);
        }

        for (int l = 0; l < 1.0F + this.f_71099921.f_94317505 * 20.0F; l++) {
            float m = (this.random.nextFloat() * 2.0F - 1.0F) * this.f_71099921.f_94317505;
            float n = (this.random.nextFloat() * 2.0F - 1.0F) * this.f_71099921.f_94317505;
            this.world.addParticle(ParticleTypes.SPLASH, this.x + m, h + 1.0F, this.z + n, vec3d.x, vec3d.y, vec3d.z);
        }
    }

    public void tickSprintingEffect() {
        if (this.isSprinting() && !this.isInWater()) {
            this.doSprintingEffect();
        }
    }

    protected void doSprintingEffect() {
        int i = MathHelper.floor(this.x);
        int j = MathHelper.floor(this.y - 0.2F);
        int k = MathHelper.floor(this.z);
        BlockPos blockPos = new BlockPos(i, j, k);
        BlockState blockState = this.world.getBlockState(blockPos);
        if (blockState.getRenderType() != RenderType.INVISIBLE) {
            Vec3d vec3d = this.m_94091929();
            this.world
                .addParticle(
                    new BlockParticleOptions(ParticleTypes.BLOCK, blockState),
                    this.x + (this.random.nextFloat() - 0.5) * this.f_71099921.f_94317505,
                    this.y + 0.1,
                    this.z + (this.random.nextFloat() - 0.5) * this.f_71099921.f_94317505,
                    vec3d.x * -4.0,
                    1.5,
                    vec3d.z * -4.0
                );
        }
    }

    public boolean isSubmergedIn(Tag<Fluid> tag) {
        return this.m_69330161(tag, false);
    }

    public boolean m_69330161(Tag<Fluid> tag, boolean bl) {
        if (this.getMount() instanceof BoatEntity) {
            return false;
        }

        double d = this.y + this.getEyeHeight();
        BlockPos blockPos = new BlockPos(this.x, d, this.z);
        if (bl && !this.world.isChunkLoaded(blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
            return false;
        }

        FluidState fluidState = this.world.getFluidState(blockPos);
        return fluidState.is(tag) && d < blockPos.getY() + (fluidState.getHeight(this.world, blockPos) + 0.11111111F);
    }

    public void m_43101496() {
        this.f_01064147 = true;
    }

    public boolean isInLava() {
        return this.f_01064147;
    }

    public void updateVelocity(float f, Vec3d vec3d) {
        Vec3d vec3d2 = m_51093791(vec3d, f, this.yaw);
        this.m_28162558(this.m_94091929().add(vec3d2));
    }

    protected static Vec3d m_51093791(Vec3d vec3d, float f, float g) {
        double d = vec3d.squaredDistanceToOrigin();
        if (d < 1.0E-7) {
            return Vec3d.ZERO;
        }

        Vec3d vec3d2 = (d > 1.0 ? vec3d.normalize() : vec3d).scale(f);
        float h = MathHelper.sin(g * (float) (Math.PI / 180.0));
        float i = MathHelper.cos(g * (float) (Math.PI / 180.0));
        return new Vec3d(vec3d2.x * i - vec3d2.z * h, vec3d2.y, vec3d2.z * i + vec3d2.x * h);
    }

    public float getBrightness() {
        BlockPos.Mutable mutable = new BlockPos.Mutable(this.x, 0.0, this.z);
        if (this.world.isChunkLoaded(mutable)) {
            mutable.setY(MathHelper.floor(this.y + this.getEyeHeight()));
            return this.world.getBrightness(mutable);
        } else {
            return 0.0F;
        }
    }

    @Environment(EnvType.CLIENT)
    public int getLightLevel() {
        BlockPos blockPos = new BlockPos(this.x, this.y + this.getEyeHeight(), this.z);
        return this.world.isChunkLoaded(blockPos) ? this.world.getLightColor(blockPos, 0) : 0;
    }

    public void setWorld(World world) {
        this.world = world;
    }

    public void updatePositionAndAngles(double d, double e, double f, float g, float h) {
        this.x = MathHelper.clamp(d, -3.0E7, 3.0E7);
        this.y = e;
        this.z = MathHelper.clamp(f, -3.0E7, 3.0E7);
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        h = MathHelper.clamp(h, -90.0F, 90.0F);
        this.yaw = g;
        this.pitch = h;
        this.lastYaw = this.yaw;
        this.lastPitch = this.pitch;
        double i = this.lastYaw - g;
        if (i < -180.0) {
            this.lastYaw += 360.0F;
        }

        if (i >= 180.0) {
            this.lastYaw -= 360.0F;
        }

        this.setPosition(this.x, this.y, this.z);
        this.setRotation(g, h);
    }

    public void refreshPositionAndAngles(BlockPos blockPos, float f, float g) {
        this.setPositionAndAngles(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5, f, g);
    }

    public void setPositionAndAngles(double d, double e, double f, float g, float h) {
        this.x = d;
        this.y = e;
        this.z = f;
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        this.yaw = g;
        this.pitch = h;
        this.setPosition(this.x, this.y, this.z);
    }

    public float distanceTo(Entity entity) {
        float f = (float)(this.x - entity.x);
        float g = (float)(this.y - entity.y);
        float h = (float)(this.z - entity.z);
        return MathHelper.sqrt(f * f + g * g + h * h);
    }

    public double squaredDistanceTo(double d, double e, double f) {
        double g = this.x - d;
        double h = this.y - e;
        double i = this.z - f;
        return g * g + h * h + i * i;
    }

    public double squaredDistanceTo(Entity entity) {
        return this.squaredDistanceTo(entity.m_91583273());
    }

    public double squaredDistanceTo(Vec3d vec3d) {
        double d = this.x - vec3d.x;
        double e = this.y - vec3d.y;
        double f = this.z - vec3d.z;
        return d * d + e * e + f * f;
    }

    public void onPlayerCollision(PlayerEntity playerEntity) {
    }

    public void push(Entity entity) {
        if (!this.hasSameVehicle(entity)) {
            if (!entity.noClip && !this.noClip) {
                double d = entity.x - this.x;
                double e = entity.z - this.z;
                double f = MathHelper.absMax(d, e);
                if (f >= 0.01F) {
                    f = MathHelper.sqrt(f);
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
                    d *= 1.0F - this.pushSpeedReduction;
                    e *= 1.0F - this.pushSpeedReduction;
                    if (!this.hasPassengers()) {
                        this.addVelocity(-d, 0.0, -e);
                    }

                    if (!entity.hasPassengers()) {
                        entity.addVelocity(d, 0.0, e);
                    }
                }
            }
        }
    }

    public void addVelocity(double d, double e, double f) {
        this.m_28162558(this.m_94091929().add(d, e, f));
        this.velocityDirty = true;
    }

    protected void markDamaged() {
        this.damaged = true;
    }

    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        this.markDamaged();
        return false;
    }

    public final Vec3d getRotationVec(float f) {
        return this.getRotationVector(this.getPitch(f), this.getYaw(f));
    }

    public float getPitch(float f) {
        return f == 1.0F ? this.pitch : MathHelper.m_59757993(f, this.lastPitch, this.pitch);
    }

    public float getYaw(float f) {
        return f == 1.0F ? this.yaw : MathHelper.m_59757993(f, this.lastYaw, this.yaw);
    }

    protected final Vec3d getRotationVector(float f, float g) {
        float h = f * (float) (Math.PI / 180.0);
        float i = -g * (float) (Math.PI / 180.0);
        float j = MathHelper.cos(i);
        float k = MathHelper.sin(i);
        float l = MathHelper.cos(h);
        float m = MathHelper.sin(h);
        return new Vec3d(k * l, -m, j * l);
    }

    public final Vec3d m_83872954(float f) {
        return this.m_36712981(this.getPitch(f), this.getYaw(f));
    }

    protected final Vec3d m_36712981(float f, float g) {
        return this.getRotationVector(f - 90.0F, g);
    }

    public Vec3d getEyePosition(float f) {
        if (f == 1.0F) {
            return new Vec3d(this.x, this.y + this.getEyeHeight(), this.z);
        }

        double d = MathHelper.m_23874002(f, this.lastX, this.x);
        double e = MathHelper.m_23874002(f, this.lastY, this.y) + this.getEyeHeight();
        double g = MathHelper.m_23874002(f, this.lastZ, this.z);
        return new Vec3d(d, e, g);
    }

    @Environment(EnvType.CLIENT)
    public HitResult rayTrace(double d, float f, boolean bl) {
        Vec3d vec3d = this.getEyePosition(f);
        Vec3d vec3d2 = this.getRotationVec(f);
        Vec3d vec3d3 = vec3d.add(vec3d2.x * d, vec3d2.y * d, vec3d2.z * d);
        return this.world
            .m_67280428(new C_17247191(vec3d, vec3d3, C_17247191.C_72602206.OUTLINE, bl ? C_17247191.C_33598565.ANY : C_17247191.C_33598565.NONE, this));
    }

    public boolean hasCollision() {
        return false;
    }

    public boolean isPushable() {
        return false;
    }

    public void takeKillScore(Entity entity, int i, DamageSource damageSource) {
        if (entity instanceof ServerPlayerEntity) {
            CriterionTriggers.ENTITY_KILLED_PLAYER.run((ServerPlayerEntity)entity, this, damageSource);
        }
    }

    public boolean writeNbt(NbtCompound nbtCompound) {
        String string = this.getTypeId();
        if (!this.removed && string != null) {
            nbtCompound.putString("id", string);
            this.writeNbtWithoutId(nbtCompound);
            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldRender(double d, double e, double f) {
        double g = this.x - d;
        double h = this.y - e;
        double i = this.z - f;
        double j = g * g + h * h + i * i;
        return this.shouldRender(j);
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldRender(double d) {
        double e = this.getShape().getAverageSideLength();
        if (Double.isNaN(e)) {
            e = 1.0;
        }

        e *= 64.0 * viewDistanceScaling;
        return d < e * e;
    }

    public boolean writeNbtIfNotMount(NbtCompound nbtCompound) {
        return this.isRiding() ? false : this.writeNbt(nbtCompound);
    }

    public NbtCompound writeNbtWithoutId(NbtCompound nbtCompound) {
        try {
            nbtCompound.put("Pos", this.toNbtList(this.x, this.y, this.z));
            Vec3d vec3d = this.m_94091929();
            nbtCompound.put("Motion", this.toNbtList(vec3d.x, vec3d.y, vec3d.z));
            nbtCompound.put("Rotation", this.toNbtList(this.yaw, this.pitch));
            nbtCompound.putFloat("FallDistance", this.fallDistance);
            nbtCompound.putShort("Fire", (short)this.onFireTimer);
            nbtCompound.putShort("Air", (short)this.getBreath());
            nbtCompound.putBoolean("OnGround", this.onGround);
            nbtCompound.putInt("Dimension", this.dimension.getId());
            nbtCompound.putBoolean("Invulnerable", this.invulnerable);
            nbtCompound.putInt("PortalCooldown", this.portalCooldown);
            nbtCompound.putUuid("UUID", this.getUuid());
            Text text = this.getCustomName();
            if (text != null) {
                nbtCompound.putString("CustomName", Text.Serializer.toJson(text));
            }

            if (this.isCustomNameVisible()) {
                nbtCompound.putBoolean("CustomNameVisible", this.isCustomNameVisible());
            }

            if (this.isSilent()) {
                nbtCompound.putBoolean("Silent", this.isSilent());
            }

            if (this.isNoGravity()) {
                nbtCompound.putBoolean("NoGravity", this.isNoGravity());
            }

            if (this.isGlowing) {
                nbtCompound.putBoolean("Glowing", this.isGlowing);
            }

            if (!this.commandTags.isEmpty()) {
                NbtList nbtList = new NbtList();

                for (String string : this.commandTags) {
                    nbtList.add(new NbtString(string));
                }

                nbtCompound.put("Tags", nbtList);
            }

            this.writeCustomNbt(nbtCompound);
            if (this.hasPassengers()) {
                NbtList nbtList2 = new NbtList();

                for (Entity entity : this.getPassengers()) {
                    NbtCompound nbtCompound2 = new NbtCompound();
                    if (entity.writeNbt(nbtCompound2)) {
                        nbtList2.add(nbtCompound2);
                    }
                }

                if (!nbtList2.isEmpty()) {
                    nbtCompound.put("Passengers", nbtList2);
                }
            }

            return nbtCompound;
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Saving entity NBT");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being saved");
            this.populateCrashReport(crashReportCategory);
            throw new CrashException(crashReport);
        }
    }

    public void readNbt(NbtCompound nbtCompound) {
        try {
            NbtList nbtList = nbtCompound.getList("Pos", 6);
            NbtList nbtList2 = nbtCompound.getList("Motion", 6);
            NbtList nbtList3 = nbtCompound.getList("Rotation", 5);
            double d = nbtList2.getDouble(0);
            double e = nbtList2.getDouble(1);
            double f = nbtList2.getDouble(2);
            this.m_32166403(Math.abs(d) > 10.0 ? 0.0 : d, Math.abs(e) > 10.0 ? 0.0 : e, Math.abs(f) > 10.0 ? 0.0 : f);
            this.x = nbtList.getDouble(0);
            this.y = nbtList.getDouble(1);
            this.z = nbtList.getDouble(2);
            this.prevX = this.x;
            this.prevY = this.y;
            this.prevZ = this.z;
            this.lastX = this.x;
            this.lastY = this.y;
            this.lastZ = this.z;
            this.yaw = nbtList3.getFloat(0);
            this.pitch = nbtList3.getFloat(1);
            this.lastYaw = this.yaw;
            this.lastPitch = this.pitch;
            this.setHeadYaw(this.yaw);
            this.setBodyYaw(this.yaw);
            this.fallDistance = nbtCompound.getFloat("FallDistance");
            this.onFireTimer = nbtCompound.getShort("Fire");
            this.setBreath(nbtCompound.getShort("Air"));
            this.onGround = nbtCompound.getBoolean("OnGround");
            if (nbtCompound.contains("Dimension")) {
                this.dimension = DimensionType.byId(nbtCompound.getInt("Dimension"));
            }

            this.invulnerable = nbtCompound.getBoolean("Invulnerable");
            this.portalCooldown = nbtCompound.getInt("PortalCooldown");
            if (nbtCompound.hasUuid("UUID")) {
                this.uuid = nbtCompound.getUuid("UUID");
                this.uuidString = this.uuid.toString();
            }

            if (!Double.isFinite(this.x) || !Double.isFinite(this.y) || !Double.isFinite(this.z)) {
                throw new IllegalStateException("Entity has invalid position");
            }

            if (Double.isFinite(this.yaw) && Double.isFinite(this.pitch)) {
                this.setPosition(this.x, this.y, this.z);
                this.setRotation(this.yaw, this.pitch);
                if (nbtCompound.contains("CustomName", 8)) {
                    this.setCustomName(Text.Serializer.fromJson(nbtCompound.getString("CustomName")));
                }

                this.setCustomNameVisible(nbtCompound.getBoolean("CustomNameVisible"));
                this.setSilent(nbtCompound.getBoolean("Silent"));
                this.setNoGravity(nbtCompound.getBoolean("NoGravity"));
                this.setGlowing(nbtCompound.getBoolean("Glowing"));
                if (nbtCompound.contains("Tags", 9)) {
                    this.commandTags.clear();
                    NbtList nbtList4 = nbtCompound.getList("Tags", 8);
                    int i = Math.min(nbtList4.size(), 1024);

                    for (int j = 0; j < i; j++) {
                        this.commandTags.add(nbtList4.getString(j));
                    }
                }

                this.readCustomNbt(nbtCompound);
                if (this.shouldSetPositionOnLoad()) {
                    this.setPosition(this.x, this.y, this.z);
                }
            } else {
                throw new IllegalStateException("Entity has invalid rotation");
            }
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Loading entity NBT");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being loaded");
            this.populateCrashReport(crashReportCategory);
            throw new CrashException(crashReport);
        }
    }

    protected boolean shouldSetPositionOnLoad() {
        return true;
    }

    @Nullable
    protected final String getTypeId() {
        EntityType<?> entityType = this.getType();
        Identifier identifier = EntityType.getKey(entityType);
        return entityType.isSerializable() && identifier != null ? identifier.toString() : null;
    }

    protected abstract void readCustomNbt(NbtCompound nbtCompound);

    protected abstract void writeCustomNbt(NbtCompound nbtCompound);

    protected NbtList toNbtList(double... ds) {
        NbtList nbtList = new NbtList();

        for (double d : ds) {
            nbtList.add(new NbtDouble(d));
        }

        return nbtList;
    }

    protected NbtList toNbtList(float... fs) {
        NbtList nbtList = new NbtList();

        for (float f : fs) {
            nbtList.add(new NbtFloat(f));
        }

        return nbtList;
    }

    @Nullable
    public ItemEntity dropItem(ItemLike itemLike) {
        return this.dropItem(itemLike, 0);
    }

    @Nullable
    public ItemEntity dropItem(ItemLike itemLike, int i) {
        return this.dropItem(new ItemStack(itemLike), i);
    }

    @Nullable
    public ItemEntity dropItem(ItemStack itemStack) {
        return this.dropItem(itemStack, 0.0F);
    }

    @Nullable
    public ItemEntity dropItem(ItemStack itemStack, float f) {
        if (itemStack.isEmpty()) {
            return null;
        }

        if (this.world.isClient) {
            return null;
        }

        ItemEntity itemEntity = new ItemEntity(this.world, this.x, this.y + f, this.z, itemStack);
        itemEntity.setDefaultPickUpDelay();
        this.world.addEntity(itemEntity);
        return itemEntity;
    }

    public boolean isAlive() {
        return !this.removed;
    }

    public boolean isInWall() {
        if (this.noClip) {
            return false;
        }

        try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
            for (int i = 0; i < 8; i++) {
                int j = MathHelper.floor(this.y + ((i >> 0) % 2 - 0.5F) * 0.1F + this.f_79674871);
                int k = MathHelper.floor(this.x + ((i >> 1) % 2 - 0.5F) * this.f_71099921.f_94317505 * 0.8F);
                int l = MathHelper.floor(this.z + ((i >> 2) % 2 - 0.5F) * this.f_71099921.f_94317505 * 0.8F);
                if (pooledMutable.getX() != k || pooledMutable.getY() != j || pooledMutable.getZ() != l) {
                    pooledMutable.set(k, j, l);
                    if (this.world.getBlockState(pooledMutable).isViewBlocking(this.world, pooledMutable)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean interact(PlayerEntity playerEntity, InteractionHand interactionHand) {
        return false;
    }

    @Nullable
    public Box getCollisionAgainstShape(Entity entity) {
        return null;
    }

    public void rideTick() {
        this.m_28162558(Vec3d.ZERO);
        this.tick();
        if (this.isRiding()) {
            this.getMount().updateRiderPositon(this);
        }
    }

    public void updateRiderPositon(Entity entity) {
        if (this.hasPassenger(entity)) {
            entity.setPosition(this.x, this.y + this.getMountHeight() + entity.getRideHeight(), this.z);
        }
    }

    public double getRideHeight() {
        return 0.0;
    }

    @Environment(EnvType.CLIENT)
    public void onPassengerLookAround(Entity entity) {
    }

    public double getMountHeight() {
        return this.f_71099921.f_84971353 * 0.75;
    }

    public boolean startRiding(Entity entity) {
        return this.startRiding(entity, false);
    }

    @Environment(EnvType.CLIENT)
    public boolean isLiving() {
        return this instanceof LivingEntity;
    }

    public boolean startRiding(Entity entity, boolean bl) {
        for (Entity entity2 = entity; entity2.mount != null; entity2 = entity2.mount) {
            if (entity2.mount == this) {
                return false;
            }
        }

        if (bl || this.canRide(entity) && entity.canAddPassenger(this)) {
            if (this.isRiding()) {
                this.stopRiding();
            }

            this.mount = entity;
            this.mount.addPassenger(this);
            return true;
        } else {
            return false;
        }
    }

    protected boolean canRide(Entity entity) {
        return this.boardingCooldown <= 0;
    }

    protected boolean m_87715359(C_76709098 c_76709098) {
        return this.world.hasNoCollisions(this, this.m_16672198(c_76709098));
    }

    public void yeetPassengers() {
        for (int i = this.passengers.size() - 1; i >= 0; i--) {
            this.passengers.get(i).stopRiding();
        }
    }

    public void stopRiding() {
        if (this.mount != null) {
            Entity entity = this.mount;
            this.mount = null;
            entity.removePassenger(this);
        }
    }

    protected void addPassenger(Entity entity) {
        if (entity.getMount() != this) {
            throw new IllegalStateException("Use x.startRiding(y), not y.addPassenger(x)");
        }

        if (!this.world.isClient && entity instanceof PlayerEntity && !(this.getControllingPassenger() instanceof PlayerEntity)) {
            this.passengers.add(0, entity);
        } else {
            this.passengers.add(entity);
        }
    }

    protected void removePassenger(Entity entity) {
        if (entity.getMount() == this) {
            throw new IllegalStateException("Use x.stopRiding(y), not y.removePassenger(x)");
        }

        this.passengers.remove(entity);
        entity.boardingCooldown = 60;
    }

    protected boolean canAddPassenger(Entity entity) {
        return this.getPassengers().size() < 1;
    }

    @Environment(EnvType.CLIENT)
    public void lerpPositionAndAngles(double d, double e, double f, float g, float h, int i, boolean bl) {
        this.setPosition(d, e, f);
        this.setRotation(g, h);
    }

    @Environment(EnvType.CLIENT)
    public void updateTrackedHeadRotation(float f, int i) {
        this.setHeadYaw(f);
    }

    public float getPickRadius() {
        return 0.0F;
    }

    public Vec3d getLookVector() {
        return this.getRotationVector(this.pitch, this.yaw);
    }

    public Vec2f getRotation() {
        return new Vec2f(this.pitch, this.yaw);
    }

    public void onPortalCollision(BlockPos blockPos) {
        if (this.portalCooldown > 0) {
            this.portalCooldown = this.getPortalCooldown();
        } else {
            if (!this.world.isClient && !blockPos.equals(this.lastPortalPos)) {
                this.lastPortalPos = new BlockPos(blockPos);
                BlockPattern.Match match = ((PortalBlock)Blocks.NETHER_PORTAL).findPortalShape(this.world, this.lastPortalPos);
                double d = match.getForward().getAxis() == Direction.Axis.X ? match.getTopLeftFront().getZ() : match.getTopLeftFront().getX();
                double e = Math.abs(
                    MathHelper.inverseLerp(
                        (match.getForward().getAxis() == Direction.Axis.X ? this.z : this.x)
                            - (match.getForward().clockwiseY().getAxisDirection() == Direction.AxisDirection.NEGATIVE ? 1 : 0),
                        d,
                        d - match.getWidth()
                    )
                );
                double f = MathHelper.inverseLerp(this.y - 1.0, match.getTopLeftFront().getY(), match.getTopLeftFront().getY() - match.getHeight());
                this.lastPortalOffset = new Vec3d(e, f, 0.0);
                this.lastPortalFacing = match.getForward();
            }

            this.inPortal = true;
        }
    }

    @Environment(EnvType.CLIENT)
    public Vec3d getRotation3d() {
        return Vec3d.fromRotation(this.getRotation());
    }

    protected void m_07400438() {
        if (this.world instanceof ServerWorld) {
            int i = this.getMaxNetherPortalTime();
            if (this.inPortal) {
                if (this.world.getServer().isNetherAllowed() && !this.isRiding() && this.portalTime++ >= i) {
                    this.world.m_29372137().push("portal");
                    this.portalTime = i;
                    this.portalCooldown = this.getPortalCooldown();
                    this.changeDimension(this.world.dimension.getType() == DimensionType.NETHER ? DimensionType.OVERWORLD : DimensionType.NETHER);
                    this.world.m_29372137().pop();
                }

                this.inPortal = false;
            } else {
                if (this.portalTime > 0) {
                    this.portalTime -= 4;
                }

                if (this.portalTime < 0) {
                    this.portalTime = 0;
                }
            }

            this.tickPortalCooldown();
        }
    }

    public int getPortalCooldown() {
        return 300;
    }

    @Environment(EnvType.CLIENT)
    public void lerpVelocity(double d, double e, double f) {
        this.m_32166403(d, e, f);
    }

    @Environment(EnvType.CLIENT)
    public void doEvent(byte b) {
    }

    @Environment(EnvType.CLIENT)
    public void animateDamage() {
    }

    public Iterable<ItemStack> getItemsInHands() {
        return EMPTY_LIST;
    }

    public Iterable<ItemStack> getArmor() {
        return EMPTY_LIST;
    }

    public Iterable<ItemStack> getAllSlots() {
        return Iterables.concat(this.getItemsInHands(), this.getArmor());
    }

    public void setEquipment(EquipmentSlot equipmentSlot, ItemStack itemStack) {
    }

    public boolean isOnFire() {
        boolean bl = this.world != null && this.world.isClient;
        return !this.isImmuneToFire() && (this.onFireTimer > 0 || bl && this.getFlag(0));
    }

    public boolean isRiding() {
        return this.getMount() != null;
    }

    public boolean hasPassengers() {
        return !this.getPassengers().isEmpty();
    }

    public boolean isRideableUnderwater() {
        return true;
    }

    public boolean isSneaking() {
        return this.getFlag(1);
    }

    public void setSneaking(boolean bl) {
        this.setFlag(1, bl);
    }

    @Environment(EnvType.CLIENT)
    public boolean m_63723874() {
        return this.m_87790814() == C_76709098.SNEAKING;
    }

    public boolean isSprinting() {
        return this.getFlag(3);
    }

    public void setSprinting(boolean bl) {
        this.setFlag(3, bl);
    }

    public boolean isSwimming() {
        return this.getFlag(4);
    }

    public boolean m_00306336() {
        return this.m_87790814() == C_76709098.SWIMMING;
    }

    @Environment(EnvType.CLIENT)
    public boolean m_99544176() {
        return this.m_00306336() && !this.isInWater();
    }

    public void setSwimming(boolean bl) {
        this.setFlag(4, bl);
    }

    public boolean isGlowing() {
        return this.isGlowing || this.world.isClient && this.getFlag(6);
    }

    public void setGlowing(boolean bl) {
        this.isGlowing = bl;
        if (!this.world.isClient) {
            this.setFlag(6, this.isGlowing);
        }
    }

    public boolean isInvisible() {
        return this.getFlag(5);
    }

    @Environment(EnvType.CLIENT)
    public boolean isInvisibleTo(PlayerEntity playerEntity) {
        if (playerEntity.isSpectator()) {
            return false;
        }

        AbstractTeam abstractTeam = this.getTeam();
        return abstractTeam != null && playerEntity != null && playerEntity.getTeam() == abstractTeam && abstractTeam.showFriendlyInvisibles()
            ? false
            : this.isInvisible();
    }

    @Nullable
    public AbstractTeam getTeam() {
        return this.world.getScoreboard().getTeamOfMember(this.getScoreboardName());
    }

    public boolean isAlliedTo(Entity entity) {
        return this.isAlliedTo(entity.getTeam());
    }

    public boolean isAlliedTo(AbstractTeam abstractTeam) {
        return this.getTeam() != null ? this.getTeam().isAlliedTo(abstractTeam) : false;
    }

    public void setInvisible(boolean bl) {
        this.setFlag(5, bl);
    }

    protected boolean getFlag(int i) {
        return (this.syncedData.get(SHARED_FLAGS) & 1 << i) != 0;
    }

    protected void setFlag(int i, boolean bl) {
        byte b = this.syncedData.get(SHARED_FLAGS);
        if (bl) {
            this.syncedData.set(SHARED_FLAGS, (byte)(b | 1 << i));
        } else {
            this.syncedData.set(SHARED_FLAGS, (byte)(b & ~(1 << i)));
        }
    }

    public int getMaxBreath() {
        return 300;
    }

    public int getBreath() {
        return this.syncedData.get(BREATH);
    }

    public void setBreath(int i) {
        this.syncedData.set(BREATH, i);
    }

    public void struckByLightning(LightningBoltEntity lightningBoltEntity) {
        this.onFireTimer++;
        if (this.onFireTimer == 0) {
            this.setOnFireFor(8);
        }

        this.takeDamage(DamageSource.LIGHTNING_BOLT, 5.0F);
    }

    public void onBubbleColumnSurfaceCollision(boolean bl) {
        Vec3d vec3d = this.m_94091929();
        double d;
        if (bl) {
            d = Math.max(-0.9, vec3d.y - 0.03);
        } else {
            d = Math.min(1.8, vec3d.y + 0.1);
        }

        this.m_32166403(vec3d.x, d, vec3d.z);
    }

    public void onBubbleColumnCollision(boolean bl) {
        Vec3d vec3d = this.m_94091929();
        double d;
        if (bl) {
            d = Math.max(-0.3, vec3d.y - 0.03);
        } else {
            d = Math.min(0.7, vec3d.y + 0.06);
        }

        this.m_32166403(vec3d.x, d, vec3d.z);
        this.fallDistance = 0.0F;
    }

    public void onKill(LivingEntity livingEntity) {
    }

    protected void pushAwayFrom(double d, double e, double f) {
        BlockPos blockPos = new BlockPos(d, e, f);
        Vec3d vec3d = new Vec3d(d - blockPos.getX(), e - blockPos.getY(), f - blockPos.getZ());
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        Direction direction = Direction.UP;
        double g = Double.MAX_VALUE;

        for (Direction direction2 : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP}) {
            mutable.set(blockPos).move(direction2);
            if (!Block.isShapeFullBlock(this.world.getBlockState(mutable).getCollisionShape(this.world, mutable))) {
                double h = vec3d.m_06705660(direction2.getAxis());
                double i = direction2.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1.0 - h : h;
                if (i < g) {
                    g = i;
                    direction = direction2;
                }
            }
        }

        float j = this.random.nextFloat() * 0.2F + 0.1F;
        float k = direction.getAxisDirection().getOffset();
        Vec3d vec3d2 = this.m_94091929().scale(0.75);
        if (direction.getAxis() == Direction.Axis.X) {
            this.m_32166403(k * j, vec3d2.y, vec3d2.z);
        } else if (direction.getAxis() == Direction.Axis.Y) {
            this.m_32166403(vec3d2.x, k * j, vec3d2.z);
        } else if (direction.getAxis() == Direction.Axis.Z) {
            this.m_32166403(vec3d2.x, vec3d2.y, k * j);
        }
    }

    public void onCobwebCollision(BlockState blockState, Vec3d vec3d) {
        this.fallDistance = 0.0F;
        this.f_74350999 = vec3d;
    }

    private static void removeClickEvents(Text text) {
        text.withStyle(style -> style.setClickEvent(null)).getSiblings().forEach(Entity::removeClickEvents);
    }

    @Override
    public Text getName() {
        Text text = this.getCustomName();
        if (text != null) {
            Text text2 = text.deepCopy();
            removeClickEvents(text2);
            return text2;
        } else {
            return this.type.getName();
        }
    }

    public boolean is(Entity entity) {
        return this == entity;
    }

    public float getHeadYaw() {
        return 0.0F;
    }

    public void setHeadYaw(float f) {
    }

    public void setBodyYaw(float f) {
    }

    public boolean canBePunched() {
        return true;
    }

    public boolean onPunched(Entity entity) {
        return false;
    }

    @Override
    public String toString() {
        return String.format(
            Locale.ROOT,
            "%s['%s'/%d, l='%s', x=%.2f, y=%.2f, z=%.2f]",
            this.getClass().getSimpleName(),
            this.getName().getContent(),
            this.networkId,
            this.world == null ? "~NULL~" : this.world.getData().getName(),
            this.x,
            this.y,
            this.z
        );
    }

    public boolean isInvulnerable(DamageSource damageSource) {
        return this.invulnerable && damageSource != DamageSource.OUT_OF_WORLD && !damageSource.isCreativePlayer();
    }

    public boolean isInvulnerable() {
        return this.invulnerable;
    }

    public void setInvulnerable(boolean bl) {
        this.invulnerable = bl;
    }

    public void copyPositionAndRotationFrom(Entity entity) {
        this.setPositionAndAngles(entity.x, entity.y, entity.z, entity.yaw, entity.pitch);
    }

    public void copyNbtFrom(Entity entity) {
        NbtCompound nbtCompound = entity.writeNbtWithoutId(new NbtCompound());
        nbtCompound.remove("Dimension");
        this.readNbt(nbtCompound);
        this.portalCooldown = entity.portalCooldown;
        this.lastPortalPos = entity.lastPortalPos;
        this.lastPortalOffset = entity.lastPortalOffset;
        this.lastPortalFacing = entity.lastPortalFacing;
    }

    @Nullable
    public Entity changeDimension(DimensionType dimensionType) {
        if (!this.world.isClient && !this.removed) {
            this.world.m_29372137().push("changeDimension");
            MinecraftServer minecraftServer = this.getServer();
            DimensionType dimensionType2 = this.dimension;
            ServerWorld serverWorld = minecraftServer.getWorld(dimensionType2);
            ServerWorld serverWorld2 = minecraftServer.getWorld(dimensionType);
            this.dimension = dimensionType;
            this.m_98350750();
            this.world.m_29372137().push("reposition");
            Vec3d vec3d = this.m_94091929();
            float f = 0.0F;
            BlockPos blockPos;
            if (dimensionType2 == DimensionType.THE_END && dimensionType == DimensionType.OVERWORLD) {
                blockPos = serverWorld2.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, serverWorld2.getSpawnPoint());
            } else if (dimensionType == DimensionType.THE_END) {
                blockPos = serverWorld2.getForcedSpawnPoint();
            } else {
                double d = this.x;
                double e = this.z;
                double g = 8.0;
                if (dimensionType2 == DimensionType.OVERWORLD && dimensionType == DimensionType.NETHER) {
                    d /= 8.0;
                    e /= 8.0;
                } else if (dimensionType2 == DimensionType.NETHER && dimensionType == DimensionType.OVERWORLD) {
                    d *= 8.0;
                    e *= 8.0;
                }

                double h = Math.min(-2.9999872E7, serverWorld2.getWorldBorder().getMinX() + 16.0);
                double i = Math.min(-2.9999872E7, serverWorld2.getWorldBorder().getMinZ() + 16.0);
                double j = Math.min(2.9999872E7, serverWorld2.getWorldBorder().getMaxX() - 16.0);
                double k = Math.min(2.9999872E7, serverWorld2.getWorldBorder().getMaxZ() - 16.0);
                d = MathHelper.clamp(d, h, j);
                e = MathHelper.clamp(e, i, k);
                Vec3d vec3d2 = this.getLastPortalOffset();
                blockPos = new BlockPos(d, this.y, e);
                BlockPattern.C_85778958 c_85778958 = serverWorld2.getPortalForcer()
                    .m_24057900(blockPos, vec3d, this.getLastPortalFacing(), vec3d2.x, vec3d2.y, this instanceof PlayerEntity);
                if (c_85778958 == null) {
                    return null;
                }

                blockPos = new BlockPos(c_85778958.f_12520984);
                vec3d = c_85778958.f_42209286;
                f = c_85778958.f_19960204;
            }

            this.world.m_29372137().swap("reloading");
            Entity entity = this.getType().create(serverWorld2);
            if (entity != null) {
                entity.copyNbtFrom(this);
                entity.refreshPositionAndAngles(blockPos, entity.yaw + f, entity.pitch);
                entity.m_28162558(vec3d);
                serverWorld2.m_20529987(entity);
            }

            this.removed = true;
            this.world.m_29372137().pop();
            serverWorld.resetIdleTimeout();
            serverWorld2.resetIdleTimeout();
            this.world.m_29372137().pop();
            return entity;
        } else {
            return null;
        }
    }

    public boolean canUsePortals() {
        return true;
    }

    public float getBlastResistance(Explosion explosion, BlockView blockView, BlockPos blockPos, BlockState blockState, FluidState fluidState, float f) {
        return f;
    }

    public boolean canExplodeBlock(Explosion explosion, BlockView blockView, BlockPos blockPos, BlockState blockState, float f) {
        return true;
    }

    public int getSafeFallDistance() {
        return 3;
    }

    public Vec3d getLastPortalOffset() {
        return this.lastPortalOffset;
    }

    public Direction getLastPortalFacing() {
        return this.lastPortalFacing;
    }

    public boolean canAvoidTraps() {
        return false;
    }

    public void populateCrashReport(CrashReportCategory crashReportCategory) {
        crashReportCategory.add("Entity Type", () -> EntityType.getKey(this.getType()) + " (" + this.getClass().getCanonicalName() + ")");
        crashReportCategory.add("Entity ID", this.networkId);
        crashReportCategory.add("Entity Name", () -> this.getName().getString());
        crashReportCategory.add("Entity's Exact location", String.format(Locale.ROOT, "%.2f, %.2f, %.2f", this.x, this.y, this.z));
        crashReportCategory.add(
            "Entity's Block location", CrashReportCategory.formatPosition(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z))
        );
        Vec3d vec3d = this.m_94091929();
        crashReportCategory.add("Entity's Momentum", String.format(Locale.ROOT, "%.2f, %.2f, %.2f", vec3d.x, vec3d.y, vec3d.z));
        crashReportCategory.add("Entity's Passengers", () -> this.getPassengers().toString());
        crashReportCategory.add("Entity's Vehicle", () -> this.getMount().toString());
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldRenderOnFire() {
        return this.isOnFire();
    }

    public void setUuid(UUID uUID) {
        this.uuid = uUID;
        this.uuidString = this.uuid.toString();
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public String getUuidString() {
        return this.uuidString;
    }

    public String getScoreboardName() {
        return this.uuidString;
    }

    public boolean hasLiquidCollision() {
        return true;
    }

    @Override
    public Text getDisplayName() {
        return Team.getMemberDisplayName(this.getTeam(), this.getName())
            .withStyle(style -> style.setHoverEvent(this.getHoverEvent()).setInsertion(this.getUuidString()));
    }

    @Environment(EnvType.CLIENT)
    public static double getViewDistanceScaling() {
        return viewDistanceScaling;
    }

    @Environment(EnvType.CLIENT)
    public static void setViewDistanceScaling(double d) {
        viewDistanceScaling = d;
    }

    public void setCustomName(@Nullable Text text) {
        this.syncedData.set(CUSTOM_NAME, Optional.ofNullable(text));
    }

    @Nullable
    @Override
    public Text getCustomName() {
        return this.syncedData.get(CUSTOM_NAME).orElse(null);
    }

    @Override
    public boolean m_60429993() {
        return this.syncedData.get(CUSTOM_NAME).isPresent();
    }

    public void setCustomNameVisible(boolean bl) {
        this.syncedData.set(CUSTOM_NAME_VISIBLE, bl);
    }

    public boolean isCustomNameVisible() {
        return this.syncedData.get(CUSTOM_NAME_VISIBLE);
    }

    public final void m_46712563(double d, double e, double f) {
        if (this.world instanceof ServerWorld) {
            ChunkPos chunkPos = new ChunkPos(new BlockPos(d, e, f));
            ((ServerWorld)this.world).getChunkSource().m_94955033(C_61669465.POST_TELEPORT, chunkPos, 0, this.getNetworkId());
            this.world.m_27928573(chunkPos.x, chunkPos.z);
            this.teleport(d, e, f);
        }
    }

    public void teleport(double d, double e, double f) {
        if (this.world instanceof ServerWorld) {
            this.teleported = true;
            this.setPositionAndAngles(d, e, f, this.yaw, this.pitch);
            ((ServerWorld)this.world).m_06876852(this);
        }
    }

    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        if (f_34878948.equals(dataAttribute)) {
            this.m_84943753();
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldShowNameTag() {
        return this.isCustomNameVisible();
    }

    public void m_84943753() {
        C_40419101 c_40419101 = this.f_71099921;
        C_76709098 c_76709098 = this.m_87790814();
        C_40419101 c_404191012 = this.m_60586373(c_76709098);
        this.f_71099921 = c_404191012;
        this.f_79674871 = this.m_42089492(c_76709098, c_404191012);
        if (c_404191012.f_94317505 < c_40419101.f_94317505) {
            double d = c_404191012.f_94317505 / 2.0;
            this.setShape(new Box(this.x - d, this.y, this.z - d, this.x + d, this.y + c_404191012.f_84971353, this.z + d));
        } else {
            Box box = this.getShape();
            this.setShape(
                new Box(box.minX, box.minY, box.minZ, box.minX + c_404191012.f_94317505, box.minY + c_404191012.f_84971353, box.minZ + c_404191012.f_94317505)
            );
            if (c_404191012.f_94317505 > c_40419101.f_94317505 && !this.firstTick && !this.world.isClient) {
                float f = c_40419101.f_94317505 - c_404191012.f_94317505;
                this.move(MoverType.SELF, new Vec3d(f, 0.0, f));
            }
        }
    }

    public Direction getHorizontalFacing() {
        return Direction.byRotation(this.yaw);
    }

    public Direction getMovementDirection() {
        return this.getHorizontalFacing();
    }

    protected HoverEvent getHoverEvent() {
        NbtCompound nbtCompound = new NbtCompound();
        Identifier identifier = EntityType.getKey(this.getType());
        nbtCompound.putString("id", this.getUuidString());
        if (identifier != null) {
            nbtCompound.putString("type", identifier.toString());
        }

        nbtCompound.putString("name", Text.Serializer.toJson(this.getName()));
        return new HoverEvent(HoverEvent.Action.SHOW_ENTITY, new LiteralText(nbtCompound.toString()));
    }

    public boolean broadcastTo(ServerPlayerEntity serverPlayerEntity) {
        return true;
    }

    public Box getShape() {
        return this.shape;
    }

    @Environment(EnvType.CLIENT)
    public Box getCullingShape() {
        return this.getShape();
    }

    protected Box m_16672198(C_76709098 c_76709098) {
        C_40419101 c_40419101 = this.m_60586373(c_76709098);
        float f = c_40419101.f_94317505 / 2.0F;
        Vec3d vec3d = new Vec3d(this.x - f, this.y, this.z - f);
        Vec3d vec3d2 = new Vec3d(this.x + f, this.y + c_40419101.f_84971353, this.z + f);
        return new Box(vec3d, vec3d2);
    }

    public void setShape(Box box) {
        this.shape = box;
    }

    protected float m_42089492(C_76709098 c_76709098, C_40419101 c_40419101) {
        return c_40419101.f_84971353 * 0.85F;
    }

    public final float getEyeHeight() {
        return this.f_79674871;
    }

    @Environment(EnvType.CLIENT)
    public float m_19455073(C_76709098 c_76709098) {
        return this.m_42089492(c_76709098, this.m_60586373(c_76709098));
    }

    public boolean replaceItem(int i, ItemStack itemStack) {
        return false;
    }

    @Override
    public void sendMessage(Text text) {
    }

    public BlockPos getSourceBlockPos() {
        return new BlockPos(this);
    }

    public Vec3d getSourcePos() {
        return new Vec3d(this.x, this.y, this.z);
    }

    public World getSourceWorld() {
        return this.world;
    }

    @Nullable
    public MinecraftServer getServer() {
        return this.world.getServer();
    }

    public InteractionResult interactAt(PlayerEntity playerEntity, Vec3d vec3d, InteractionHand interactionHand) {
        return InteractionResult.PASS;
    }

    public boolean isImmuneToExplosions() {
        return false;
    }

    protected void damageEntity(LivingEntity livingEntity, Entity entity) {
        if (entity instanceof LivingEntity) {
            EnchantmentHelper.applyProtectionWildcard((LivingEntity)entity, livingEntity);
        }

        EnchantmentHelper.applyDamageWildcard(livingEntity, entity);
    }

    public void startTrackedBy(ServerPlayerEntity serverPlayerEntity) {
    }

    public void stopTrackedBy(ServerPlayerEntity serverPlayerEntity) {
    }

    public float rotate(BlockRotation blockRotation) {
        float f = MathHelper.wrapDegrees(this.yaw);
        switch (blockRotation) {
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

    public float mirror(BlockMirror blockMirror) {
        float f = MathHelper.wrapDegrees(this.yaw);
        switch (blockMirror) {
            case LEFT_RIGHT:
                return -f;
            case FRONT_BACK:
                return 180.0F - f;
            default:
                return f;
        }
    }

    public boolean requireOpForPlacingWithNbt() {
        return false;
    }

    public boolean resetTeleported() {
        boolean bl = this.teleported;
        this.teleported = false;
        return bl;
    }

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

    public boolean hasPassenger(Class<? extends Entity> class_) {
        for (Entity entity : this.getPassengers()) {
            if (class_.isAssignableFrom(entity.getClass())) {
                return true;
            }
        }

        return false;
    }

    public Collection<Entity> getAllUniquePassengers() {
        Set<Entity> set = Sets.newHashSet();

        for (Entity entity : this.getPassengers()) {
            set.add(entity);
            entity.getAllUniquePassengersOfType(false, set);
        }

        return set;
    }

    public boolean hasPlayerRider() {
        Set<Entity> set = Sets.newHashSet();
        this.getAllUniquePassengersOfType(true, set);
        return set.size() == 1;
    }

    private void getAllUniquePassengersOfType(boolean bl, Set<Entity> set) {
        for (Entity entity : this.getPassengers()) {
            if (!bl || ServerPlayerEntity.class.isAssignableFrom(entity.getClass())) {
                set.add(entity);
            }

            entity.getAllUniquePassengersOfType(bl, set);
        }
    }

    public Entity getVehicle() {
        Entity entity = this;

        while (entity.isRiding()) {
            entity = entity.getMount();
        }

        return entity;
    }

    public boolean hasSameVehicle(Entity entity) {
        return this.getVehicle() == entity.getVehicle();
    }

    public boolean isPassenger(Entity entity) {
        for (Entity entity2 : this.getPassengers()) {
            if (entity2.equals(entity)) {
                return true;
            }

            if (entity2.isPassenger(entity)) {
                return true;
            }
        }

        return false;
    }

    public boolean isLogicalSideForUpdatingMovement() {
        Entity entity = this.getControllingPassenger();
        return entity instanceof PlayerEntity ? ((PlayerEntity)entity).isLocal() : !this.world.isClient;
    }

    @Nullable
    public Entity getMount() {
        return this.mount;
    }

    public PistonMoveBehavior getPistonMoveBehavior() {
        return PistonMoveBehavior.NORMAL;
    }

    public SoundCategory getSoundCategory() {
        return SoundCategory.ANIMALS;
    }

    protected int getImmuneToFireTime() {
        return 1;
    }

    public CommandSourceStack createCommandSourceStack() {
        return new CommandSourceStack(
            this,
            new Vec3d(this.x, this.y, this.z),
            this.getRotation(),
            this.world instanceof ServerWorld ? (ServerWorld)this.world : null,
            this.getPermissions(),
            this.getName().getString(),
            this.getDisplayName(),
            this.world.getServer(),
            this
        );
    }

    protected int getPermissions() {
        return 0;
    }

    public boolean hasPermissions(int i) {
        return this.getPermissions() >= i;
    }

    @Override
    public boolean sendCommandSuccess() {
        return this.world.getGameRules().getBoolean(GameRules.SEND_COMMAND_FEEDBACK);
    }

    @Override
    public boolean sendCommandFailure() {
        return true;
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        return true;
    }

    public void lookAt(AnchorArgument.Anchor anchor, Vec3d vec3d) {
        Vec3d vec3d2 = anchor.apply(this);
        double d = vec3d.x - vec3d2.x;
        double e = vec3d.y - vec3d2.y;
        double f = vec3d.z - vec3d2.z;
        double g = MathHelper.sqrt(d * d + f * f);
        this.pitch = MathHelper.wrapDegrees((float)(-(MathHelper.fastAtan2(e, g) * 180.0F / (float)Math.PI)));
        this.yaw = MathHelper.wrapDegrees((float)(MathHelper.fastAtan2(f, d) * 180.0F / (float)Math.PI) - 90.0F);
        this.setHeadYaw(this.yaw);
        this.lastPitch = this.pitch;
        this.lastYaw = this.yaw;
    }

    public boolean m_69693160(Tag<Fluid> tag) {
        Box box = this.getShape().contract(0.001);
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.ceil(box.maxX);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.ceil(box.maxY);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.ceil(box.maxZ);
        if (!this.world.isAreaLoaded(i, k, m, j, l, n)) {
            return false;
        }

        double d = 0.0;
        boolean bl = this.hasLiquidCollision();
        boolean bl2 = false;
        Vec3d vec3d = Vec3d.ZERO;
        int o = 0;

        try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
            for (int p = i; p < j; p++) {
                for (int q = k; q < l; q++) {
                    for (int r = m; r < n; r++) {
                        pooledMutable.set(p, q, r);
                        FluidState fluidState = this.world.getFluidState(pooledMutable);
                        if (fluidState.is(tag)) {
                            double e = q + fluidState.getHeight(this.world, pooledMutable);
                            if (e >= box.minY) {
                                bl2 = true;
                                d = Math.max(e - box.minY, d);
                                if (bl) {
                                    Vec3d vec3d2 = fluidState.getFlow(this.world, pooledMutable);
                                    if (d < 0.4) {
                                        vec3d2 = vec3d2.scale(d);
                                    }

                                    vec3d = vec3d.add(vec3d2);
                                    o++;
                                }
                            }
                        }
                    }
                }
            }
        }

        if (vec3d.length() > 0.0) {
            if (o > 0) {
                vec3d = vec3d.scale(1.0 / o);
            }

            if (!(this instanceof PlayerEntity)) {
                vec3d = vec3d.normalize();
            }

            this.m_28162558(this.m_94091929().add(vec3d.scale(0.014)));
        }

        this.f_85121000 = d;
        return bl2;
    }

    public double m_02485546() {
        return this.f_85121000;
    }

    public final float m_64705399() {
        return this.f_71099921.f_94317505;
    }

    public final float m_94915055() {
        return this.f_71099921.f_84971353;
    }

    public abstract Packet<?> m_00781305();

    public C_40419101 m_60586373(C_76709098 c_76709098) {
        return this.type.m_75399695();
    }

    public Vec3d m_91583273() {
        return new Vec3d(this.x, this.y, this.z);
    }

    public Vec3d m_94091929() {
        return this.f_56406465;
    }

    public void m_28162558(Vec3d vec3d) {
        this.f_56406465 = vec3d;
    }

    public void m_32166403(double d, double e, double f) {
        this.m_28162558(new Vec3d(d, e, f));
    }
}

