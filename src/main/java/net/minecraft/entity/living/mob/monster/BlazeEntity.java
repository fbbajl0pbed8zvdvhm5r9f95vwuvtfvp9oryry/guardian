package net.minecraft.entity.living.mob.monster;

import java.util.EnumSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.ai.pathing.PathBlockingType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class BlazeEntity extends MonsterEntity {
    private float eyeOffset = 0.5F;
    private int fireActivation;
    private static final DataAttribute<Byte> BLAZE_FLAGS = SyncedData.registerSerializer(BlazeEntity.class, DataSerializers.BYTE);

    public BlazeEntity(EntityType<? extends BlazeEntity> entityType, World world) {
        super(entityType, world);
        this.setPathfindingPenalty(PathBlockingType.WATER, -1.0F);
        this.setPathfindingPenalty(PathBlockingType.LAVA, 8.0F);
        this.setPathfindingPenalty(PathBlockingType.DANGER_FIRE, 0.0F);
        this.setPathfindingPenalty(PathBlockingType.DAMAGE_FIRE, 0.0F);
        this.xpDrop = 10;
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(4, new BlazeEntity.AttackGoal(this));
        this.goalSelector.addGoal(5, new WanderThroughVillageGoal(this, 1.0));
        this.goalSelector.addGoal(7, new WaterAvoidingWanderAroundGoal(this, 1.0, 0.0F));
        this.goalSelector.addGoal(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this).m_30474081());
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(6.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.23F);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(48.0);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(BLAZE_FLAGS, (byte)0);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_BLAZE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_BLAZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_BLAZE_DEATH;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightLevel() {
        return 15728880;
    }

    @Override
    public float getBrightness() {
        return 1.0F;
    }

    @Override
    public void mobTick() {
        if (!this.onGround && this.m_94091929().y < 0.0) {
            this.m_28162558(this.m_94091929().m_17023014(1.0, 0.6, 1.0));
        }

        if (this.world.isClient) {
            if (this.random.nextInt(24) == 0 && !this.isSilent()) {
                this.world
                    .playSound(
                        this.x + 0.5,
                        this.y + 0.5,
                        this.z + 0.5,
                        SoundEvents.ENTITY_BLAZE_BURN,
                        this.getSoundCategory(),
                        1.0F + this.random.nextFloat(),
                        this.random.nextFloat() * 0.7F + 0.3F,
                        false
                    );
            }

            for (int i = 0; i < 2; i++) {
                this.world
                    .addParticle(
                        ParticleTypes.LARGE_SMOKE,
                        this.x + (this.random.nextDouble() - 0.5) * this.m_64705399(),
                        this.y + this.random.nextDouble() * this.m_94915055(),
                        this.z + (this.random.nextDouble() - 0.5) * this.m_64705399(),
                        0.0,
                        0.0,
                        0.0
                    );
            }
        }

        super.mobTick();
    }

    @Override
    protected void mobAiTick() {
        if (this.isWetOrInBubbleColumn()) {
            this.takeDamage(DamageSource.DROWN, 1.0F);
        }

        this.fireActivation--;
        if (this.fireActivation <= 0) {
            this.fireActivation = 100;
            this.eyeOffset = 0.5F + (float)this.random.nextGaussian() * 3.0F;
        }

        LivingEntity livingEntity = this.getAttackTarget();
        if (livingEntity != null
            && livingEntity.y + livingEntity.getEyeHeight() > this.y + this.getEyeHeight() + this.eyeOffset
            && this.m_86340949(livingEntity)) {
            Vec3d vec3d = this.m_94091929();
            this.m_28162558(this.m_94091929().add(0.0, (0.3F - vec3d.y) * 0.3F, 0.0));
            this.velocityDirty = true;
        }

        super.mobAiTick();
    }

    @Override
    public void takeFallDamage(float f, float g) {
    }

    @Override
    public boolean isOnFire() {
        return this.isFireActive();
    }

    public boolean isFireActive() {
        return (this.syncedData.get(BLAZE_FLAGS) & 1) != 0;
    }

    public void setFireActive(boolean bl) {
        byte b = this.syncedData.get(BLAZE_FLAGS);
        if (bl) {
            b = (byte)(b | 1);
        } else {
            b = (byte)(b & -2);
        }

        this.syncedData.set(BLAZE_FLAGS, b);
    }

    static class AttackGoal extends Goal {
        private final BlazeEntity blaze;
        private int step;
        private int ticks;
        private int f_39276952;

        public AttackGoal(BlazeEntity blazeEntity) {
            this.blaze = blazeEntity;
            this.setControls(EnumSet.of(Goal.C_33472295.MOVE, Goal.C_33472295.LOOK));
        }

        @Override
        public boolean canStart() {
            LivingEntity livingEntity = this.blaze.getAttackTarget();
            return livingEntity != null && livingEntity.isAlive() && this.blaze.m_86340949(livingEntity);
        }

        @Override
        public void start() {
            this.step = 0;
        }

        @Override
        public void stop() {
            this.blaze.setFireActive(false);
            this.f_39276952 = 0;
        }

        @Override
        public void tick() {
            this.ticks--;
            LivingEntity livingEntity = this.blaze.getAttackTarget();
            if (livingEntity != null) {
                boolean bl = this.blaze.getMobVisibilityCache().canSee(livingEntity);
                if (bl) {
                    this.f_39276952++;
                } else {
                    this.f_39276952 = 0;
                }

                double d = this.blaze.squaredDistanceTo(livingEntity);
                if (d < 4.0) {
                    if (!bl) {
                        return;
                    }

                    if (this.ticks <= 0) {
                        this.ticks = 20;
                        this.blaze.tryDamage(livingEntity);
                    }

                    this.blaze.getMovementControl().update(livingEntity.x, livingEntity.y, livingEntity.z, 1.0);
                } else if (d < this.getFollowRange() * this.getFollowRange() && bl) {
                    double e = livingEntity.x - this.blaze.x;
                    double f = livingEntity.getShape().minY + livingEntity.m_94915055() / 2.0F - (this.blaze.y + this.blaze.m_94915055() / 2.0F);
                    double g = livingEntity.z - this.blaze.z;
                    if (this.ticks <= 0) {
                        this.step++;
                        if (this.step == 1) {
                            this.ticks = 60;
                            this.blaze.setFireActive(true);
                        } else if (this.step <= 4) {
                            this.ticks = 6;
                        } else {
                            this.ticks = 100;
                            this.step = 0;
                            this.blaze.setFireActive(false);
                        }

                        if (this.step > 1) {
                            float h = MathHelper.sqrt(MathHelper.sqrt(d)) * 0.5F;
                            this.blaze.world.m_92696259(null, 1018, new BlockPos(this.blaze), 0);

                            for (int i = 0; i < 1; i++) {
                                SmallFireballEntity smallFireballEntity = new SmallFireballEntity(
                                    this.blaze.world,
                                    this.blaze,
                                    e + this.blaze.getRandom().nextGaussian() * h,
                                    f,
                                    g + this.blaze.getRandom().nextGaussian() * h
                                );
                                smallFireballEntity.y = this.blaze.y + this.blaze.m_94915055() / 2.0F + 0.5;
                                this.blaze.world.addEntity(smallFireballEntity);
                            }
                        }
                    }

                    this.blaze.getLookControl().setLookatValues(livingEntity, 10.0F, 10.0F);
                } else {
                    this.blaze.getNavigation().stop();
                    if (this.f_39276952 < 5) {
                        this.blaze.getMovementControl().update(livingEntity.x, livingEntity.y, livingEntity.z, 1.0);
                    }
                }

                super.tick();
            }
        }

        private double getFollowRange() {
            EntityAttributeInstance entityAttributeInstance = this.blaze.getAttribute(EntityAttributes.FOLLOW_RANGE);
            return entityAttributeInstance == null ? 16.0 : entityAttributeInstance.get();
        }
    }
}

