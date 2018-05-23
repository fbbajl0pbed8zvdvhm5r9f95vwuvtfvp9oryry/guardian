package net.minecraft.entity.living.mob.passive.animal;

import com.google.common.collect.Sets;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.TurtleEggBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.ai.control.MovementControl;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.GoToBlockGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathFinder;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.ai.pathing.TurtleNodeEvaluator;
import net.minecraft.entity.ai.pathing.WaterPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.structure.StructureBox;

public class TurtleEntity extends AnimalEntity {
    private static final DataAttribute<BlockPos> HOME_POS = SyncedData.registerSerializer(TurtleEntity.class, DataSerializers.BLOCK_POS);
    private static final DataAttribute<Boolean> HAS_EGG = SyncedData.registerSerializer(TurtleEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Boolean> DIGGING_SAND = SyncedData.registerSerializer(TurtleEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<BlockPos> TRAVEL_POS = SyncedData.registerSerializer(TurtleEntity.class, DataSerializers.BLOCK_POS);
    private static final DataAttribute<Boolean> LAND_BOUND = SyncedData.registerSerializer(TurtleEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Boolean> ACTIVELY_TRAVELING = SyncedData.registerSerializer(TurtleEntity.class, DataSerializers.BOOLEAN);
    private int sandDiggingCounter;
    public static final Predicate<Entity> BABY_TURTLE_ON_LAND_FILTER = new Predicate<Entity>() {
        public boolean test(@Nullable Entity entity) {
            return !(entity instanceof LivingEntity) ? false : ((LivingEntity)entity).isBaby() && !entity.isInWater();
        }
    };

    public TurtleEntity(World world) {
        super(EntityType.TURTLE, world);
        this.setSize(1.2F, 0.4F);
        this.movementControl = new TurtleEntity.TurtleMoveControl(this);
        this.spawnableBlock = Blocks.SAND;
        this.stepHeight = 1.0F;
    }

    public void setHomePos(BlockPos blockPos) {
        this.syncedData.set(HOME_POS, blockPos);
    }

    private BlockPos getHomePos() {
        return this.syncedData.get(HOME_POS);
    }

    private void setTravelPos(BlockPos blockPos) {
        this.syncedData.set(TRAVEL_POS, blockPos);
    }

    private BlockPos getTravelPos() {
        return this.syncedData.get(TRAVEL_POS);
    }

    public boolean hasEgg() {
        return this.syncedData.get(HAS_EGG);
    }

    private void setHasEgg(boolean bl) {
        this.syncedData.set(HAS_EGG, bl);
    }

    public boolean isDiggingSand() {
        return this.syncedData.get(DIGGING_SAND);
    }

    private void setDiggingSand(boolean bl) {
        this.sandDiggingCounter = bl ? 1 : 0;
        this.syncedData.set(DIGGING_SAND, bl);
    }

    private boolean isLandBound() {
        return this.syncedData.get(LAND_BOUND);
    }

    private void setLandBound(boolean bl) {
        this.syncedData.set(LAND_BOUND, bl);
    }

    private boolean isActivelyTraveling() {
        return this.syncedData.get(ACTIVELY_TRAVELING);
    }

    private void setActivelyTraveling(boolean bl) {
        this.syncedData.set(ACTIVELY_TRAVELING, bl);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(HOME_POS, BlockPos.ORIGIN);
        this.syncedData.register(HAS_EGG, false);
        this.syncedData.register(TRAVEL_POS, BlockPos.ORIGIN);
        this.syncedData.register(LAND_BOUND, false);
        this.syncedData.register(ACTIVELY_TRAVELING, false);
        this.syncedData.register(DIGGING_SAND, false);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("HomePosX", this.getHomePos().getX());
        nbtCompound.putInt("HomePosY", this.getHomePos().getY());
        nbtCompound.putInt("HomePosZ", this.getHomePos().getZ());
        nbtCompound.putBoolean("HasEgg", this.hasEgg());
        nbtCompound.putInt("TravelPosX", this.getTravelPos().getX());
        nbtCompound.putInt("TravelPosY", this.getTravelPos().getY());
        nbtCompound.putInt("TravelPosZ", this.getTravelPos().getZ());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        int i = nbtCompound.getInt("HomePosX");
        int j = nbtCompound.getInt("HomePosY");
        int k = nbtCompound.getInt("HomePosZ");
        this.setHomePos(new BlockPos(i, j, k));
        super.readCustomNbt(nbtCompound);
        this.setHasEgg(nbtCompound.getBoolean("HasEgg"));
        int l = nbtCompound.getInt("TravelPosX");
        int m = nbtCompound.getInt("TravelPosY");
        int n = nbtCompound.getInt("TravelPosZ");
        this.setTravelPos(new BlockPos(l, m, n));
    }

    @Nullable
    @Override
    public EntityData initialize(LocalDifficulty localDifficulty, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound) {
        this.setHomePos(new BlockPos(this.x, this.y, this.z));
        this.setTravelPos(BlockPos.ORIGIN);
        return super.initialize(localDifficulty, entityData, nbtCompound);
    }

    @Override
    public boolean m_73413713(WorldAccess worldAccess) {
        BlockPos blockPos = new BlockPos(this.x, this.getShape().minY, this.z);
        return blockPos.getY() < worldAccess.getSeaLevel() + 4 && super.m_73413713(worldAccess);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new TurtleEntity.TurtleEscapeDangerGoal(this, 1.2));
        this.goalSelector.addGoal(1, new TurtleEntity.MateGoal(this, 1.0));
        this.goalSelector.addGoal(1, new TurtleEntity.LayEggGoal(this, 1.0));
        this.goalSelector.addGoal(2, new TurtleEntity.TemptGoal(this, 1.1, Blocks.SEA_GRASS.asItem()));
        this.goalSelector.addGoal(3, new TurtleEntity.WanderInWaterGoal(this, 1.0));
        this.goalSelector.addGoal(4, new TurtleEntity.GoHomeGoal(this, 1.0));
        this.goalSelector.addGoal(7, new TurtleEntity.TravelGoal(this, 1.0));
        this.goalSelector.addGoal(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(9, new TurtleEntity.WanderOnLandGoal(this, 1.0, 100));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(30.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.25);
    }

    @Override
    public boolean hasLiquidCollision() {
        return false;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public MobType getMobType() {
        return MobType.WATER;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return !this.isInWater() && this.onGround && !this.isBaby() ? SoundEvents.ENTITY_TURTLE_AMBIENT_LAND : super.getAmbientSound();
    }

    @Override
    protected void playSwimSound(float f) {
        super.playSwimSound(f * 1.5F);
    }

    @Override
    protected SoundEvent getSwimSound() {
        return SoundEvents.ENTITY_TURTLE_SWIM;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return this.isBaby() ? SoundEvents.ENTITY_TURTLE_HURT_BABY : SoundEvents.ENTITY_TURTLE_HURT;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return this.isBaby() ? SoundEvents.ENTITY_TURTLE_DEATH_BABY : SoundEvents.ENTITY_TURTLE_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos blockPos, BlockState blockState) {
        SoundEvent soundEvent = this.isBaby() ? SoundEvents.ENTITY_TURTLE_SHAMBLE_BABY : SoundEvents.ENTITY_TURTLE_SHAMBLE;
        this.playSound(soundEvent, 0.15F, 1.0F);
    }

    @Override
    public boolean canEat() {
        return super.canEat() && !this.hasEgg();
    }

    @Override
    protected float calculateNextStepSoundDistance() {
        return this.distanceMoved + 0.15F;
    }

    @Override
    public void setAgeSize(boolean bl) {
        this.resizeBounds(bl ? 0.3F : 1.0F);
    }

    @Override
    protected PathNavigation createNavigation(World world) {
        return new TurtleEntity.TurtleSwimNavigation(this, world);
    }

    @Nullable
    @Override
    public PassiveEntity makeChild(PassiveEntity passiveEntity) {
        return new TurtleEntity(this.world);
    }

    @Override
    public boolean isBreedingItem(ItemStack itemStack) {
        return itemStack.getItem() == Blocks.SEA_GRASS.asItem();
    }

    @Override
    public float getPathfindingFavor(BlockPos blockPos, WorldView worldView) {
        return !this.isLandBound() && worldView.getFluidState(blockPos).is(FluidTags.WATER) ? 10.0F : super.getPathfindingFavor(blockPos, worldView);
    }

    @Override
    public void mobTick() {
        super.mobTick();
        if (this.isDiggingSand() && this.sandDiggingCounter >= 1 && this.sandDiggingCounter % 5 == 0) {
            BlockPos blockPos = new BlockPos(this);
            if (this.world.getBlockState(blockPos.down()).getBlock() == Blocks.SAND) {
                this.world.doEvent(2001, blockPos, Block.serialize(Blocks.SAND.defaultState()));
            }
        }
    }

    @Override
    protected void onGrowUp() {
        super.onGrowUp();
        this.dropItem(Items.SCUTE, 1);
    }

    @Override
    public void moveRelative(float f, float g, float h) {
        if (this.isLocallyControlled() && this.isInWater()) {
            this.updateVelocity(f, g, h, 0.1F);
            this.move(MoverType.SELF, this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.9F;
            this.velocityY *= 0.9F;
            this.velocityZ *= 0.9F;
            if (this.getAttackTarget() == null && (!this.isLandBound() || !(this.getSquaredDistanceTo(this.getHomePos()) < 400.0))) {
                this.velocityY -= 0.005;
            }
        } else {
            super.moveRelative(f, g, h);
        }
    }

    @Override
    public boolean isTameable(PlayerEntity playerEntity) {
        return false;
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.TURTLE;
    }

    @Override
    public void struckByLightning(LightningBoltEntity lightningBoltEntity) {
        this.takeDamage(DamageSource.LIGHTNING_BOLT, Float.MAX_VALUE);
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (damageSource == DamageSource.LIGHTNING_BOLT) {
            this.dropItem(new ItemStack(Items.BOWL, 1), 0.0F);
        }
    }

    protected boolean m_49993813() {
        Path path = this.getNavigation().getPath();
        if (path != null) {
            PathNode pathNode = path.getDebugTarget();
            if (pathNode != null) {
                double d = this.squaredDistanceTo(pathNode.x, pathNode.y, pathNode.z);
                if (d < 64.0) {
                    return true;
                }
            }
        }

        return false;
    }

    static class GoHomeGoal extends Goal {
        private final TurtleEntity turtle;
        private final double speed;
        private boolean noPath;
        private int homeReachingTryTicks;

        GoHomeGoal(TurtleEntity turtleEntity, double d) {
            this.turtle = turtleEntity;
            this.speed = d;
        }

        @Override
        public boolean canStart() {
            if (this.turtle.isBaby()) {
                return false;
            } else if (this.turtle.hasEgg()) {
                return true;
            } else {
                return this.turtle.getRandom().nextInt(700) != 0 ? false : this.turtle.getSquaredDistanceTo(this.turtle.getHomePos()) >= 4096.0;
            }
        }

        @Override
        public void start() {
            this.turtle.setLandBound(true);
            this.noPath = false;
            this.homeReachingTryTicks = 0;
        }

        @Override
        public void stop() {
            this.turtle.setLandBound(false);
        }

        @Override
        public boolean shouldContinue() {
            return this.turtle.getSquaredDistanceTo(this.turtle.getHomePos()) >= 49.0 && !this.noPath && this.homeReachingTryTicks <= 600;
        }

        @Override
        public void tick() {
            BlockPos blockPos = this.turtle.getHomePos();
            boolean bl = this.turtle.getSquaredDistanceTo(blockPos) <= 256.0;
            if (bl) {
                this.homeReachingTryTicks++;
            }

            if (this.turtle.m_49993813() || this.turtle.getNavigation().isDone()) {
                Vec3d vec3d = TargetFinder.getTarget(this.turtle, 16, 3, new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ()), (float) (Math.PI / 10));
                if (vec3d == null) {
                    vec3d = TargetFinder.getTargetAwayFromPosition(this.turtle, 8, 7, new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
                }

                if (vec3d != null && !bl && this.turtle.world.getBlockState(new BlockPos(vec3d)).getBlock() != Blocks.WATER) {
                    vec3d = TargetFinder.getTargetAwayFromPosition(this.turtle, 16, 5, new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
                }

                if (vec3d == null) {
                    this.noPath = true;
                    return;
                }

                this.turtle.getNavigation().moveTo(vec3d.x, vec3d.y, vec3d.z, this.speed);
            }
        }
    }

    static class LayEggGoal extends GoToBlockGoal {
        private final TurtleEntity turtle;

        LayEggGoal(TurtleEntity turtleEntity, double d) {
            super(turtleEntity, d, 16);
            this.turtle = turtleEntity;
        }

        @Override
        public boolean canStart() {
            return this.turtle.hasEgg() && this.turtle.getSquaredDistanceTo(this.turtle.getHomePos()) < 81.0 ? super.canStart() : false;
        }

        @Override
        public boolean shouldContinue() {
            return super.shouldContinue() && this.turtle.hasEgg() && this.turtle.getSquaredDistanceTo(this.turtle.getHomePos()) < 81.0;
        }

        @Override
        public void tick() {
            super.tick();
            BlockPos blockPos = new BlockPos(this.turtle);
            if (!this.turtle.isInWater() && this.hasReachedTarget()) {
                if (this.turtle.sandDiggingCounter < 1) {
                    this.turtle.setDiggingSand(true);
                } else if (this.turtle.sandDiggingCounter > 200) {
                    World world = this.turtle.world;
                    world.playSound(null, blockPos, SoundEvents.ENTITY_TURTLE_LAY_EGG, SoundCategory.BLOCKS, 0.3F, 0.9F + world.random.nextFloat() * 0.2F);
                    world.setBlockState(this.target.up(), Blocks.TURTLE_EGG.defaultState().set(TurtleEggBlock.EGGS, this.turtle.random.nextInt(4) + 1), 3);
                    this.turtle.setHasEgg(false);
                    this.turtle.setDiggingSand(false);
                    this.turtle.setLoveTicks(600);
                }

                if (this.turtle.isDiggingSand()) {
                    this.turtle.sandDiggingCounter++;
                }
            }
        }

        @Override
        protected boolean isValidTarget(WorldView worldView, BlockPos blockPos) {
            if (!worldView.isAir(blockPos.up())) {
                return false;
            }

            Block block = worldView.getBlockState(blockPos).getBlock();
            return block == Blocks.SAND;
        }
    }

    static class MateGoal extends AnimalBreedGoal {
        private final TurtleEntity turtle;

        MateGoal(TurtleEntity turtleEntity, double d) {
            super(turtleEntity, d);
            this.turtle = turtleEntity;
        }

        @Override
        public boolean canStart() {
            return super.canStart() && !this.turtle.hasEgg();
        }

        @Override
        protected void breed() {
            ServerPlayerEntity serverPlayerEntity = this.animal.getLoveCausingPlayer();
            if (serverPlayerEntity == null && this.mate.getLoveCausingPlayer() != null) {
                serverPlayerEntity = this.mate.getLoveCausingPlayer();
            }

            if (serverPlayerEntity != null) {
                serverPlayerEntity.incrementStat(Stats.ANIMALS_BRED);
            }

            this.turtle.setHasEgg(true);
            this.animal.resetLoveTicks();
            this.mate.resetLoveTicks();
            Random random = this.animal.getRandom();
            if (this.world.getGameRules().getBoolean("doMobLoot")) {
                this.world.addEntity(new ExperienceOrbEntity(this.world, this.animal.x, this.animal.y, this.animal.z, random.nextInt(7) + 1));
            }
        }
    }

    static class TemptGoal extends Goal {
        private final TurtleEntity turtle;
        private final double speed;
        private PlayerEntity nearestPlayer;
        private int cooldown;
        private final Set<Item> food;

        TemptGoal(TurtleEntity turtleEntity, double d, Item item) {
            this.turtle = turtleEntity;
            this.speed = d;
            this.food = Sets.newHashSet(item);
            this.setControls(3);
        }

        @Override
        public boolean canStart() {
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            } else {
                this.nearestPlayer = this.turtle.world.getNearestPlayer(this.turtle, 10.0);
                return this.nearestPlayer == null
                    ? false
                    : this.isTempted(this.nearestPlayer.getItemInMainHand()) || this.isTempted(this.nearestPlayer.getItemInOffHand());
            }
        }

        private boolean isTempted(ItemStack itemStack) {
            return this.food.contains(itemStack.getItem());
        }

        @Override
        public boolean shouldContinue() {
            return this.canStart();
        }

        @Override
        public void stop() {
            this.nearestPlayer = null;
            this.turtle.getNavigation().stop();
            this.cooldown = 100;
        }

        @Override
        public void tick() {
            this.turtle.getLookControl().setLookatValues(this.nearestPlayer, this.turtle.getMaxHeadRotation() + 20, this.turtle.getLookPitchSpeed());
            if (this.turtle.squaredDistanceTo(this.nearestPlayer) < 6.25) {
                this.turtle.getNavigation().stop();
            } else {
                this.turtle.getNavigation().moveTo(this.nearestPlayer, this.speed);
            }
        }
    }

    static class TravelGoal extends Goal {
        private final TurtleEntity turtle;
        private final double speed;
        private boolean noPath;

        TravelGoal(TurtleEntity turtleEntity, double d) {
            this.turtle = turtleEntity;
            this.speed = d;
        }

        @Override
        public boolean canStart() {
            return !this.turtle.isLandBound() && !this.turtle.hasEgg() && (this.turtle.isInWater() || this.turtle.checkWaterState());
        }

        @Override
        public void start() {
            int i = 512;
            int j = 4;
            Random random = this.turtle.random;
            int k = random.nextInt(1025) - 512;
            int l = random.nextInt(9) - 4;
            int m = random.nextInt(1025) - 512;
            if (l + this.turtle.y > this.turtle.world.getSeaLevel() - 1) {
                l = 0;
            }

            BlockPos blockPos = new BlockPos(k + this.turtle.x, l + this.turtle.y, m + this.turtle.z);
            this.turtle.setTravelPos(blockPos);
            this.turtle.setActivelyTraveling(true);
            this.noPath = false;
        }

        @Override
        public void tick() {
            if (this.turtle.m_49993813() || this.turtle.getNavigation().isDone()) {
                BlockPos blockPos = this.turtle.getTravelPos();
                Vec3d vec3d = TargetFinder.getTarget(this.turtle, 16, 3, new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ()), (float) (Math.PI / 10));
                if (vec3d == null) {
                    vec3d = TargetFinder.getTargetAwayFromPosition(this.turtle, 8, 7, new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
                }

                if (vec3d != null) {
                    int i = MathHelper.floor(vec3d.x);
                    int j = MathHelper.floor(vec3d.z);
                    int k = 34;
                    StructureBox structureBox = new StructureBox(i - 34, 0, j - 34, i + 34, 0, j + 34);
                    if (!this.turtle.world.isAreaLoaded(structureBox)) {
                        vec3d = null;
                    }
                }

                if (vec3d == null) {
                    this.noPath = true;
                    return;
                }

                this.turtle.getNavigation().moveTo(vec3d.x, vec3d.y, vec3d.z, this.speed);
            }
        }

        @Override
        public boolean shouldContinue() {
            return this.turtle.getSquaredDistanceTo(this.turtle.getTravelPos()) >= 36.0
                && !this.noPath
                && !this.turtle.isLandBound()
                && !this.turtle.isInLove()
                && !this.turtle.hasEgg();
        }

        @Override
        public void stop() {
            this.turtle.setActivelyTraveling(false);
            super.stop();
        }
    }

    static class TurtleEscapeDangerGoal extends EscapeDangerGoal {
        TurtleEscapeDangerGoal(TurtleEntity turtleEntity, double d) {
            super(turtleEntity, d);
        }

        @Override
        public boolean canStart() {
            if (this.entity.getAttacker() == null && !this.entity.isOnFire()) {
                return false;
            } else {
                BlockPos blockPos = this.locateNearestWater(this.entity.world, this.entity, 7, 4);
                if (blockPos != null) {
                    this.targetX = blockPos.getX();
                    this.targetY = blockPos.getY();
                    this.targetZ = blockPos.getZ();
                    return true;
                } else {
                    return this.findTarget();
                }
            }
        }
    }

    static class TurtleMoveControl extends MovementControl {
        private final TurtleEntity turtle;

        TurtleMoveControl(TurtleEntity turtleEntity) {
            super(turtleEntity);
            this.turtle = turtleEntity;
        }

        private void updateVelocity() {
            if (this.turtle.isInWater()) {
                this.turtle.velocityY += 0.005;
                if (this.turtle.getSquaredDistanceTo(this.turtle.getHomePos()) > 256.0) {
                    this.turtle.setSpeed(Math.max(this.turtle.getSpeed() / 2.0F, 0.08F));
                }

                if (this.turtle.isBaby()) {
                    this.turtle.setSpeed(Math.max(this.turtle.getSpeed() / 3.0F, 0.06F));
                }
            } else if (this.turtle.onGround) {
                this.turtle.setSpeed(Math.max(this.turtle.getSpeed() / 2.0F, 0.06F));
            }
        }

        @Override
        public void tick() {
            this.updateVelocity();
            if (this.operation == MovementControl.Operation.MOVE_TO && !this.turtle.getNavigation().isDone()) {
                double d = this.x - this.turtle.x;
                double e = this.y - this.turtle.y;
                double f = this.z - this.turtle.z;
                double g = MathHelper.sqrt(d * d + e * e + f * f);
                e /= g;
                float h = (float)(MathHelper.fastAtan2(f, d) * 180.0F / (float)Math.PI) - 90.0F;
                this.turtle.yaw = this.clampAndWrapAngle(this.turtle.yaw, h, 90.0F);
                this.turtle.bodyYaw = this.turtle.yaw;
                float i = (float)(this.speed * this.turtle.getAttribute(EntityAttributes.MOVEMENT_SPEED).get());
                this.turtle.setSpeed(this.turtle.getSpeed() + (i - this.turtle.getSpeed()) * 0.125F);
                this.turtle.velocityY = this.turtle.velocityY + this.turtle.getSpeed() * e * 0.1;
            } else {
                this.turtle.setSpeed(0.0F);
            }
        }
    }

    static class TurtleSwimNavigation extends WaterPathNavigation {
        TurtleSwimNavigation(TurtleEntity turtleEntity, World world) {
            super(turtleEntity, world);
        }

        @Override
        protected boolean canUpdatePath() {
            return true;
        }

        @Override
        protected PathFinder createPathFinder() {
            return new PathFinder(new TurtleNodeEvaluator());
        }

        @Override
        public boolean isStableDestination(BlockPos blockPos) {
            if (this.mob instanceof TurtleEntity) {
                TurtleEntity turtleEntity = (TurtleEntity)this.mob;
                if (turtleEntity.isActivelyTraveling()) {
                    return this.world.getBlockState(blockPos).getBlock() == Blocks.WATER;
                }
            }

            return !this.world.getBlockState(blockPos.down()).isAir();
        }
    }

    static class WanderInWaterGoal extends GoToBlockGoal {
        private final TurtleEntity turtle;

        private WanderInWaterGoal(TurtleEntity turtleEntity, double d) {
            super(turtleEntity, turtleEntity.isBaby() ? 2.0 : d, 24);
            this.turtle = turtleEntity;
            this.lowestY = -1;
        }

        @Override
        public boolean shouldContinue() {
            return !this.turtle.isInWater() && this.activeTicks <= 1200 && this.isValidTarget(this.turtle.world, this.target);
        }

        @Override
        public boolean canStart() {
            if (this.turtle.isBaby() && !this.turtle.isInWater()) {
                return super.canStart();
            } else {
                return !this.turtle.isLandBound() && !this.turtle.isInWater() && !this.turtle.hasEgg() ? super.canStart() : false;
            }
        }

        @Override
        public int m_70567625() {
            return 1;
        }

        @Override
        public boolean shouldResetPath() {
            return this.activeTicks % 160 == 0;
        }

        @Override
        protected boolean isValidTarget(WorldView worldView, BlockPos blockPos) {
            Block block = worldView.getBlockState(blockPos).getBlock();
            return block == Blocks.WATER;
        }
    }

    static class WanderOnLandGoal extends WanderAroundGoal {
        private final TurtleEntity turtle;

        private WanderOnLandGoal(TurtleEntity turtleEntity, double d, int i) {
            super(turtleEntity, d, i);
            this.turtle = turtleEntity;
        }

        @Override
        public boolean canStart() {
            return !this.entity.isInWater() && !this.turtle.isLandBound() && !this.turtle.hasEgg() ? super.canStart() : false;
        }
    }
}

