package net.minecraft.entity.living.mob.water;

import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.ai.goal.BreatheAirGoal;
import net.minecraft.entity.ai.goal.DolphinJumpGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.FollowBoatGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimAroundGoal;
import net.minecraft.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.ai.pathing.WaterPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.FluidTags;
import net.minecraft.tag.ItemTags;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_33411697;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.unmapped.LookControl;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biomes;

public class DolphinEntity extends WaterMobEntity {
    private static final DataAttribute<BlockPos> TREASURE_POS = SyncedData.registerSerializer(DolphinEntity.class, DataSerializers.BLOCK_POS);
    private static final DataAttribute<Boolean> GOT_FISH = SyncedData.registerSerializer(DolphinEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Integer> MOISTNESS = SyncedData.registerSerializer(DolphinEntity.class, DataSerializers.INTEGER);
    private static final C_33411697 f_76813560 = new C_33411697().m_19840068(10.0).m_80974451().m_43016773().m_64308598();
    public static final Predicate<ItemEntity> ITEMS_CAN_PLAY_WITH = itemEntity -> !itemEntity.hasPickUpDelay()
        && itemEntity.isAlive()
        && itemEntity.isInWater();

    public DolphinEntity(EntityType<? extends DolphinEntity> entityType, World world) {
        super(entityType, world);
        this.movementControl = new DolphinEntity.MovementControl(this);
        this.lookControl = new LookControl(this, 10);
        this.setCanPickupLoot(true);
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        this.setBreath(this.getMaxBreath());
        this.pitch = 0.0F;
        return super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return false;
    }

    @Override
    protected void tickBreathAboveWater(int i) {
    }

    public void setTreasurePos(BlockPos blockPos) {
        this.syncedData.set(TREASURE_POS, blockPos);
    }

    public BlockPos getTreasurePos() {
        return this.syncedData.get(TREASURE_POS);
    }

    public boolean hasGotFish() {
        return this.syncedData.get(GOT_FISH);
    }

    public void setGotFish(boolean bl) {
        this.syncedData.set(GOT_FISH, bl);
    }

    public int getMoistness() {
        return this.syncedData.get(MOISTNESS);
    }

    public void setMoistness(int i) {
        this.syncedData.set(MOISTNESS, i);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(TREASURE_POS, BlockPos.ORIGIN);
        this.syncedData.register(GOT_FISH, false);
        this.syncedData.register(MOISTNESS, 2400);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("TreasurePosX", this.getTreasurePos().getX());
        nbtCompound.putInt("TreasurePosY", this.getTreasurePos().getY());
        nbtCompound.putInt("TreasurePosZ", this.getTreasurePos().getZ());
        nbtCompound.putBoolean("GotFish", this.hasGotFish());
        nbtCompound.putInt("Moistness", this.getMoistness());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        int i = nbtCompound.getInt("TreasurePosX");
        int j = nbtCompound.getInt("TreasurePosY");
        int k = nbtCompound.getInt("TreasurePosZ");
        this.setTreasurePos(new BlockPos(i, j, k));
        super.readCustomNbt(nbtCompound);
        this.setGotFish(nbtCompound.getBoolean("GotFish"));
        this.setMoistness(nbtCompound.getInt("Moistness"));
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new BreatheAirGoal(this));
        this.goalSelector.addGoal(0, new TryFindWaterGoal(this));
        this.goalSelector.addGoal(1, new DolphinEntity.SwimToTreasureGoal(this));
        this.goalSelector.addGoal(2, new DolphinEntity.SwimWithPlayerGoal(this, 4.0));
        this.goalSelector.addGoal(4, new SwimAroundGoal(this, 1.0, 10));
        this.goalSelector.addGoal(4, new LookAroundGoal(this));
        this.goalSelector.addGoal(5, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(5, new DolphinJumpGoal(this, 10));
        this.goalSelector.addGoal(6, new MeleeAttackGoal(this, 1.2F, true));
        this.goalSelector.addGoal(8, new DolphinEntity.PlayWithItemsGoal());
        this.goalSelector.addGoal(8, new FollowBoatGoal(this));
        this.goalSelector.addGoal(9, new FleeEntityGoal<>(this, GuardianEntity.class, 8.0F, 1.0, 1.0));
        this.targetSelector.addGoal(1, new RevengeGoal(this, GuardianEntity.class).m_30474081());
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(10.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(1.2F);
        this.getAttributes().register(EntityAttributes.ATTACK_DAMAGE);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(3.0);
    }

    @Override
    protected PathNavigation createNavigation(World world) {
        return new WaterPathNavigation(this, world);
    }

    @Override
    public boolean tryDamage(Entity entity) {
        boolean bl = entity.takeDamage(DamageSource.mob(this), (int)this.getAttribute(EntityAttributes.ATTACK_DAMAGE).get());
        if (bl) {
            this.damageEntity(this, entity);
            this.playSound(SoundEvents.ENTITY_DOLPHIN_ATTACK, 1.0F, 1.0F);
        }

        return bl;
    }

    @Override
    public int getMaxBreath() {
        return 4800;
    }

    @Override
    protected int increaseBreath(int i) {
        return this.getMaxBreath();
    }

    @Override
    protected float m_86089714(C_76709098 c_76709098, C_40419101 c_40419101) {
        return 0.3F;
    }

    @Override
    public int getLookPitchSpeed() {
        return 1;
    }

    @Override
    public int getMaxHeadRotation() {
        return 1;
    }

    @Override
    protected boolean canRide(Entity entity) {
        return true;
    }

    @Override
    public boolean m_98611243(ItemStack itemStack) {
        EquipmentSlot equipmentSlot = MobEntity.getEquipmentSlot(itemStack);
        return !this.getEquipment(equipmentSlot).isEmpty() ? false : equipmentSlot == EquipmentSlot.MAIN_HAND && super.m_98611243(itemStack);
    }

    @Override
    protected void updateInventory(ItemEntity itemEntity) {
        if (this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty()) {
            ItemStack itemStack = itemEntity.getItem();
            if (this.canHoldItem(itemStack)) {
                this.setEquipment(EquipmentSlot.MAIN_HAND, itemStack);
                this.handDropChances[EquipmentSlot.MAIN_HAND.getId()] = 2.0F;
                this.sendPickup(itemEntity, itemStack.getSize());
                itemEntity.remove();
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.isNoAi()) {
            if (this.isWetOrInBubbleColumn()) {
                this.setMoistness(2400);
            } else {
                this.setMoistness(this.getMoistness() - 1);
                if (this.getMoistness() <= 0) {
                    this.takeDamage(DamageSource.DRYOUT, 1.0F);
                }

                if (this.onGround) {
                    this.m_28162558(this.m_94091929().add((this.random.nextFloat() * 2.0F - 1.0F) * 0.2F, 0.5, (this.random.nextFloat() * 2.0F - 1.0F) * 0.2F));
                    this.yaw = this.random.nextFloat() * 360.0F;
                    this.onGround = false;
                    this.velocityDirty = true;
                }
            }

            if (this.world.isClient && this.isInWater() && this.m_94091929().squaredDistanceToOrigin() > 0.03) {
                Vec3d vec3d = this.getRotationVec(0.0F);
                float f = MathHelper.cos(this.yaw * (float) (Math.PI / 180.0)) * 0.3F;
                float g = MathHelper.sin(this.yaw * (float) (Math.PI / 180.0)) * 0.3F;
                float h = 1.2F - this.random.nextFloat() * 0.7F;

                for (int i = 0; i < 2; i++) {
                    this.world.addParticle(ParticleTypes.DOLPHIN, this.x - vec3d.x * h + f, this.y - vec3d.y, this.z - vec3d.z * h + g, 0.0, 0.0, 0.0);
                    this.world.addParticle(ParticleTypes.DOLPHIN, this.x - vec3d.x * h - f, this.y - vec3d.y, this.z - vec3d.z * h - g, 0.0, 0.0, 0.0);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 38) {
            this.addParticles(ParticleTypes.HAPPY_VILLAGER);
        } else {
            super.doEvent(b);
        }
    }

    @Environment(EnvType.CLIENT)
    private void addParticles(ParticleOptions particleOptions) {
        for (int i = 0; i < 7; i++) {
            double d = this.random.nextGaussian() * 0.01;
            double e = this.random.nextGaussian() * 0.01;
            double f = this.random.nextGaussian() * 0.01;
            this.world
                .addParticle(
                    particleOptions,
                    this.x + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399(),
                    this.y + 0.2F + this.random.nextFloat() * this.m_94915055(),
                    this.z + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399(),
                    d,
                    e,
                    f
                );
        }
    }

    @Override
    protected boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (!itemStack.isEmpty() && itemStack.getItem().is(ItemTags.FISHES)) {
            if (!this.world.isClient) {
                this.playSound(SoundEvents.ENTITY_DOLPHIN_EAT, 1.0F, 1.0F);
            }

            this.setGotFish(true);
            if (!playerEntity.abilities.creativeMode) {
                itemStack.decrease(1);
            }

            return true;
        } else {
            return super.interactMob(playerEntity, interactionHand);
        }
    }

    public static boolean m_78560968(EntityType<DolphinEntity> entityType, WorldAccess worldAccess, C_31453009 c_31453009, BlockPos blockPos, Random random) {
        return blockPos.getY() > 45
            && blockPos.getY() < worldAccess.getSeaLevel()
            && (worldAccess.getBiome(blockPos) != Biomes.OCEAN || worldAccess.getBiome(blockPos) != Biomes.DEEP_OCEAN)
            && worldAccess.getFluidState(blockPos).is(FluidTags.WATER);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_DOLPHIN_HURT;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_DOLPHIN_DEATH;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return this.isInWater() ? SoundEvents.ENTITY_DOLPHIN_AMBIENT_WATER : SoundEvents.ENTITY_DOLPHIN_AMBIENT;
    }

    @Override
    protected SoundEvent getSplashSound() {
        return SoundEvents.ENTITY_DOLPHIN_SPLASH;
    }

    @Override
    protected SoundEvent getSwimSound() {
        return SoundEvents.ENTITY_DOLPHIN_SWIM;
    }

    protected boolean isCloseToTarget() {
        BlockPos blockPos = this.getNavigation().getTarget();
        return blockPos != null ? blockPos.m_69706092(this.m_91583273(), 12.0) : false;
    }

    @Override
    public void moveRelative(Vec3d vec3d) {
        if (this.isLocallyControlled() && this.isInWater()) {
            this.updateVelocity(this.getSpeed(), vec3d);
            this.move(MoverType.SELF, this.m_94091929());
            this.m_28162558(this.m_94091929().scale(0.9));
            if (this.getAttackTarget() == null) {
                this.m_28162558(this.m_94091929().add(0.0, -0.005, 0.0));
            }
        } else {
            super.moveRelative(vec3d);
        }
    }

    @Override
    public boolean isTameable(PlayerEntity playerEntity) {
        return true;
    }

    static class MovementControl extends net.minecraft.entity.ai.control.MovementControl {
        private final DolphinEntity dolphin;

        public MovementControl(DolphinEntity dolphinEntity) {
            super(dolphinEntity);
            this.dolphin = dolphinEntity;
        }

        @Override
        public void tick() {
            if (this.dolphin.isInWater()) {
                this.dolphin.m_28162558(this.dolphin.m_94091929().add(0.0, 0.005, 0.0));
            }

            if (this.operation == net.minecraft.entity.ai.control.MovementControl.Operation.MOVE_TO && !this.dolphin.getNavigation().isDone()) {
                double d = this.x - this.dolphin.x;
                double e = this.y - this.dolphin.y;
                double f = this.z - this.dolphin.z;
                double g = d * d + e * e + f * f;
                if (g < 2.5000003E-7F) {
                    this.mob.setForwardsSpeed(0.0F);
                } else {
                    float h = (float)(MathHelper.fastAtan2(f, d) * 180.0F / (float)Math.PI) - 90.0F;
                    this.dolphin.yaw = this.clampAndWrapAngle(this.dolphin.yaw, h, 10.0F);
                    this.dolphin.bodyYaw = this.dolphin.yaw;
                    this.dolphin.headYaw = this.dolphin.yaw;
                    float i = (float)(this.speed * this.dolphin.getAttribute(EntityAttributes.MOVEMENT_SPEED).get());
                    if (this.dolphin.isInWater()) {
                        this.dolphin.setSpeed(i * 0.02F);
                        float j = -((float)(MathHelper.fastAtan2(e, MathHelper.sqrt(d * d + f * f)) * 180.0F / (float)Math.PI));
                        j = MathHelper.clamp(MathHelper.wrapDegrees(j), -85.0F, 85.0F);
                        this.dolphin.pitch = this.clampAndWrapAngle(this.dolphin.pitch, j, 5.0F);
                        float k = MathHelper.cos(this.dolphin.pitch * (float) (Math.PI / 180.0));
                        float l = MathHelper.sin(this.dolphin.pitch * (float) (Math.PI / 180.0));
                        this.dolphin.forwardSpeed = k * i;
                        this.dolphin.verticalSpeed = -l * i;
                    } else {
                        this.dolphin.setSpeed(i * 0.1F);
                    }
                }
            } else {
                this.dolphin.setSpeed(0.0F);
                this.dolphin.setSidewaysSpeed(0.0F);
                this.dolphin.setVerticalSpeed(0.0F);
                this.dolphin.setForwardsSpeed(0.0F);
            }
        }
    }

    class PlayWithItemsGoal extends Goal {
        private int cooldown;

        private PlayWithItemsGoal() {
        }

        @Override
        public boolean canStart() {
            if (this.cooldown > DolphinEntity.this.ticks) {
                return false;
            }

            List<ItemEntity> list = DolphinEntity.this.world
                .m_07436051(ItemEntity.class, DolphinEntity.this.getShape().grown(8.0, 8.0, 8.0), DolphinEntity.ITEMS_CAN_PLAY_WITH);
            return !list.isEmpty() || !DolphinEntity.this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty();
        }

        @Override
        public void start() {
            List<ItemEntity> list = DolphinEntity.this.world
                .m_07436051(ItemEntity.class, DolphinEntity.this.getShape().grown(8.0, 8.0, 8.0), DolphinEntity.ITEMS_CAN_PLAY_WITH);
            if (!list.isEmpty()) {
                DolphinEntity.this.getNavigation().moveTo(list.get(0), 1.2F);
                DolphinEntity.this.playSound(SoundEvents.ENTITY_DOLPHIN_PLAY, 1.0F, 1.0F);
            }

            this.cooldown = 0;
        }

        @Override
        public void stop() {
            ItemStack itemStack = DolphinEntity.this.getEquipment(EquipmentSlot.MAIN_HAND);
            if (!itemStack.isEmpty()) {
                this.m_68933297(itemStack);
                DolphinEntity.this.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
                this.cooldown = DolphinEntity.this.ticks + DolphinEntity.this.random.nextInt(100);
            }
        }

        @Override
        public void tick() {
            List<ItemEntity> list = DolphinEntity.this.world
                .m_07436051(ItemEntity.class, DolphinEntity.this.getShape().grown(8.0, 8.0, 8.0), DolphinEntity.ITEMS_CAN_PLAY_WITH);
            ItemStack itemStack = DolphinEntity.this.getEquipment(EquipmentSlot.MAIN_HAND);
            if (!itemStack.isEmpty()) {
                this.m_68933297(itemStack);
                DolphinEntity.this.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
            } else if (!list.isEmpty()) {
                DolphinEntity.this.getNavigation().moveTo(list.get(0), 1.2F);
            }
        }

        private void m_68933297(ItemStack itemStack) {
            if (!itemStack.isEmpty()) {
                double d = DolphinEntity.this.y - 0.3F + DolphinEntity.this.getEyeHeight();
                ItemEntity itemEntity = new ItemEntity(DolphinEntity.this.world, DolphinEntity.this.x, d, DolphinEntity.this.z, itemStack);
                itemEntity.setPickUpDelay(40);
                itemEntity.setThrower(DolphinEntity.this.getUuid());
                float f = 0.3F;
                float g = DolphinEntity.this.random.nextFloat() * (float) (Math.PI * 2);
                float h = 0.02F * DolphinEntity.this.random.nextFloat();
                itemEntity.m_32166403(
                    0.3F
                            * -MathHelper.sin(DolphinEntity.this.yaw * (float) (Math.PI / 180.0))
                            * MathHelper.cos(DolphinEntity.this.pitch * (float) (Math.PI / 180.0))
                        + MathHelper.cos(g) * h,
                    0.3F * MathHelper.sin(DolphinEntity.this.pitch * (float) (Math.PI / 180.0)) * 1.5F,
                    0.3F
                            * MathHelper.cos(DolphinEntity.this.yaw * (float) (Math.PI / 180.0))
                            * MathHelper.cos(DolphinEntity.this.pitch * (float) (Math.PI / 180.0))
                        + MathHelper.sin(g) * h
                );
                DolphinEntity.this.world.addEntity(itemEntity);
            }
        }
    }

    static class SwimToTreasureGoal extends Goal {
        private final DolphinEntity dolphin;
        private boolean stuck;

        SwimToTreasureGoal(DolphinEntity dolphinEntity) {
            this.dolphin = dolphinEntity;
            this.setControls(EnumSet.of(Goal.C_33472295.MOVE, Goal.C_33472295.LOOK));
        }

        @Override
        public boolean canStop() {
            return false;
        }

        @Override
        public boolean canStart() {
            return this.dolphin.hasGotFish() && this.dolphin.getBreath() >= 100;
        }

        @Override
        public boolean shouldContinue() {
            BlockPos blockPos = this.dolphin.getTreasurePos();
            return !new BlockPos(blockPos.getX(), this.dolphin.y, blockPos.getZ()).m_69706092(this.dolphin.m_91583273(), 4.0)
                && !this.stuck
                && this.dolphin.getBreath() >= 100;
        }

        @Override
        public void start() {
            this.stuck = false;
            this.dolphin.getNavigation().stop();
            World world = this.dolphin.world;
            BlockPos blockPos = new BlockPos(this.dolphin);
            String string = world.random.nextFloat() >= 0.5 ? "Ocean_Ruin" : "Shipwreck";
            BlockPos blockPos2 = world.findNearestStructure(string, blockPos, 50, false);
            if (blockPos2 == null) {
                BlockPos blockPos3 = world.findNearestStructure(string.equals("Ocean_Ruin") ? "Shipwreck" : "Ocean_Ruin", blockPos, 50, false);
                if (blockPos3 == null) {
                    this.stuck = true;
                    return;
                }

                this.dolphin.setTreasurePos(blockPos3);
            } else {
                this.dolphin.setTreasurePos(blockPos2);
            }

            world.doEntityEvent(this.dolphin, (byte)38);
        }

        @Override
        public void stop() {
            BlockPos blockPos = this.dolphin.getTreasurePos();
            if (new BlockPos(blockPos.getX(), this.dolphin.y, blockPos.getZ()).m_69706092(this.dolphin.m_91583273(), 4.0) || this.stuck) {
                this.dolphin.setGotFish(false);
            }
        }

        @Override
        public void tick() {
            BlockPos blockPos = this.dolphin.getTreasurePos();
            World world = this.dolphin.world;
            if (this.dolphin.isCloseToTarget() || this.dolphin.getNavigation().isDone()) {
                Vec3d vec3d = TargetFinder.getTarget(this.dolphin, 16, 1, new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ()), (float) (Math.PI / 8));
                if (vec3d == null) {
                    vec3d = TargetFinder.getTargetAwayFromPosition(this.dolphin, 8, 4, new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
                }

                if (vec3d != null) {
                    BlockPos blockPos2 = new BlockPos(vec3d);
                    if (!world.getFluidState(blockPos2).is(FluidTags.WATER)
                        || !world.getBlockState(blockPos2).canWalkThrough(world, blockPos2, EntityNavigationType.WATER)) {
                        vec3d = TargetFinder.getTargetAwayFromPosition(this.dolphin, 8, 5, new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
                    }
                }

                if (vec3d == null) {
                    this.stuck = true;
                    return;
                }

                this.dolphin.getLookControl().lookAt(vec3d.x, vec3d.y, vec3d.z, this.dolphin.getMaxHeadRotation() + 20, this.dolphin.getLookPitchSpeed());
                this.dolphin.getNavigation().moveTo(vec3d.x, vec3d.y, vec3d.z, 1.3);
                if (world.random.nextInt(80) == 0) {
                    world.doEntityEvent(this.dolphin, (byte)38);
                }
            }
        }
    }

    static class SwimWithPlayerGoal extends Goal {
        private final DolphinEntity dolphin;
        private final double speed;
        private PlayerEntity player;

        SwimWithPlayerGoal(DolphinEntity dolphinEntity, double d) {
            this.dolphin = dolphinEntity;
            this.speed = d;
            this.setControls(EnumSet.of(Goal.C_33472295.MOVE, Goal.C_33472295.LOOK));
        }

        @Override
        public boolean canStart() {
            this.player = this.dolphin.world.m_92979777(DolphinEntity.f_76813560, this.dolphin);
            return this.player == null ? false : this.player.isSwimming();
        }

        @Override
        public boolean shouldContinue() {
            return this.player != null && this.player.isSwimming() && this.dolphin.squaredDistanceTo(this.player) < 256.0;
        }

        @Override
        public void start() {
            this.player.addStatusEffect(new StatusEffectInstance(StatusEffects.DOLPHINS_GRACE, 100));
        }

        @Override
        public void stop() {
            this.player = null;
            this.dolphin.getNavigation().stop();
        }

        @Override
        public void tick() {
            this.dolphin.getLookControl().setLookatValues(this.player, this.dolphin.getMaxHeadRotation() + 20, this.dolphin.getLookPitchSpeed());
            if (this.dolphin.squaredDistanceTo(this.player) < 6.25) {
                this.dolphin.getNavigation().stop();
            } else {
                this.dolphin.getNavigation().moveTo(this.player, this.speed);
            }

            if (this.player.isSwimming() && this.player.world.random.nextInt(6) == 0) {
                this.player.addStatusEffect(new StatusEffectInstance(StatusEffects.DOLPHINS_GRACE, 100));
            }
        }
    }
}

