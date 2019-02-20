package net.minecraft.entity.living.mob.monster;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.PounceAtTargetGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.ai.pathing.WallClimberPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class SpiderEntity extends MonsterEntity {
    private static final DataAttribute<Byte> SPIDER_FLAGS = SyncedData.registerSerializer(SpiderEntity.class, DataSerializers.BYTE);

    public SpiderEntity(EntityType<? extends SpiderEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(3, new PounceAtTargetGoal(this, 0.4F));
        this.goalSelector.addGoal(4, new SpiderEntity.SpiderAttackGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingWanderAroundGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(6, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this));
        this.targetSelector.addGoal(2, new SpiderEntity.TargetGoal<>(this, PlayerEntity.class));
        this.targetSelector.addGoal(3, new SpiderEntity.TargetGoal<>(this, IronGolemEntity.class));
    }

    @Override
    public double getMountHeight() {
        return this.m_94915055() * 0.5F;
    }

    @Override
    protected PathNavigation createNavigation(World world) {
        return new WallClimberPathNavigation(this, world);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(SPIDER_FLAGS, (byte)0);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.world.isClient) {
            this.setClimbingWall(this.collidingHorizontally);
        }
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(16.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_SPIDER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_SPIDER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_SPIDER_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos blockPos, BlockState blockState) {
        this.playSound(SoundEvents.ENTITY_SPIDER_STEP, 0.15F, 1.0F);
    }

    @Override
    public boolean isClimbing() {
        return this.isClimbingWall();
    }

    @Override
    public void onCobwebCollision(BlockState blockState, Vec3d vec3d) {
        if (blockState.getBlock() != Blocks.WEB) {
            super.onCobwebCollision(blockState, vec3d);
        }
    }

    @Override
    public MobType getMobType() {
        return MobType.ARTHROPOD;
    }

    @Override
    public boolean canHaveStatusEffect(StatusEffectInstance statusEffectInstance) {
        return statusEffectInstance.getEffect() == StatusEffects.POISON ? false : super.canHaveStatusEffect(statusEffectInstance);
    }

    public boolean isClimbingWall() {
        return (this.syncedData.get(SPIDER_FLAGS) & 1) != 0;
    }

    public void setClimbingWall(boolean bl) {
        byte b = this.syncedData.get(SPIDER_FLAGS);
        if (bl) {
            b = (byte)(b | 1);
        } else {
            b = (byte)(b & -2);
        }

        this.syncedData.set(SPIDER_FLAGS, b);
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        entityData = super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
        if (worldAccess.getRandom().nextInt(100) == 0) {
            SkeletonEntity skeletonEntity = EntityType.SKELETON.create(this.world);
            skeletonEntity.setPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
            skeletonEntity.initialize(worldAccess, localDifficulty, c_31453009, null, null);
            worldAccess.addEntity(skeletonEntity);
            skeletonEntity.startRiding(this);
        }

        if (entityData == null) {
            entityData = new SpiderEntity.Data();
            if (worldAccess.getDifficulty() == Difficulty.HARD && worldAccess.getRandom().nextFloat() < 0.1F * localDifficulty.getMultiplier()) {
                ((SpiderEntity.Data)entityData).setEffect(worldAccess.getRandom());
            }
        }

        if (entityData instanceof SpiderEntity.Data) {
            StatusEffect statusEffect = ((SpiderEntity.Data)entityData).effect;
            if (statusEffect != null) {
                this.addStatusEffect(new StatusEffectInstance(statusEffect, Integer.MAX_VALUE));
            }
        }

        return entityData;
    }

    @Override
    protected float m_86089714(C_76709098 c_76709098, C_40419101 c_40419101) {
        return 0.65F;
    }

    public static class Data implements EntityData {
        public StatusEffect effect;

        public void setEffect(Random random) {
            int i = random.nextInt(5);
            if (i <= 1) {
                this.effect = StatusEffects.SPEED;
            } else if (i <= 2) {
                this.effect = StatusEffects.STRENGTH;
            } else if (i <= 3) {
                this.effect = StatusEffects.REGENERATION;
            } else if (i <= 4) {
                this.effect = StatusEffects.INVISIBILITY;
            }
        }
    }

    static class SpiderAttackGoal extends MeleeAttackGoal {
        public SpiderAttackGoal(SpiderEntity spiderEntity) {
            super(spiderEntity, 1.0, true);
        }

        @Override
        public boolean canStart() {
            return super.canStart() && !this.entity.hasPassengers();
        }

        @Override
        public boolean shouldContinue() {
            float f = this.entity.getBrightness();
            if (f >= 0.5F && this.entity.getRandom().nextInt(100) == 0) {
                this.entity.setAttackTarget(null);
                return false;
            } else {
                return super.shouldContinue();
            }
        }

        @Override
        protected double getReach(LivingEntity livingEntity) {
            return 4.0F + livingEntity.m_64705399();
        }
    }

    static class TargetGoal<T extends LivingEntity> extends ActiveTargetGoal<T> {
        public TargetGoal(SpiderEntity spiderEntity, Class<T> class_) {
            super(spiderEntity, class_, true);
        }

        @Override
        public boolean canStart() {
            float f = this.mob.getBrightness();
            return f >= 0.5F ? false : super.canStart();
        }
    }
}

