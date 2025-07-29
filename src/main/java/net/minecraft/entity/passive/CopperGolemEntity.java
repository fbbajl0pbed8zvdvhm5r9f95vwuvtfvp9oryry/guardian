package net.minecraft.entity.passive;

import com.mojang.serialization.Dynamic;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CopperGolemStatueBlock;
import net.minecraft.block.Oxidizable;
import net.minecraft.block.entity.CopperGolemStatueBlockEntity;
import net.minecraft.block.entity.ViewerCountManager;
import net.minecraft.entity.AnimationState;
import net.minecraft.entity.ContainerUser;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.task.TargetUtil;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.network.DebugInfoSender;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.util.profiler.Profilers;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldEvents;

public class CopperGolemEntity extends GolemEntity implements ContainerUser {
    private static final long field_61257 = -2L;
    private static final long field_61258 = -1L;
    private static final int field_61259 = 504000;
    private static final int field_61273 = 552000;
    private static final int field_61274 = 200;
    private static final int field_61275 = 240;
    private static final float field_61260 = 10.0F;
    private static final TrackedData<Oxidizable.OxidationLevel> OXIDATION_LEVEL = DataTracker.registerData(
        CopperGolemEntity.class, TrackedDataHandlerRegistry.OXIDATION_LEVEL
    );
    private static final TrackedData<CopperGolemState> COPPER_GOLEM_STATE = DataTracker.registerData(
        CopperGolemEntity.class, TrackedDataHandlerRegistry.COPPER_GOLEM_STATE
    );
    @Nullable
    private BlockPos field_61263;
    private long nextOxidationAge = -1L;
    private int spinHeadTimer = 0;
    private final AnimationState field_61266 = new AnimationState();
    private final AnimationState field_61267 = new AnimationState();
    private final AnimationState spinHeadAnimationState = new AnimationState();
    private final AnimationState gettingItemAnimationState = new AnimationState();
    private final AnimationState gettingNoItemAnimationState = new AnimationState();
    private final AnimationState droppingItemAnimationState = new AnimationState();
    private final AnimationState droppingNoItemAnimationState = new AnimationState();

    public CopperGolemEntity(EntityType<? extends GolemEntity> entityType, World world) {
        super(entityType, world);
        this.getNavigation().setMaxFollowRange(48.0F);
        this.setPersistent();
        this.setState(CopperGolemState.IDLE);
    }

    public static DefaultAttributeContainer.Builder createCopperGolemAttributes() {
        return MobEntity.createMobAttributes()
            .add(EntityAttributes.MOVEMENT_SPEED, 0.2F)
            .add(EntityAttributes.STEP_HEIGHT, 1.0)
            .add(EntityAttributes.MAX_HEALTH, 12.0);
    }

    public CopperGolemState getState() {
        return this.dataTracker.get(COPPER_GOLEM_STATE);
    }

    public void setState(CopperGolemState state) {
        this.dataTracker.set(COPPER_GOLEM_STATE, state);
    }

    public Oxidizable.OxidationLevel getOxidationLevel() {
        return this.dataTracker.get(OXIDATION_LEVEL);
    }

    public void setOxidationLevel(Oxidizable.OxidationLevel oxidationLevel) {
        this.dataTracker.set(OXIDATION_LEVEL, oxidationLevel);
    }

    public void method_72474(BlockPos blockPos) {
        this.field_61263 = blockPos;
    }

    public void method_72478() {
        this.field_61263 = null;
    }

    public AnimationState getSpinHeadAnimationState() {
        return this.spinHeadAnimationState;
    }

    public AnimationState method_72464() {
        return this.field_61266;
    }

    public AnimationState method_72465() {
        return this.field_61267;
    }

    public AnimationState getGettingItemAnimationState() {
        return this.gettingItemAnimationState;
    }

    public AnimationState getGettingNoItemAnimationState() {
        return this.gettingNoItemAnimationState;
    }

    public AnimationState getDroppingItemAnimationState() {
        return this.droppingItemAnimationState;
    }

    public AnimationState getDroppingNoItemAnimationState() {
        return this.droppingNoItemAnimationState;
    }

    @Override
    protected Brain.Profile<CopperGolemEntity> createBrainProfile() {
        return CopperGolemBrain.createBrainProfile();
    }

    @Override
    protected Brain<?> deserializeBrain(Dynamic<?> dynamic) {
        return CopperGolemBrain.create(this.createBrainProfile().deserialize(dynamic));
    }

    @Override
    public Brain<CopperGolemEntity> getBrain() {
        return (Brain<CopperGolemEntity>)super.getBrain();
    }

    @Override
    protected void sendAiDebugData() {
        super.sendAiDebugData();
        DebugInfoSender.sendBrainDebugData(this);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(OXIDATION_LEVEL, Oxidizable.OxidationLevel.UNAFFECTED);
        builder.add(COPPER_GOLEM_STATE, CopperGolemState.IDLE);
    }

