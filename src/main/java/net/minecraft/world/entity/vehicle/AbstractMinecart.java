package net.minecraft.world.entity.vehicle;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.datafixers.util.Pair;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.BlockUtil;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public abstract class AbstractMinecart extends Entity {
    private static final float LOWERED_PASSENGER_ATTACHMENT_Y = 0.0F;
    private static final float PASSENGER_ATTACHMENT_Y = 0.1875F;
    private static final EntityDataAccessor<Integer> DATA_ID_HURT;
    private static final EntityDataAccessor<Integer> DATA_ID_HURTDIR;
    private static final EntityDataAccessor<Float> DATA_ID_DAMAGE;
    private static final EntityDataAccessor<Integer> DATA_ID_DISPLAY_BLOCK;
    private static final EntityDataAccessor<Integer> DATA_ID_DISPLAY_OFFSET;
    private static final EntityDataAccessor<Boolean> DATA_ID_CUSTOM_DISPLAY;
    private static final ImmutableMap<Pose, ImmutableList<Integer>> POSE_DISMOUNT_HEIGHTS;
    protected static final float WATER_SLOWDOWN_FACTOR = 0.95F;
    private boolean flipped;
    private boolean onRails;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYRot;
    private double lerpXRot;
    private Vec3 targetDeltaMovement;
    private static final Map<RailShape, Pair<Vec3i, Vec3i>> EXITS;

    protected AbstractMinecart(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.targetDeltaMovement = Vec3.ZERO;
        this.blocksBuilding = true;
    }

    protected AbstractMinecart(EntityType<?> entityType, Level level, double d, double e, double f) {
        this(entityType, level);
        this.setPos(d, e, f);
        this.xo = d;
        this.yo = e;
        this.zo = f;
    }

    public static AbstractMinecart createMinecart(Level level, double d, double e, double f, Type type) {
        if (type == AbstractMinecart.Type.CHEST) {
            return new MinecartChest(level, d, e, f);
        } else if (type == AbstractMinecart.Type.FURNACE) {
            return new MinecartFurnace(level, d, e, f);
        } else if (type == AbstractMinecart.Type.TNT) {
            return new MinecartTNT(level, d, e, f);
        } else if (type == AbstractMinecart.Type.SPAWNER) {
            return new MinecartSpawner(level, d, e, f);
        } else if (type == AbstractMinecart.Type.HOPPER) {
            return new MinecartHopper(level, d, e, f);
        } else {
            return (AbstractMinecart)(type == AbstractMinecart.Type.COMMAND_BLOCK ? new MinecartCommandBlock(level, d, e, f) : new Minecart(level, d, e, f));
        }
    }

    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.EVENTS;
    }

    protected void defineSynchedData() {
        this.entityData.define(DATA_ID_HURT, 0);
        this.entityData.define(DATA_ID_HURTDIR, 1);
        this.entityData.define(DATA_ID_DAMAGE, 0.0F);
        this.entityData.define(DATA_ID_DISPLAY_BLOCK, Block.getId(Blocks.AIR.defaultBlockState()));
        this.entityData.define(DATA_ID_DISPLAY_OFFSET, 6);
        this.entityData.define(DATA_ID_CUSTOM_DISPLAY, false);
    }

    public boolean canCollideWith(Entity entity) {
        return Boat.canVehicleCollide(this, entity);
    }

    public boolean isPushable() {
        return true;
    }

    protected Vec3 getRelativePortalPosition(Direction.Axis axis, BlockUtil.FoundRectangle foundRectangle) {
        return LivingEntity.resetForwardDirectionOfRelativePortalPosition(super.getRelativePortalPosition(axis, foundRectangle));
    }

    protected Vector3f getPassengerAttachmentPoint(Entity entity, EntityDimensions entityDimensions, float f) {
        boolean bl = entity instanceof Villager || entity instanceof WanderingTrader;
        return new Vector3f(0.0F, bl ? 0.0F : 0.1875F, 0.0F);
    }

    public Vec3 getDismountLocationForPassenger(LivingEntity livingEntity) {
        Direction direction = this.getMotionDirection();
        if (direction.getAxis() == Direction.Axis.Y) {
            return super.getDismountLocationForPassenger(livingEntity);
        } else {
            int[][] is = DismountHelper.offsetsForDirection(direction);
            BlockPos blockPos = this.blockPosition();
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            ImmutableList<Pose> immutableList = livingEntity.getDismountPoses();
            UnmodifiableIterator var7 = immutableList.iterator();

            while(var7.hasNext()) {
                Pose pose = (Pose)var7.next();
                EntityDimensions entityDimensions = livingEntity.getDimensions(pose);
                float f = Math.min(entityDimensions.width, 1.0F) / 2.0F;
                UnmodifiableIterator var11 = ((ImmutableList)POSE_DISMOUNT_HEIGHTS.get(pose)).iterator();

                while(var11.hasNext()) {
                    int i = (Integer)var11.next();
                    int[][] var13 = is;
                    int var14 = is.length;

                    for(int var15 = 0; var15 < var14; ++var15) {
                        int[] js = var13[var15];
                        mutableBlockPos.set(blockPos.getX() + js[0], blockPos.getY() + i, blockPos.getZ() + js[1]);
                        double d = this.level().getBlockFloorHeight(DismountHelper.nonClimbableShape(this.level(), mutableBlockPos), () -> {
                            return DismountHelper.nonClimbableShape(this.level(), mutableBlockPos.below());
                        });
                        if (DismountHelper.isBlockFloorValid(d)) {
                            AABB aABB = new AABB((double)(-f), 0.0, (double)(-f), (double)f, (double)entityDimensions.height, (double)f);
                            Vec3 vec3 = Vec3.upFromBottomCenterOf(mutableBlockPos, d);
                            if (DismountHelper.canDismountTo(this.level(), livingEntity, aABB.move(vec3))) {
                                livingEntity.setPose(pose);
                                return vec3;
                            }
                        }
                    }
                }
            }

            double e = this.getBoundingBox().maxY;
            mutableBlockPos.set((double)blockPos.getX(), e, (double)blockPos.getZ());
            UnmodifiableIterator var22 = immutableList.iterator();

            while(var22.hasNext()) {
                Pose pose2 = (Pose)var22.next();
                double g = (double)livingEntity.getDimensions(pose2).height;
                int j = Mth.ceil(e - (double)mutableBlockPos.getY() + g);
                double h = DismountHelper.findCeilingFrom(mutableBlockPos, j, (blockPosx) -> {
                    return this.level().getBlockState(blockPosx).getCollisionShape(this.level(), blockPosx);
                });
                if (e + g <= h) {
                    livingEntity.setPose(pose2);
                    break;
                }
            }

            return super.getDismountLocationForPassenger(livingEntity);
        }
    }

    public boolean hurt(DamageSource damageSource, float f) {
        if (!this.level().isClientSide && !this.isRemoved()) {
            if (this.isInvulnerableTo(damageSource)) {
                return false;
            } else {
                this.setHurtDir(-this.getHurtDir());
                this.setHurtTime(10);
                this.markHurt();
                this.setDamage(this.getDamage() + f * 10.0F);
                this.gameEvent(GameEvent.ENTITY_DAMAGE, damageSource.getEntity());
                boolean bl = damageSource.getEntity() instanceof Player && ((Player)damageSource.getEntity()).getAbilities().instabuild;
                if (bl || this.getDamage() > 40.0F) {
                    this.ejectPassengers();
                    if (bl && !this.hasCustomName()) {
                        this.discard();
                    } else {
                        this.destroy(damageSource);
                    }
                }

                return true;
            }
        } else {
            return true;
        }
    }

    protected float getBlockSpeedFactor() {
        BlockState blockState = this.level().getBlockState(this.blockPosition());
        return blockState.is(BlockTags.RAILS) ? 1.0F : super.getBlockSpeedFactor();
    }

    public void destroy(DamageSource damageSource) {
        this.kill();
        if (this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            ItemStack itemStack = new ItemStack(this.getDropItem());
            if (this.hasCustomName()) {
                itemStack.setHoverName(this.getCustomName());
            }

            this.spawnAtLocation(itemStack);
        }

    }

    abstract Item getDropItem();

    public void animateHurt(float f) {
        this.setHurtDir(-this.getHurtDir());
        this.setHurtTime(10);
        this.setDamage(this.getDamage() + this.getDamage() * 10.0F);
    }

    public boolean isPickable() {
        return !this.isRemoved();
    }

    private static Pair<Vec3i, Vec3i> exits(RailShape railShape) {
        return (Pair)EXITS.get(railShape);
    }

    public Direction getMotionDirection() {
        return this.flipped ? this.getDirection().getOpposite().getClockWise() : this.getDirection().getClockWise();
    }

    public void tick() {
        if (this.getHurtTime() > 0) {
            this.setHurtTime(this.getHurtTime() - 1);
        }

        if (this.getDamage() > 0.0F) {
            this.setDamage(this.getDamage() - 1.0F);
        }

        this.checkBelowWorld();
        this.handleNetherPortal();
        if (this.level().isClientSide) {
            if (this.lerpSteps > 0) {
                this.lerpPositionAndRotationStep(this.lerpSteps, this.lerpX, this.lerpY, this.lerpZ, this.lerpYRot, this.lerpXRot);
                --this.lerpSteps;
            } else {
                this.reapplyPosition();
                this.setRot(this.getYRot(), this.getXRot());
            }

        } else {
            if (!this.isNoGravity()) {
                double d = this.isInWater() ? -0.005 : -0.04;
                this.setDeltaMovement(this.getDeltaMovement().add(0.0, d, 0.0));
            }

            int i = Mth.floor(this.getX());
            int j = Mth.floor(this.getY());
            int k = Mth.floor(this.getZ());
            if (this.level().getBlockState(new BlockPos(i, j - 1, k)).is(BlockTags.RAILS)) {
                --j;
            }

            BlockPos blockPos = new BlockPos(i, j, k);
            BlockState blockState = this.level().getBlockState(blockPos);
            this.onRails = BaseRailBlock.isRail(blockState);
            if (this.onRails) {
                this.moveAlongTrack(blockPos, blockState);
                if (blockState.is(Blocks.ACTIVATOR_RAIL)) {
                    this.activateMinecart(i, j, k, (Boolean)blockState.getValue(PoweredRailBlock.POWERED));
                }
            } else {
                this.comeOffTrack();
            }

            this.checkInsideBlocks();
            this.setXRot(0.0F);
            double e = this.xo - this.getX();
            double f = this.zo - this.getZ();
            if (e * e + f * f > 0.001) {
                this.setYRot((float)(Mth.atan2(f, e) * 180.0 / Math.PI));
                if (this.flipped) {
                    this.setYRot(this.getYRot() + 180.0F);
                }
            }

            double g = (double)Mth.wrapDegrees(this.getYRot() - this.yRotO);
            if (g < -170.0 || g >= 170.0) {
                this.setYRot(this.getYRot() + 180.0F);
                this.flipped = !this.flipped;
            }

            this.setRot(this.getYRot(), this.getXRot());
            if (this.getMinecartType() == AbstractMinecart.Type.RIDEABLE && this.getDeltaMovement().horizontalDistanceSqr() > 0.01) {
                List<Entity> list = this.level().getEntities((Entity)this, this.getBoundingBox().inflate(0.20000000298023224, 0.0, 0.20000000298023224), EntitySelector.pushableBy(this));
                if (!list.isEmpty()) {
                    Iterator var17 = list.iterator();

                    label92:
                    while(true) {
                        while(true) {
                            if (!var17.hasNext()) {
                                break label92;
                            }

                            Entity entity = (Entity)var17.next();
                            if (!(entity instanceof Player) && !(entity instanceof IronGolem) && !(entity instanceof AbstractMinecart) && !this.isVehicle() && !entity.isPassenger()) {
                                entity.startRiding(this);
                            } else {
                                entity.push(this);
                            }
                        }
                    }
                }
            } else {
                Iterator var12 = this.level().getEntities(this, this.getBoundingBox().inflate(0.20000000298023224, 0.0, 0.20000000298023224)).iterator();

                while(var12.hasNext()) {
                    Entity entity2 = (Entity)var12.next();
                    if (!this.hasPassenger(entity2) && entity2.isPushable() && entity2 instanceof AbstractMinecart) {
                        entity2.push(this);
                    }
                }
            }

            this.updateInWaterStateAndDoFluidPushing();
            if (this.isInLava()) {
                this.lavaHurt();
                this.fallDistance *= 0.5F;
            }

            this.firstTick = false;
        }
    }

    protected double getMaxSpeed() {
        return (this.isInWater() ? 4.0 : 8.0) / 20.0;
    }

    public void activateMinecart(int i, int j, int k, boolean bl) {
    }

    protected void comeOffTrack() {
        double d = this.getMaxSpeed();
        Vec3 vec3 = this.getDeltaMovement();
        this.setDeltaMovement(Mth.clamp(vec3.x, -d, d), vec3.y, Mth.clamp(vec3.z, -d, d));
        if (this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
        }

        this.move(MoverType.SELF, this.getDeltaMovement());
        if (!this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.95));
        }

    }

    protected void moveAlongTrack(BlockPos blockPos, BlockState blockState) {
        this.resetFallDistance();
        double d = this.getX();
        double e = this.getY();
        double f = this.getZ();
        Vec3 vec3 = this.getPos(d, e, f);
        e = (double)blockPos.getY();
        boolean bl = false;
        boolean bl2 = false;
        if (blockState.is(Blocks.POWERED_RAIL)) {
            bl = (Boolean)blockState.getValue(PoweredRailBlock.POWERED);
            bl2 = !bl;
        }

        double g = 0.0078125;
        if (this.isInWater()) {
            g *= 0.2;
        }

        Vec3 vec32 = this.getDeltaMovement();
        RailShape railShape = (RailShape)blockState.getValue(((BaseRailBlock)blockState.getBlock()).getShapeProperty());
        switch (railShape) {
            case ASCENDING_EAST:
                this.setDeltaMovement(vec32.add(-g, 0.0, 0.0));
                ++e;
                break;
            case ASCENDING_WEST:
                this.setDeltaMovement(vec32.add(g, 0.0, 0.0));
                ++e;
                break;
            case ASCENDING_NORTH:
                this.setDeltaMovement(vec32.add(0.0, 0.0, g));
                ++e;
                break;
            case ASCENDING_SOUTH:
                this.setDeltaMovement(vec32.add(0.0, 0.0, -g));
                ++e;
        }

        vec32 = this.getDeltaMovement();
        Pair<Vec3i, Vec3i> pair = exits(railShape);
        Vec3i vec3i = (Vec3i)pair.getFirst();
        Vec3i vec3i2 = (Vec3i)pair.getSecond();
        double h = (double)(vec3i2.getX() - vec3i.getX());
        double i = (double)(vec3i2.getZ() - vec3i.getZ());
        double j = Math.sqrt(h * h + i * i);
        double k = vec32.x * h + vec32.z * i;
        if (k < 0.0) {
            h = -h;
            i = -i;
        }

        double l = Math.min(2.0, vec32.horizontalDistance());
        vec32 = new Vec3(l * h / j, vec32.y, l * i / j);
        this.setDeltaMovement(vec32);
        Entity entity = this.getFirstPassenger();
        if (entity instanceof Player) {
            Vec3 vec33 = entity.getDeltaMovement();
            double m = vec33.horizontalDistanceSqr();
            double n = this.getDeltaMovement().horizontalDistanceSqr();
            if (m > 1.0E-4 && n < 0.01) {
                this.setDeltaMovement(this.getDeltaMovement().add(vec33.x * 0.1, 0.0, vec33.z * 0.1));
                bl2 = false;
            }
        }

        double p;
        if (bl2) {
            p = this.getDeltaMovement().horizontalDistance();
            if (p < 0.03) {
                this.setDeltaMovement(Vec3.ZERO);
            } else {
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.5, 0.0, 0.5));
            }
        }

        p = (double)blockPos.getX() + 0.5 + (double)vec3i.getX() * 0.5;
        double q = (double)blockPos.getZ() + 0.5 + (double)vec3i.getZ() * 0.5;
        double r = (double)blockPos.getX() + 0.5 + (double)vec3i2.getX() * 0.5;
        double s = (double)blockPos.getZ() + 0.5 + (double)vec3i2.getZ() * 0.5;
        h = r - p;
        i = s - q;
        double x;
        double v;
        double w;
        if (h == 0.0) {
            x = f - (double)blockPos.getZ();
        } else if (i == 0.0) {
            x = d - (double)blockPos.getX();
        } else {
            v = d - p;
            w = f - q;
            x = (v * h + w * i) * 2.0;
        }

        d = p + h * x;
        f = q + i * x;
        this.setPos(d, e, f);
        v = this.isVehicle() ? 0.75 : 1.0;
        w = this.getMaxSpeed();
        vec32 = this.getDeltaMovement();
        this.move(MoverType.SELF, new Vec3(Mth.clamp(v * vec32.x, -w, w), 0.0, Mth.clamp(v * vec32.z, -w, w)));
        if (vec3i.getY() != 0 && Mth.floor(this.getX()) - blockPos.getX() == vec3i.getX() && Mth.floor(this.getZ()) - blockPos.getZ() == vec3i.getZ()) {
            this.setPos(this.getX(), this.getY() + (double)vec3i.getY(), this.getZ());
        } else if (vec3i2.getY() != 0 && Mth.floor(this.getX()) - blockPos.getX() == vec3i2.getX() && Mth.floor(this.getZ()) - blockPos.getZ() == vec3i2.getZ()) {
            this.setPos(this.getX(), this.getY() + (double)vec3i2.getY(), this.getZ());
        }

        this.applyNaturalSlowdown();
        Vec3 vec34 = this.getPos(this.getX(), this.getY(), this.getZ());
        Vec3 vec37;
        double fb;
        if (vec34 != null && vec3 != null) {
            double ab = (vec3.y - vec34.y) * 0.05;
            vec37 = this.getDeltaMovement();
            fb = vec37.horizontalDistance();
            if (fb > 0.0) {
                this.setDeltaMovement(vec37.multiply((fb + ab) / fb, 1.0, (fb + ab) / fb));
            }

            this.setPos(this.getX(), vec34.y, this.getZ());
        }

        int cb = Mth.floor(this.getX());
        int db = Mth.floor(this.getZ());
        if (cb != blockPos.getX() || db != blockPos.getZ()) {
            vec37 = this.getDeltaMovement();
            fb = vec37.horizontalDistance();
            this.setDeltaMovement(fb * (double)(cb - blockPos.getX()), vec37.y, fb * (double)(db - blockPos.getZ()));
        }

        if (bl) {
            vec37 = this.getDeltaMovement();
            fb = vec37.horizontalDistance();
            if (fb > 0.01) {
                double gb = 0.06;
                this.setDeltaMovement(vec37.add(vec37.x / fb * 0.06, 0.0, vec37.z / fb * 0.06));
            } else {
                Vec3 vec38 = this.getDeltaMovement();
                double hb = vec38.x;
                double ib = vec38.z;
                if (railShape == RailShape.EAST_WEST) {
                    if (this.isRedstoneConductor(blockPos.west())) {
                        hb = 0.02;
                    } else if (this.isRedstoneConductor(blockPos.east())) {
                        hb = -0.02;
                    }
                } else {
                    if (railShape != RailShape.NORTH_SOUTH) {
                        return;
                    }

                    if (this.isRedstoneConductor(blockPos.north())) {
                        ib = 0.02;
                    } else if (this.isRedstoneConductor(blockPos.south())) {
                        ib = -0.02;
                    }
                }

                this.setDeltaMovement(hb, vec38.y, ib);
            }
        }

    }

    public boolean isOnRails() {
        return this.onRails;
    }

    private boolean isRedstoneConductor(BlockPos blockPos) {
        return this.level().getBlockState(blockPos).isRedstoneConductor(this.level(), blockPos);
    }

    protected void applyNaturalSlowdown() {
        double d = this.isVehicle() ? 0.997 : 0.96;
        Vec3 vec3 = this.getDeltaMovement();
        vec3 = vec3.multiply(d, 0.0, d);
        if (this.isInWater()) {
            vec3 = vec3.scale(0.949999988079071);
        }

        this.setDeltaMovement(vec3);
    }

    @Nullable
    public Vec3 getPosOffs(double d, double e, double f, double g) {
        int i = Mth.floor(d);
        int j = Mth.floor(e);
        int k = Mth.floor(f);
        if (this.level().getBlockState(new BlockPos(i, j - 1, k)).is(BlockTags.RAILS)) {
            --j;
        }

        BlockState blockState = this.level().getBlockState(new BlockPos(i, j, k));
        if (BaseRailBlock.isRail(blockState)) {
            RailShape railShape = (RailShape)blockState.getValue(((BaseRailBlock)blockState.getBlock()).getShapeProperty());
            e = (double)j;
            if (railShape.isAscending()) {
                e = (double)(j + 1);
            }

            Pair<Vec3i, Vec3i> pair = exits(railShape);
            Vec3i vec3i = (Vec3i)pair.getFirst();
            Vec3i vec3i2 = (Vec3i)pair.getSecond();
            double h = (double)(vec3i2.getX() - vec3i.getX());
            double l = (double)(vec3i2.getZ() - vec3i.getZ());
            double m = Math.sqrt(h * h + l * l);
            h /= m;
            l /= m;
            d += h * g;
            f += l * g;
            if (vec3i.getY() != 0 && Mth.floor(d) - i == vec3i.getX() && Mth.floor(f) - k == vec3i.getZ()) {
                e += (double)vec3i.getY();
            } else if (vec3i2.getY() != 0 && Mth.floor(d) - i == vec3i2.getX() && Mth.floor(f) - k == vec3i2.getZ()) {
                e += (double)vec3i2.getY();
            }

            return this.getPos(d, e, f);
        } else {
            return null;
        }
    }

    @Nullable
    public Vec3 getPos(double d, double e, double f) {
        int i = Mth.floor(d);
        int j = Mth.floor(e);
        int k = Mth.floor(f);
        if (this.level().getBlockState(new BlockPos(i, j - 1, k)).is(BlockTags.RAILS)) {
            --j;
        }

        BlockState blockState = this.level().getBlockState(new BlockPos(i, j, k));
        if (BaseRailBlock.isRail(blockState)) {
            RailShape railShape = (RailShape)blockState.getValue(((BaseRailBlock)blockState.getBlock()).getShapeProperty());
            Pair<Vec3i, Vec3i> pair = exits(railShape);
            Vec3i vec3i = (Vec3i)pair.getFirst();
            Vec3i vec3i2 = (Vec3i)pair.getSecond();
            double g = (double)i + 0.5 + (double)vec3i.getX() * 0.5;
            double h = (double)j + 0.0625 + (double)vec3i.getY() * 0.5;
            double l = (double)k + 0.5 + (double)vec3i.getZ() * 0.5;
            double m = (double)i + 0.5 + (double)vec3i2.getX() * 0.5;
            double n = (double)j + 0.0625 + (double)vec3i2.getY() * 0.5;
            double o = (double)k + 0.5 + (double)vec3i2.getZ() * 0.5;
            double p = m - g;
            double q = (n - h) * 2.0;
            double r = o - l;
            double w;
            if (p == 0.0) {
                w = f - (double)k;
            } else if (r == 0.0) {
                w = d - (double)i;
            } else {
                double u = d - g;
                double v = f - l;
                w = (u * p + v * r) * 2.0;
            }

            d = g + p * w;
            e = h + q * w;
            f = l + r * w;
            if (q < 0.0) {
                ++e;
            } else if (q > 0.0) {
                e += 0.5;
            }

            return new Vec3(d, e, f);
        } else {
            return null;
        }
    }

    public AABB getBoundingBoxForCulling() {
        AABB aABB = this.getBoundingBox();
        return this.hasCustomDisplay() ? aABB.inflate((double)Math.abs(this.getDisplayOffset()) / 16.0) : aABB;
    }

    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        if (compoundTag.getBoolean("CustomDisplayTile")) {
            this.setDisplayBlockState(NbtUtils.readBlockState(this.level().holderLookup(Registries.BLOCK), compoundTag.getCompound("DisplayState")));
            this.setDisplayOffset(compoundTag.getInt("DisplayOffset"));
        }

    }

    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        if (this.hasCustomDisplay()) {
            compoundTag.putBoolean("CustomDisplayTile", true);
            compoundTag.put("DisplayState", NbtUtils.writeBlockState(this.getDisplayBlockState()));
            compoundTag.putInt("DisplayOffset", this.getDisplayOffset());
        }

    }

    public void push(Entity entity) {
        if (!this.level().isClientSide) {
            if (!entity.noPhysics && !this.noPhysics) {
                if (!this.hasPassenger(entity)) {
                    double d = entity.getX() - this.getX();
                    double e = entity.getZ() - this.getZ();
                    double f = d * d + e * e;
                    if (f >= 9.999999747378752E-5) {
                        f = Math.sqrt(f);
                        d /= f;
                        e /= f;
                        double g = 1.0 / f;
                        if (g > 1.0) {
                            g = 1.0;
                        }

                        d *= g;
                        e *= g;
                        d *= 0.10000000149011612;
                        e *= 0.10000000149011612;
                        d *= 0.5;
                        e *= 0.5;
                        if (entity instanceof AbstractMinecart) {
                            double h = entity.getX() - this.getX();
                            double i = entity.getZ() - this.getZ();
                            Vec3 vec3 = (new Vec3(h, 0.0, i)).normalize();
                            Vec3 vec32 = (new Vec3((double)Mth.cos(this.getYRot() * 0.017453292F), 0.0, (double)Mth.sin(this.getYRot() * 0.017453292F))).normalize();
                            double j = Math.abs(vec3.dot(vec32));
                            if (j < 0.800000011920929) {
                                return;
                            }

                            Vec3 vec33 = this.getDeltaMovement();
                            Vec3 vec34 = entity.getDeltaMovement();
                            if (((AbstractMinecart)entity).getMinecartType() == AbstractMinecart.Type.FURNACE && this.getMinecartType() != AbstractMinecart.Type.FURNACE) {
                                this.setDeltaMovement(vec33.multiply(0.2, 1.0, 0.2));
                                this.push(vec34.x - d, 0.0, vec34.z - e);
                                entity.setDeltaMovement(vec34.multiply(0.95, 1.0, 0.95));
                            } else if (((AbstractMinecart)entity).getMinecartType() != AbstractMinecart.Type.FURNACE && this.getMinecartType() == AbstractMinecart.Type.FURNACE) {
                                entity.setDeltaMovement(vec34.multiply(0.2, 1.0, 0.2));
                                entity.push(vec33.x + d, 0.0, vec33.z + e);
                                this.setDeltaMovement(vec33.multiply(0.95, 1.0, 0.95));
                            } else {
                                double k = (vec34.x + vec33.x) / 2.0;
                                double l = (vec34.z + vec33.z) / 2.0;
                                this.setDeltaMovement(vec33.multiply(0.2, 1.0, 0.2));
                                this.push(k - d, 0.0, l - e);
                                entity.setDeltaMovement(vec34.multiply(0.2, 1.0, 0.2));
                                entity.push(k + d, 0.0, l + e);
                            }
                        } else {
                            this.push(-d, 0.0, -e);
                            entity.push(d / 4.0, 0.0, e / 4.0);
                        }
                    }

                }
            }
        }
    }

    public void lerpTo(double d, double e, double f, float g, float h, int i) {
        this.lerpX = d;
        this.lerpY = e;
        this.lerpZ = f;
        this.lerpYRot = (double)g;
        this.lerpXRot = (double)h;
        this.lerpSteps = i + 2;
        this.setDeltaMovement(this.targetDeltaMovement);
    }

    public double lerpTargetX() {
        return this.lerpSteps > 0 ? this.lerpX : this.getX();
    }

    public double lerpTargetY() {
        return this.lerpSteps > 0 ? this.lerpY : this.getY();
    }

    public double lerpTargetZ() {
        return this.lerpSteps > 0 ? this.lerpZ : this.getZ();
    }

    public float lerpTargetXRot() {
        return this.lerpSteps > 0 ? (float)this.lerpXRot : this.getXRot();
    }

    public float lerpTargetYRot() {
        return this.lerpSteps > 0 ? (float)this.lerpYRot : this.getYRot();
    }

    public void lerpMotion(double d, double e, double f) {
        this.targetDeltaMovement = new Vec3(d, e, f);
        this.setDeltaMovement(this.targetDeltaMovement);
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

    public void setHurtDir(int i) {
        this.entityData.set(DATA_ID_HURTDIR, i);
    }

    public int getHurtDir() {
        return (Integer)this.entityData.get(DATA_ID_HURTDIR);
    }

    public abstract Type getMinecartType();

    public BlockState getDisplayBlockState() {
        return !this.hasCustomDisplay() ? this.getDefaultDisplayBlockState() : Block.stateById((Integer)this.getEntityData().get(DATA_ID_DISPLAY_BLOCK));
    }

    public BlockState getDefaultDisplayBlockState() {
        return Blocks.AIR.defaultBlockState();
    }

    public int getDisplayOffset() {
        return !this.hasCustomDisplay() ? this.getDefaultDisplayOffset() : (Integer)this.getEntityData().get(DATA_ID_DISPLAY_OFFSET);
    }

    public int getDefaultDisplayOffset() {
        return 6;
    }

    public void setDisplayBlockState(BlockState blockState) {
        this.getEntityData().set(DATA_ID_DISPLAY_BLOCK, Block.getId(blockState));
        this.setCustomDisplay(true);
    }

    public void setDisplayOffset(int i) {
        this.getEntityData().set(DATA_ID_DISPLAY_OFFSET, i);
        this.setCustomDisplay(true);
    }

    public boolean hasCustomDisplay() {
        return (Boolean)this.getEntityData().get(DATA_ID_CUSTOM_DISPLAY);
    }

    public void setCustomDisplay(boolean bl) {
        this.getEntityData().set(DATA_ID_CUSTOM_DISPLAY, bl);
    }

    public ItemStack getPickResult() {
        Item item6;
        switch (this.getMinecartType()) {
            case FURNACE:
                item6 = Items.FURNACE_MINECART;
                break;
            case CHEST:
                item6 = Items.CHEST_MINECART;
                break;
            case TNT:
                item6 = Items.TNT_MINECART;
                break;
            case HOPPER:
                item6 = Items.HOPPER_MINECART;
                break;
            case COMMAND_BLOCK:
                item6 = Items.COMMAND_BLOCK_MINECART;
                break;
            default:
                item6 = Items.MINECART;
        }

        return new ItemStack(item6);
    }

    static {
        DATA_ID_HURT = SynchedEntityData.defineId(AbstractMinecart.class, EntityDataSerializers.INT);
        DATA_ID_HURTDIR = SynchedEntityData.defineId(AbstractMinecart.class, EntityDataSerializers.INT);
        DATA_ID_DAMAGE = SynchedEntityData.defineId(AbstractMinecart.class, EntityDataSerializers.FLOAT);
        DATA_ID_DISPLAY_BLOCK = SynchedEntityData.defineId(AbstractMinecart.class, EntityDataSerializers.INT);
        DATA_ID_DISPLAY_OFFSET = SynchedEntityData.defineId(AbstractMinecart.class, EntityDataSerializers.INT);
        DATA_ID_CUSTOM_DISPLAY = SynchedEntityData.defineId(AbstractMinecart.class, EntityDataSerializers.BOOLEAN);
        POSE_DISMOUNT_HEIGHTS = ImmutableMap.of(Pose.STANDING, ImmutableList.of(0, 1, -1), Pose.CROUCHING, ImmutableList.of(0, 1, -1), Pose.SWIMMING, ImmutableList.of(0, 1));
        EXITS = (Map)Util.make(Maps.newEnumMap(RailShape.class), (enumMap) -> {
            Vec3i vec3i = Direction.WEST.getNormal();
            Vec3i vec3i2 = Direction.EAST.getNormal();
            Vec3i vec3i3 = Direction.NORTH.getNormal();
            Vec3i vec3i4 = Direction.SOUTH.getNormal();
            Vec3i vec3i5 = vec3i.below();
            Vec3i vec3i6 = vec3i2.below();
            Vec3i vec3i7 = vec3i3.below();
            Vec3i vec3i8 = vec3i4.below();
            enumMap.put(RailShape.NORTH_SOUTH, Pair.of(vec3i3, vec3i4));
            enumMap.put(RailShape.EAST_WEST, Pair.of(vec3i, vec3i2));
            enumMap.put(RailShape.ASCENDING_EAST, Pair.of(vec3i5, vec3i2));
            enumMap.put(RailShape.ASCENDING_WEST, Pair.of(vec3i, vec3i6));
            enumMap.put(RailShape.ASCENDING_NORTH, Pair.of(vec3i3, vec3i8));
            enumMap.put(RailShape.ASCENDING_SOUTH, Pair.of(vec3i7, vec3i4));
            enumMap.put(RailShape.SOUTH_EAST, Pair.of(vec3i4, vec3i2));
            enumMap.put(RailShape.SOUTH_WEST, Pair.of(vec3i4, vec3i));
            enumMap.put(RailShape.NORTH_WEST, Pair.of(vec3i3, vec3i));
            enumMap.put(RailShape.NORTH_EAST, Pair.of(vec3i3, vec3i2));
        });
    }

    public static enum Type {
        RIDEABLE,
        CHEST,
        FURNACE,
        TNT,
        SPAWNER,
        HOPPER,
        COMMAND_BLOCK;
    }
}

