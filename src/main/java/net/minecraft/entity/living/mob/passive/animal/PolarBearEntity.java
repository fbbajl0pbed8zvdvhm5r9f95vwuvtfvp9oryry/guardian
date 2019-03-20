package net.minecraft.entity.living.mob.passive.animal;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_39394311;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;

public class PolarBearEntity extends AnimalEntity {
    private static final DataAttribute<Boolean> WARNING = SyncedData.registerSerializer(PolarBearEntity.class, DataSerializers.BOOLEAN);
    private float lastWarningAnimationProgress;
    private float warningAnimationProgress;
    private int warningSoundCooldown;

    public PolarBearEntity(EntityType<? extends PolarBearEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public PassiveEntity makeChild(PassiveEntity passiveEntity) {
        return EntityType.POLAR_BEAR.create(this.world);
    }

    @Override
    public boolean isBreedingItem(ItemStack itemStack) {
        return false;
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new PolarBearEntity.AttackGoal());
        this.goalSelector.addGoal(1, new PolarBearEntity.PolarBearEscapeDangerGoal());
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.25));
        this.goalSelector.addGoal(5, new WanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(7, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new PolarBearEntity.PolarBearRevengeGoal());
        this.targetSelector.addGoal(2, new PolarBearEntity.ProtectBabiesGoal());
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, C_39394311.class, 10, true, true, null));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(30.0);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(20.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.25);
        this.getAttributes().register(EntityAttributes.ATTACK_DAMAGE);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(6.0);
    }

    @Override
    public boolean canSpawn(WorldAccess worldAccess, C_31453009 c_31453009) {
        int i = MathHelper.floor(this.x);
        int j = MathHelper.floor(this.getShape().minY);
        int k = MathHelper.floor(this.z);
        BlockPos blockPos = new BlockPos(i, j, k);
        Biome biome = worldAccess.getBiome(blockPos);
        return biome != Biomes.FROZEN_OCEAN && biome != Biomes.DEEP_FROZEN_OCEAN
            ? super.canSpawn(worldAccess, c_31453009)
            : worldAccess.getLight(blockPos, 0) > 8 && worldAccess.getBlockState(blockPos.down()).getBlock() == Blocks.ICE;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isBaby() ? SoundEvents.ENTITY_POLAR_BEAR_BABY_AMBIENT : SoundEvents.ENTITY_POLAR_BEAR_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_POLAR_BEAR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_POLAR_BEAR_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos blockPos, BlockState blockState) {
        this.playSound(SoundEvents.ENTITY_POLAR_BEAR_STEP, 0.15F, 1.0F);
    }

    protected void playWarningSound() {
        if (this.warningSoundCooldown <= 0) {
            this.playSound(SoundEvents.ENTITY_POLAR_BEAR_WARNING, 1.0F, 1.0F);
            this.warningSoundCooldown = 40;
        }
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(WARNING, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.world.isClient) {
            if (this.warningAnimationProgress != this.lastWarningAnimationProgress) {
                this.m_84943753();
            }

            this.lastWarningAnimationProgress = this.warningAnimationProgress;
            if (this.isWarning()) {
                this.warningAnimationProgress = MathHelper.clamp(this.warningAnimationProgress + 1.0F, 0.0F, 6.0F);
            } else {
                this.warningAnimationProgress = MathHelper.clamp(this.warningAnimationProgress - 1.0F, 0.0F, 6.0F);
            }
        }

        if (this.warningSoundCooldown > 0) {
            this.warningSoundCooldown--;
        }
    }

    @Override
    public C_40419101 m_60586373(C_76709098 c_76709098) {
        if (this.warningAnimationProgress > 0.0F) {
            float f = this.warningAnimationProgress / 6.0F;
            float g = 1.0F + f;
            return super.m_60586373(c_76709098).m_38969798(1.0F, g);
        } else {
            return super.m_60586373(c_76709098);
        }
    }

    @Override
    public boolean tryDamage(Entity entity) {
        boolean bl = entity.takeDamage(DamageSource.mob(this), (int)this.getAttribute(EntityAttributes.ATTACK_DAMAGE).get());
        if (bl) {
            this.damageEntity(this, entity);
        }

        return bl;
    }

    public boolean isWarning() {
        return this.syncedData.get(WARNING);
    }

    public void setWarning(boolean bl) {
        this.syncedData.set(WARNING, bl);
    }

    @Environment(EnvType.CLIENT)
    public float getWarningAnimationProgress(float f) {
        return MathHelper.m_59757993(f, this.lastWarningAnimationProgress, this.warningAnimationProgress) / 6.0F;
    }

    @Override
    protected float getBaseMovementSpeedMultiplier() {
        return 0.98F;
    }

    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        if (entityData instanceof PolarBearEntity.Data) {
            this.setBreedingAge(-24000);
        } else {
            entityData = new PolarBearEntity.Data();
        }

        return entityData;
    }

    class AttackGoal extends MeleeAttackGoal {
        public AttackGoal() {
            super(PolarBearEntity.this, 1.25, true);
        }

        @Override
        protected void tryAttack(LivingEntity livingEntity, double d) {
            double e = this.getReach(livingEntity);
            if (d <= e && this.attackCooldown <= 0) {
                this.attackCooldown = 20;
                this.entity.tryDamage(livingEntity);
                PolarBearEntity.this.setWarning(false);
            } else if (d <= e * 2.0) {
                if (this.attackCooldown <= 0) {
                    PolarBearEntity.this.setWarning(false);
                    this.attackCooldown = 20;
                }

                if (this.attackCooldown <= 10) {
                    PolarBearEntity.this.setWarning(true);
                    PolarBearEntity.this.playWarningSound();
                }
            } else {
                this.attackCooldown = 20;
                PolarBearEntity.this.setWarning(false);
            }
        }

        @Override
        public void stop() {
            PolarBearEntity.this.setWarning(false);
            super.stop();
        }

        @Override
        protected double getReach(LivingEntity livingEntity) {
            return 4.0F + livingEntity.m_64705399();
        }
    }

    static class Data implements EntityData {
        private Data() {
        }
    }

    class PolarBearEscapeDangerGoal extends EscapeDangerGoal {
        public PolarBearEscapeDangerGoal() {
            super(PolarBearEntity.this, 2.0);
        }

        @Override
        public boolean canStart() {
            return !PolarBearEntity.this.isBaby() && !PolarBearEntity.this.isOnFire() ? false : super.canStart();
        }
    }

    class PolarBearRevengeGoal extends RevengeGoal {
        public PolarBearRevengeGoal() {
            super(PolarBearEntity.this);
        }

        @Override
        public void start() {
            super.start();
            if (PolarBearEntity.this.isBaby()) {
                this.callSameTypeForRevenge();
                this.stop();
            }
        }

        @Override
        protected void setMobEntityTarget(MobEntity mobEntity, LivingEntity livingEntity) {
            if (mobEntity instanceof PolarBearEntity && !mobEntity.isBaby()) {
                super.setMobEntityTarget(mobEntity, livingEntity);
            }
        }
    }

    class ProtectBabiesGoal extends ActiveTargetGoal<PlayerEntity> {
        public ProtectBabiesGoal() {
            super(PolarBearEntity.this, PlayerEntity.class, 20, true, true, null);
        }

        @Override
        public boolean canStart() {
            if (PolarBearEntity.this.isBaby()) {
                return false;
            }

            if (super.canStart()) {
                for (PolarBearEntity polarBearEntity : PolarBearEntity.this.world
                    .m_64906942(PolarBearEntity.class, PolarBearEntity.this.getShape().grown(8.0, 4.0, 8.0))) {
                    if (polarBearEntity.isBaby()) {
                        return true;
                    }
                }
            }

            PolarBearEntity.this.setAttackTarget(null);
            return false;
        }

        @Override
        protected double getFollowRange() {
            return super.getFollowRange() * 0.5;
        }
    }
}