    @Override
    public void writeCustomData(WriteView view) {
        super.writeCustomData(view);
        view.putLong("next_weather_age", this.nextOxidationAge);
        view.putInt("weather_state", this.getOxidationLevel().ordinal());
    }

    @Override
    public void readCustomData(ReadView view) {
        super.readCustomData(view);
        this.nextOxidationAge = view.getLong("next_weather_age", -1L);
        this.dataTracker
            .set(
                OXIDATION_LEVEL,
                view.getOptionalInt("weather_state").map(Oxidizable.OxidationLevel.indexMapper::apply).orElse(Oxidizable.OxidationLevel.UNAFFECTED)
            );
    }

    @Override
    protected void mobTick(ServerWorld world) {
        Profiler profiler = Profilers.get();
        profiler.push("copperGolemBrain");
        this.getBrain().tick(world, this);
        profiler.pop();
        profiler.push("copperGolemActivityUpdate");
        CopperGolemBrain.method_72483(this);
        profiler.pop();
        super.mobTick(world);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.clientTick();
        } else {
            this.serverTick((ServerWorld)this.getWorld(), this.getWorld().getRandom(), this.getWorld().getTimeOfDay());
        }
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        World world = this.getWorld();
        if (world.isClient()) {
            return ActionResult.SUCCESS;
        }

        ItemStack itemStack = player.getStackInHand(hand);
        if (itemStack.isEmpty()) {
            ItemStack itemStack2 = this.getMainHandStack();
            if (!itemStack2.isEmpty()) {
                this.swingHand(Hand.MAIN_HAND);
                TargetUtil.give(this, itemStack2, player.comp_4424());
                this.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
                return ActionResult.SUCCESS;
            }
        }

        if (itemStack.isOf(Items.HONEYCOMB) && this.nextOxidationAge != -2L) {
            world.syncWorldEvent(this, WorldEvents.BLOCK_WAXED, this.getBlockPos(), 0);
            this.nextOxidationAge = -2L;
            this.eat(player, hand, itemStack);
            return ActionResult.SUCCESS;
        }

        if (itemStack.isIn(ItemTags.AXES) && this.nextOxidationAge == -2L) {
            world.playSoundFromEntity(null, this, SoundEvents.ITEM_AXE_SCRAPE, this.getSoundCategory(), 1.0F, 1.0F);
            world.syncWorldEvent(this, WorldEvents.WAX_REMOVED, this.getBlockPos(), 0);
            this.nextOxidationAge = -1L;
            itemStack.damage(1, player, LivingEntity.getSlotForHand(hand));
            return ActionResult.SUCCESS;
        }

        if (itemStack.isIn(ItemTags.AXES)) {
            Oxidizable.OxidationLevel oxidationLevel = this.getOxidationLevel();
            if (oxidationLevel != Oxidizable.OxidationLevel.UNAFFECTED) {
                world.playSoundFromEntity(null, this, SoundEvents.ITEM_AXE_SCRAPE, this.getSoundCategory(), 1.0F, 1.0F);
                world.syncWorldEvent(player, WorldEvents.BLOCK_SCRAPED, this.getBlockPos(), 0);
                this.nextOxidationAge = -1L;
                this.dataTracker.set(OXIDATION_LEVEL, oxidationLevel.getDecreased(), true);
                itemStack.damage(1, player, LivingEntity.getSlotForHand(hand));
                return ActionResult.SUCCESS;
            }
        }

