package net.minecraft.entity.living.mob.monster;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.ai.pathing.PathBlockingType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.ProjectileDamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.BlockTags;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.unmapped.C_33411697;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.GameRules;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class EndermanEntity extends MonsterEntity {
    private static final UUID ATTACK_SPEED_BOOST_UUID = UUID.fromString("020E0DFB-87AE-4653-9556-831010E291A0");
    private static final AttributeModifier ATTACK_SPEED_BOOST = new AttributeModifier(
            ATTACK_SPEED_BOOST_UUID, "Attacking speed boost", 0.15F, AttributeModifier.C_61314145.ADDITION
        )
        .setSerialized(false);
    private static final DataAttribute<Optional<BlockState>> CARRIED_BLOCK = SyncedData.registerSerializer(
        EndermanEntity.class, DataSerializers.OPTIONAL_BLOCK_STATE
    );
    private static final DataAttribute<Boolean> ANGRY = SyncedData.registerSerializer(EndermanEntity.class, DataSerializers.BOOLEAN);
    private static final Predicate<LivingEntity> f_56386284 = livingEntity -> livingEntity instanceof EndermiteEntity
        && ((EndermiteEntity)livingEntity).isPlayerSpawned();
    private int creepySoundTime;
    private int targetChangeTime;

    public EndermanEntity(EntityType<? extends EndermanEntity> entityType, World world) {
        super(entityType, world);
        this.stepHeight = 1.0F;
        this.setPathfindingPenalty(PathBlockingType.WATER, -1.0F);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new EndermanEntity.C_97210515(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(7, new WaterAvoidingWanderAroundGoal(this, 1.0, 0.0F));
        this.goalSelector.addGoal(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
        this.goalSelector.addGoal(10, new EndermanEntity.PlaceBlockGoal(this));
        this.goalSelector.addGoal(11, new EndermanEntity.PickUpBlockGoal(this));
        this.targetSelector.addGoal(1, new EndermanEntity.LookAtPlayerGoal(this));
        this.targetSelector.addGoal(2, new RevengeGoal(this));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, EndermiteEntity.class, 10, true, false, f_56386284));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(40.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3F);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(7.0);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(64.0);
    }

    @Override
    public void setAttackTarget(@Nullable LivingEntity livingEntity) {
        super.setAttackTarget(livingEntity);
        EntityAttributeInstance entityAttributeInstance = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
        if (livingEntity == null) {
            this.targetChangeTime = 0;
            this.syncedData.set(ANGRY, false);
            entityAttributeInstance.removeModifier(ATTACK_SPEED_BOOST);
        } else {
            this.targetChangeTime = this.ticks;
            this.syncedData.set(ANGRY, true);
            if (!entityAttributeInstance.hasModifier(ATTACK_SPEED_BOOST)) {
                entityAttributeInstance.addModifier(ATTACK_SPEED_BOOST);
            }
        }
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(CARRIED_BLOCK, Optional.empty());
        this.syncedData.register(ANGRY, false);
    }

    public void playCreepySound() {
        if (this.ticks >= this.creepySoundTime + 400) {
            this.creepySoundTime = this.ticks;
            if (!this.isSilent()) {
                this.world
                    .playSound(this.x, this.y + this.getEyeHeight(), this.z, SoundEvents.ENTITY_ENDERMEN_STARE, this.getSoundCategory(), 2.5F, 1.0F, false);
            }
        }
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        if (ANGRY.equals(dataAttribute) && this.isAngry() && this.world.isClient) {
            this.playCreepySound();
        }

        super.onDataValueChanged(dataAttribute);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        BlockState blockState = this.getCarriedBlock();
        if (blockState != null) {
            nbtCompound.put("carriedBlockState", NbtUtils.writeBlockState(blockState));
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        BlockState blockState = null;
        if (nbtCompound.contains("carriedBlockState", 10)) {
            blockState = NbtUtils.readBlockState(nbtCompound.getCompound("carriedBlockState"));
            if (blockState.isAir()) {
                blockState = null;
            }
        }

        this.setCarriedBlock(blockState);
    }

    private boolean isLookedAtBy(PlayerEntity playerEntity) {
        ItemStack itemStack = playerEntity.inventory.armor.get(3);
        if (itemStack.getItem() == Blocks.CARVED_PUMPKIN.asItem()) {
            return false;
        }

        Vec3d vec3d = playerEntity.getRotationVec(1.0F).normalize();
        Vec3d vec3d2 = new Vec3d(
            this.x - playerEntity.x, this.getShape().minY + this.getEyeHeight() - (playerEntity.y + playerEntity.getEyeHeight()), this.z - playerEntity.z
        );
        double d = vec3d2.length();
        vec3d2 = vec3d2.normalize();
        double e = vec3d.dot(vec3d2);
        return e > 1.0 - 0.025 / d ? playerEntity.canSee(this) : false;
    }

    @Override
    protected float m_86089714(C_76709098 c_76709098, C_40419101 c_40419101) {
        return 2.55F;
    }

    @Override
    public void mobTick() {
        if (this.world.isClient) {
            for (int i = 0; i < 2; i++) {
                this.world
                    .addParticle(
                        ParticleTypes.PORTAL,
                        this.x + (this.random.nextDouble() - 0.5) * this.m_64705399(),
                        this.y + this.random.nextDouble() * this.m_94915055() - 0.25,
                        this.z + (this.random.nextDouble() - 0.5) * this.m_64705399(),
                        (this.random.nextDouble() - 0.5) * 2.0,
                        -this.random.nextDouble(),
                        (this.random.nextDouble() - 0.5) * 2.0
                    );
            }
        }

        this.jumping = false;
        super.mobTick();
    }

    @Override
    protected void mobAiTick() {
        if (this.isWetOrInBubbleColumn()) {
            this.takeDamage(DamageSource.DROWN, 1.0F);
        }

        if (this.world.isSunny() && this.ticks >= this.targetChangeTime + 600) {
            float f = this.getBrightness();
            if (f > 0.5F && this.world.hasSkyAccess(new BlockPos(this)) && this.random.nextFloat() * 30.0F < (f - 0.4F) * 2.0F) {
                this.setAttackTarget(null);
                this.teleport();
            }
        }

        super.mobAiTick();
    }

    protected boolean teleport() {
        double d = this.x + (this.random.nextDouble() - 0.5) * 64.0;
        double e = this.y + (this.random.nextInt(64) - 32);
        double f = this.z + (this.random.nextDouble() - 0.5) * 64.0;
        return this.teleportTo(d, e, f);
    }

    private boolean teleportTo(Entity entity) {
        Vec3d vec3d = new Vec3d(this.x - entity.x, this.getShape().minY + this.m_94915055() / 2.0F - entity.y + entity.getEyeHeight(), this.z - entity.z);
        vec3d = vec3d.normalize();
        double d = 16.0;
        double e = this.x + (this.random.nextDouble() - 0.5) * 8.0 - vec3d.x * 16.0;
        double f = this.y + (this.random.nextInt(16) - 8) - vec3d.y * 16.0;
        double g = this.z + (this.random.nextDouble() - 0.5) * 8.0 - vec3d.z * 16.0;
        return this.teleportTo(e, f, g);
    }

    private boolean teleportTo(double d, double e, double f) {
        BlockPos.Mutable mutable = new BlockPos.Mutable(d, e, f);

        while (mutable.getY() > 0 && !this.world.getBlockState(mutable).getMaterial().blocksMovement()) {
            mutable.move(Direction.DOWN);
        }

        if (!this.world.getBlockState(mutable).getMaterial().blocksMovement()) {
            return false;
        }

        boolean bl = this.tryTeleport(d, e, f, true);
        if (bl) {
            this.world.playSound(null, this.lastX, this.lastY, this.lastZ, SoundEvents.ENTITY_ENDERMEN_TELEPORT, this.getSoundCategory(), 1.0F, 1.0F);
            this.playSound(SoundEvents.ENTITY_ENDERMEN_TELEPORT, 1.0F, 1.0F);
        }

        return bl;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isAngry() ? SoundEvents.ENTITY_ENDERMEN_SCREAM : SoundEvents.ENTITY_ENDERMEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_ENDERMEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_ENDERMEN_DEATH;
    }

    @Override
    protected void dropEquipment(DamageSource damageSource, int i, boolean bl) {
        super.dropEquipment(damageSource, i, bl);
        BlockState blockState = this.getCarriedBlock();
        if (blockState != null) {
            this.dropItem(blockState.getBlock());
        }
    }

    public void setCarriedBlock(@Nullable BlockState blockState) {
        this.syncedData.set(CARRIED_BLOCK, Optional.ofNullable(blockState));
    }

    @Nullable
    public BlockState getCarriedBlock() {
        return this.syncedData.get(CARRIED_BLOCK).orElse(null);
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if (!(damageSource instanceof ProjectileDamageSource) && damageSource != DamageSource.FIREWORKS) {
            boolean bl = super.takeDamage(damageSource, f);
            if (damageSource.bypassesArmor() && this.random.nextInt(10) != 0) {
                this.teleport();
            }

            return bl;
        } else {
            for (int i = 0; i < 64; i++) {
                if (this.teleport()) {
                    return true;
                }
            }

            return false;
        }
    }

    public boolean isAngry() {
        return this.syncedData.get(ANGRY);
    }

    static class C_97210515 extends Goal {
        private final EndermanEntity f_40754751;

        public C_97210515(EndermanEntity endermanEntity) {
            this.f_40754751 = endermanEntity;
            this.setControls(EnumSet.of(Goal.C_33472295.JUMP, Goal.C_33472295.MOVE));
        }

        @Override
        public boolean canStart() {
            LivingEntity livingEntity = this.f_40754751.getAttackTarget();
            if (!(livingEntity instanceof PlayerEntity)) {
                return false;
            }

            double d = livingEntity.squaredDistanceTo(this.f_40754751);
            return d > 256.0 ? false : this.f_40754751.isLookedAtBy((PlayerEntity)livingEntity);
        }

        @Override
        public void start() {
            this.f_40754751.getNavigation().stop();
        }
    }

    static class LookAtPlayerGoal extends ActiveTargetGoal<PlayerEntity> {
        private final EndermanEntity enderman;
        private PlayerEntity pendingTarget;
        private int creepySoundTimer;
        private int targetFarAwayTicks;
        private final C_33411697 f_43856314;
        private final C_33411697 f_98897937 = new C_33411697().m_64308598();

        public LookAtPlayerGoal(EndermanEntity endermanEntity) {
            super(endermanEntity, PlayerEntity.class, false);
            this.enderman = endermanEntity;
            this.f_43856314 = new C_33411697()
                .m_19840068(this.getFollowRange())
                .m_83486930(livingEntity -> endermanEntity.isLookedAtBy((PlayerEntity)livingEntity));
        }

        @Override
        public boolean canStart() {
            this.pendingTarget = this.enderman.world.m_92979777(this.f_43856314, this.enderman);
            return this.pendingTarget != null;
        }

        @Override
        public void start() {
            this.creepySoundTimer = 5;
            this.targetFarAwayTicks = 0;
        }

        @Override
        public void stop() {
            this.pendingTarget = null;
            super.stop();
        }

        @Override
        public boolean shouldContinue() {
            if (this.pendingTarget != null) {
                if (!this.enderman.isLookedAtBy(this.pendingTarget)) {
                    return false;
                }

                this.enderman.lookAt(this.pendingTarget, 10.0F, 10.0F);
                return true;
            } else {
                return this.target != null && this.f_98897937.m_86801959(this.enderman, this.target) ? true : super.shouldContinue();
            }
        }

        @Override
        public void tick() {
            if (this.pendingTarget != null) {
                if (--this.creepySoundTimer <= 0) {
                    this.target = this.pendingTarget;
                    this.pendingTarget = null;
                    super.start();
                }
            } else {
                if (this.target != null && !this.enderman.isRiding()) {
                    if (this.enderman.isLookedAtBy((PlayerEntity)this.target)) {
                        if (this.target.squaredDistanceTo(this.enderman) < 16.0) {
                            this.enderman.teleport();
                        }

                        this.targetFarAwayTicks = 0;
                    } else if (this.target.squaredDistanceTo(this.enderman) > 256.0 && this.targetFarAwayTicks++ >= 30 && this.enderman.teleportTo(this.target)
                        )
                     {
                        this.targetFarAwayTicks = 0;
                    }
                }

                super.tick();
            }
        }
    }

    static class PickUpBlockGoal extends Goal {
        private final EndermanEntity enderman;

        public PickUpBlockGoal(EndermanEntity endermanEntity) {
            this.enderman = endermanEntity;
        }

        @Override
        public boolean canStart() {
            if (this.enderman.getCarriedBlock() != null) {
                return false;
            } else {
                return !this.enderman.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING) ? false : this.enderman.getRandom().nextInt(20) == 0;
            }
        }

        @Override
        public void tick() {
            Random random = this.enderman.getRandom();
            World world = this.enderman.world;
            int i = MathHelper.floor(this.enderman.x - 2.0 + random.nextDouble() * 4.0);
            int j = MathHelper.floor(this.enderman.y + random.nextDouble() * 3.0);
            int k = MathHelper.floor(this.enderman.z - 2.0 + random.nextDouble() * 4.0);
            BlockPos blockPos = new BlockPos(i, j, k);
            BlockState blockState = world.getBlockState(blockPos);
            Block block = blockState.getBlock();
            Vec3d vec3d = new Vec3d(MathHelper.floor(this.enderman.x) + 0.5, j + 0.5, MathHelper.floor(this.enderman.z) + 0.5);
            Vec3d vec3d2 = new Vec3d(i + 0.5, j + 0.5, k + 0.5);
            BlockHitResult blockHitResult = world.m_67280428(
                new C_17247191(vec3d, vec3d2, C_17247191.C_72602206.COLLIDER, C_17247191.C_33598565.NONE, this.enderman)
            );
            boolean bl = blockHitResult.getType() != HitResult.Type.MISS && blockHitResult.getPos().equals(blockPos);
            if (block.is(BlockTags.ENDERMAN_HOLDABLE) && bl) {
                this.enderman.setCarriedBlock(blockState);
                world.removeBlock(blockPos, false);
            }
        }
    }

    static class PlaceBlockGoal extends Goal {
        private final EndermanEntity enderman;

        public PlaceBlockGoal(EndermanEntity endermanEntity) {
            this.enderman = endermanEntity;
        }

        @Override
        public boolean canStart() {
            if (this.enderman.getCarriedBlock() == null) {
                return false;
            } else {
                return !this.enderman.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING) ? false : this.enderman.getRandom().nextInt(2000) == 0;
            }
        }

        @Override
        public void tick() {
            Random random = this.enderman.getRandom();
            WorldAccess worldAccess = this.enderman.world;
            int i = MathHelper.floor(this.enderman.x - 1.0 + random.nextDouble() * 2.0);
            int j = MathHelper.floor(this.enderman.y + random.nextDouble() * 2.0);
            int k = MathHelper.floor(this.enderman.z - 1.0 + random.nextDouble() * 2.0);
            BlockPos blockPos = new BlockPos(i, j, k);
            BlockState blockState = worldAccess.getBlockState(blockPos);
            BlockPos blockPos2 = blockPos.down();
            BlockState blockState2 = worldAccess.getBlockState(blockPos2);
            BlockState blockState3 = this.enderman.getCarriedBlock();
            if (blockState3 != null && this.canPlaceBlock(worldAccess, blockPos, blockState3, blockState, blockState2, blockPos2)) {
                worldAccess.setBlockState(blockPos, blockState3, 3);
                this.enderman.setCarriedBlock(null);
            }
        }

        private boolean canPlaceBlock(
            WorldView worldView, BlockPos blockPos, BlockState blockState, BlockState blockState2, BlockState blockState3, BlockPos blockPos2
        ) {
            return blockState2.isAir()
                && !blockState3.isAir()
                && Block.isShapeFullBlock(blockState3.getCollisionShape(worldView, blockPos2))
                && blockState.canSurvive(worldView, blockPos);
        }
    }
}