        return super.interactMob(player, hand);
    }

    private void serverTick(ServerWorld world, Random random, long timeOfDay) {
        if (this.nextOxidationAge != -2L) {
            if (this.nextOxidationAge == -1L) {
                this.nextOxidationAge = timeOfDay + random.nextBetween(504000, 552000);
            } else {
                if (timeOfDay >= this.nextOxidationAge) {
                    Oxidizable.OxidationLevel oxidationLevel = this.dataTracker.get(OXIDATION_LEVEL);
                    if (oxidationLevel.equals(Oxidizable.OxidationLevel.OXIDIZED)) {
                        if (this.canTurnIntoStatue(world)) {
                            this.turnIntoStatue(world);
                        }
                    } else {
                        this.setOxidationLevel(oxidationLevel.getIncreased());
                        this.nextOxidationAge = this.nextOxidationAge + random.nextBetween(504000, 552000);
                    }
                }
            }
        }
    }

    private boolean canTurnIntoStatue(World world) {
        BlockPos blockPos = this.getBlockPos();
        return world.getBlockState(blockPos).isOf(Blocks.AIR) && blockPos.toCenterPos().isWithinRangeOf(this.comp_4424().add(0.0, 0.5, 0.0), 0.15, 0.2);
    }

    private void turnIntoStatue(ServerWorld world) {
        BlockPos blockPos = this.getBlockPos();
        world.setBlockState(
            blockPos,
            Blocks.OXIDIZED_COPPER_GOLEM_STATUE
                .getDefaultState()
                .with(
                    CopperGolemStatueBlock.POSE,
                    CopperGolemStatueBlock.Pose.values()[this.random.nextBetweenExclusive(0, CopperGolemStatueBlock.Pose.values().length)]
                )
                .with(CopperGolemStatueBlock.FACING, Direction.fromHorizontalDegrees(this.getYaw())),
            Block.NOTIFY_ALL
        );
        if (world.getBlockEntity(blockPos) instanceof CopperGolemStatueBlockEntity copperGolemStatueBlockEntity) {
            copperGolemStatueBlockEntity.copyDataFrom(this);
            this.dropAllForeignEquipment(world);
            this.discard();
            world.playSound(null, this.getBlockPos(), SoundEvents.ENTITY_COPPER_GOLEM_BECOME_STATUE, SoundCategory.BLOCKS);
        }
    }

    private void clientTick() {
        switch (this.getState()) {
            case IDLE:
                this.gettingNoItemAnimationState.stop();
                this.gettingItemAnimationState.stop();
                this.droppingItemAnimationState.stop();
                this.droppingNoItemAnimationState.stop();
                if (this.spinHeadTimer == this.age) {
                    this.spinHeadAnimationState.start(this.age);
                } else if (this.spinHeadTimer == 0) {
                    this.spinHeadTimer = this.age + this.random.nextBetweenExclusive(200, 240);
                }

                if (this.age == this.spinHeadTimer + 10.0F) {
                    this.playSpinHeadSound();
                    this.spinHeadTimer = 0;
                }
                break;
            case GETTING_ITEM:
                this.spinHeadAnimationState.stop();
                this.spinHeadTimer = 0;
                this.gettingNoItemAnimationState.stop();
                this.droppingItemAnimationState.stop();
                this.droppingNoItemAnimationState.stop();
                this.gettingItemAnimationState.startIfNotRunning(this.age);
                break;
            case GETTING_NO_ITEM:
                this.spinHeadAnimationState.stop();
                this.spinHeadTimer = 0;
                this.gettingItemAnimationState.stop();
                this.droppingNoItemAnimationState.stop();
                this.droppingItemAnimationState.stop();
                this.gettingNoItemAnimationState.startIfNotRunning(this.age);
                break;
            case DROPPING_ITEM:
                this.spinHeadAnimationState.stop();
                this.spinHeadTimer = 0;
                this.gettingItemAnimationState.stop();
                this.gettingNoItemAnimationState.stop();
                this.droppingNoItemAnimationState.stop();
                this.droppingItemAnimationState.startIfNotRunning(this.age);
                break;
            case DROPPING_NO_ITEM:
                this.spinHeadAnimationState.stop();
                this.spinHeadTimer = 0;
                this.gettingItemAnimationState.stop();
                this.gettingNoItemAnimationState.stop();
                this.droppingItemAnimationState.stop();
                this.droppingNoItemAnimationState.startIfNotRunning(this.age);
        }
    }

    public void onSpawn(WorldAccess world, Oxidizable.OxidationLevel oxidationLevel) {
        this.setOxidationLevel(oxidationLevel);
        this.playSpawnSound(world);
        this.getBrain().remember(MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS, 60);
    }

    @Nullable
    @Override
    public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason spawnReason, @Nullable EntityData entityData) {
        this.playSpawnSound(world);
        return super.initialize(world, difficulty, spawnReason, entityData);
    }

    public void playSpawnSound(WorldAccess world) {
        world.playSound(null, this.getBlockPos(), SoundEvents.ENTITY_COPPER_GOLEM_SPAWN, SoundCategory.NEUTRAL);
    }

    private void playSpinHeadSound() {
        this.getWorld().playSoundClient(this.getX(), this.getY(), this.getZ(), this.getSpinHeadSound(), this.getSoundCategory(), 1.0F, 1.0F, false);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return CopperGolemOxidationLevels.get(this.getOxidationLevel()).hurtSound();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CopperGolemOxidationLevels.get(this.getOxidationLevel()).deathSound();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(CopperGolemOxidationLevels.get(this.getOxidationLevel()).stepSound(), 1.0F, 1.0F);
    }

    private SoundEvent getSpinHeadSound() {
        return CopperGolemOxidationLevels.get(this.getOxidationLevel()).spinHeadSound();
    }

    @Override
    public Vec3d getLeashOffset() {
        return new Vec3d(0.0, 0.75F * this.getStandingEyeHeight(), 0.0);
    }

    @Override
    public boolean isViewingContainerAt(ViewerCountManager viewerCountManager, BlockPos pos) {
        return this.field_61263 != null && this.field_61263.equals(pos);
    }

    @Override
    public double getContainerInteractionRange() {
        return 3.0;
    }
}

