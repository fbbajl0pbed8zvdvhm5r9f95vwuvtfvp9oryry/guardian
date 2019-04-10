package net.minecraft.entity.living.mob.monster;

import java.util.EnumSet;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobType;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.ai.control.LookControl;
import net.minecraft.entity.ai.control.MovementControl;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageGoal;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.ai.pathing.WaterPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class GuardianEntity extends MonsterEntity {
    private static final DataAttribute<Boolean> SPIKES_RETRACTED = SyncedData.registerSerializer(GuardianEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Integer> BEAM_TARGET_ID = SyncedData.registerSerializer(GuardianEntity.class, DataSerializers.INTEGER);
    protected float tailAngle;
    protected float prevTailAngle;
    protected float spikesExtensionRate;
    protected float spikesExtension;
    protected float prevSpikesExtension;
    private LivingEntity cachedBeamTarget;
    private int beamTicks;
    private boolean flopping;
    protected WanderAroundGoal wanderGoal;

    public GuardianEntity(EntityType<? extends GuardianEntity> entityType, World world) {
        super(entityType, world);
        this.xpDrop = 10;
        this.movementControl = new GuardianEntity.GuardianMovementControl(this);
        this.tailAngle = this.random.nextFloat();
        this.prevTailAngle = this.tailAngle;
    }

    @Override
    protected void initGoals() {
        WanderThroughVillageGoal wanderThroughVillageGoal = new WanderThroughVillageGoal(this, 1.0);
        this.wanderGoal = new WanderAroundGoal(this, 1.0, 80);
        this.goalSelector.addGoal(4, new GuardianEntity.GuardianAttackEntityGoal(this));
        this.goalSelector.addGoal(5, wanderThroughVillageGoal);
        this.goalSelector.addGoal(7, this.wanderGoal);
        this.goalSelector.addGoal(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(8, new LookAtEntityGoal(this, GuardianEntity.class, 12.0F, 0.01F));
        this.goalSelector.addGoal(9, new LookAroundGoal(this));
        this.wanderGoal.setControls(EnumSet.of(Goal.C_33472295.MOVE, Goal.C_33472295.LOOK));
        wanderThroughVillageGoal.setControls(EnumSet.of(Goal.C_33472295.MOVE, Goal.C_33472295.LOOK));
        this.targetSelector.addGoal(1, new ActiveTargetGoal<>(this, LivingEntity.class, 10, true, false, new GuardianEntity.GuardianTargetValidator(this)));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(6.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.5);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(16.0);
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(30.0);
    }

    @Override
    protected PathNavigation createNavigation(World world) {
        return new WaterPathNavigation(this, world);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(SPIKES_RETRACTED, false);
        this.syncedData.register(BEAM_TARGET_ID, 0);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public MobType getMobType() {
        return MobType.WATER;
    }

    public boolean isMoving() {
        return this.syncedData.get(SPIKES_RETRACTED);
    }

    private void setMoving(boolean bl) {
        this.syncedData.set(SPIKES_RETRACTED, bl);
    }

    public int getAttackChargeTime() {
        return 80;
    }

    private void setBeamTag(int i) {
        this.syncedData.set(BEAM_TARGET_ID, i);
    }

    public boolean hasBeamTarget() {
        return this.syncedData.get(BEAM_TARGET_ID) != 0;
    }

    @Nullable
    public LivingEntity getLaserTarget() {
        if (!this.hasBeamTarget()) {
            return null;
        }

        if (this.world.isClient) {
            if (this.cachedBeamTarget != null) {
                return this.cachedBeamTarget;
            } else {
                Entity entity = this.world.getEntity(this.syncedData.get(BEAM_TARGET_ID));
                if (entity instanceof LivingEntity) {
                    this.cachedBeamTarget = (LivingEntity)entity;
                    return this.cachedBeamTarget;
                } else {
                    return null;
                }
            }
        } else {
            return this.getAttackTarget();
        }
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        super.onDataValueChanged(dataAttribute);
        if (BEAM_TARGET_ID.equals(dataAttribute)) {
            this.beamTicks = 0;
            this.cachedBeamTarget = null;
        }
    }

    @Override
    public int getAmbientSoundInterval() {
        return 160;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isInWaterOrInBubbleColumn() ? SoundEvents.ENTITY_GUARDIAN_AMBIENT : SoundEvents.ENTITY_GUARDIAN_AMBIENT_LAND;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return this.isInWaterOrInBubbleColumn() ? SoundEvents.ENTITY_GUARDIAN_HURT : SoundEvents.ENTITY_GUARDIAN_HURT_LAND;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isInWaterOrInBubbleColumn() ? SoundEvents.ENTITY_GUARDIAN_DEATH : SoundEvents.ENTITY_GUARDIAN_DEATH_LAND;
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected float m_86089714(C_76709098 c_76709098, C_40419101 c_40419101) {
        return c_40419101.f_84971353 * 0.5F;
    }

    @Override
    public float getPathfindingFavor(BlockPos blockPos, WorldView worldView) {
        return worldView.getFluidState(blockPos).is(FluidTags.WATER)
            ? 10.0F + worldView.getBrightness(blockPos) - 0.5F
            : super.getPathfindingFavor(blockPos, worldView);
    }

    @Override
    public void mobTick() {
        if (this.isAlive()) {
            if (this.world.isClient) {
                this.prevTailAngle = this.tailAngle;
                if (!this.isInWater()) {
                    this.spikesExtensionRate = 2.0F;
                    Vec3d vec3d = this.m_94091929();
                    if (vec3d.y > 0.0 && this.flopping && !this.isSilent()) {
                        this.world.playSound(this.x, this.y, this.z, this.getFlopSoundEvent(), this.getSoundCategory(), 1.0F, 1.0F, false);
                    }

                    this.flopping = vec3d.y < 0.0 && this.world.isSolidBlockingCube(new BlockPos(this).down(), this);
                } else if (this.isMoving()) {
                    if (this.spikesExtensionRate < 0.5F) {
                        this.spikesExtensionRate = 4.0F;
                    } else {
                        this.spikesExtensionRate = this.spikesExtensionRate + (0.5F - this.spikesExtensionRate) * 0.1F;
                    }
                } else {
                    this.spikesExtensionRate = this.spikesExtensionRate + (0.125F - this.spikesExtensionRate) * 0.2F;
                }

                this.tailAngle = this.tailAngle + this.spikesExtensionRate;
                this.prevSpikesExtension = this.spikesExtension;
                if (!this.isInWaterOrInBubbleColumn()) {
                    this.spikesExtension = this.random.nextFloat();
                } else if (this.isMoving()) {
                    this.spikesExtension = this.spikesExtension + (0.0F - this.spikesExtension) * 0.25F;
                } else {
                    this.spikesExtension = this.spikesExtension + (1.0F - this.spikesExtension) * 0.06F;
                }

                if (this.isMoving() && this.isInWater()) {
                    Vec3d vec3d2 = this.getRotationVec(0.0F);

                    for (int i = 0; i < 2; i++) {
                        this.world
                            .addParticle(
                                ParticleTypes.BUBBLE,
                                this.x + (this.random.nextDouble() - 0.5) * this.m_64705399() - vec3d2.x * 1.5,
                                this.y + this.random.nextDouble() * this.m_94915055() - vec3d2.y * 1.5,
                                this.z + (this.random.nextDouble() - 0.5) * this.m_64705399() - vec3d2.z * 1.5,
                                0.0,
                                0.0,
                                0.0
                            );
                    }
                }

                if (this.hasBeamTarget()) {
                    if (this.beamTicks < this.getAttackChargeTime()) {
                        this.beamTicks++;
                    }

                    LivingEntity livingEntity = this.getLaserTarget();
                    if (livingEntity != null) {
                        this.getLookControl().setLookatValues(livingEntity, 90.0F, 90.0F);
                        this.getLookControl().tick();
                        double d = this.getBeamProgress(0.0F);
                        double e = livingEntity.x - this.x;
                        double f = livingEntity.y + livingEntity.m_94915055() * 0.5F - (this.y + this.getEyeHeight());
                        double g = livingEntity.z - this.z;
                        double h = Math.sqrt(e * e + f * f + g * g);
                        e /= h;
                        f /= h;
                        g /= h;
                        double j = this.random.nextDouble();

                        while (j < h) {
                            j += 1.8 - d + this.random.nextDouble() * (1.7 - d);
                            this.world.addParticle(ParticleTypes.BUBBLE, this.x + e * j, this.y + f * j + this.getEyeHeight(), this.z + g * j, 0.0, 0.0, 0.0);
                        }
                    }
                }
            }

            if (this.isInWaterOrInBubbleColumn()) {
                this.setBreath(300);
            } else if (this.onGround) {
                this.m_28162558(this.m_94091929().add((this.random.nextFloat() * 2.0F - 1.0F) * 0.4F, 0.5, (this.random.nextFloat() * 2.0F - 1.0F) * 0.4F));
                this.yaw = this.random.nextFloat() * 360.0F;
                this.onGround = false;
                this.velocityDirty = true;
            }

            if (this.hasBeamTarget()) {
                this.yaw = this.headYaw;
            }
        }

        super.mobTick();
    }

    protected SoundEvent getFlopSoundEvent() {
        return SoundEvents.ENTITY_GUARDIAN_FLOP;
    }

    @Environment(EnvType.CLIENT)
    public float getTailAngle(float f) {
        return MathHelper.m_59757993(f, this.prevTailAngle, this.tailAngle);
    }

    @Environment(EnvType.CLIENT)
    public float getSpikesExtension(float f) {
        return MathHelper.m_59757993(f, this.prevSpikesExtension, this.spikesExtension);
    }

    public float getBeamProgress(float f) {
        return (this.beamTicks + f) / this.getAttackChargeTime();
    }

    @Override
    protected boolean canSpawnAtLightLevel() {
        return true;
    }

    @Override
    public boolean isUnobstructed(WorldView worldView) {
        return worldView.isUnobstructed(this);
    }

    @Override
    public boolean canSpawn(WorldAccess worldAccess, C_31453009 c_31453009) {
        return (this.random.nextInt(20) == 0 || !worldAccess.hasSkyAccessIgnoreLiquids(new BlockPos(this))) && super.canSpawn(worldAccess, c_31453009);
    }

    @Override
    protected boolean m_43670345(WorldAccess worldAccess, C_31453009 c_31453009, BlockPos blockPos) {
        return worldAccess.getFluidState(blockPos).is(FluidTags.WATER);
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (!this.isMoving() && !damageSource.getMagic() && damageSource.getSource() instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)damageSource.getSource();
            if (!damageSource.isExplosive()) {
                livingEntity.takeDamage(DamageSource.thorns(this), 2.0F);
            }
        }

        if (this.wanderGoal != null) {
            this.wanderGoal.updateGoal();
        }

        return super.takeDamage(damageSource, f);
    }

    @Override
    public int getLookPitchSpeed() {
        return 180;
    }

    @Override
    public void moveRelative(Vec3d vec3d) {
        if (this.isLocallyControlled() && this.isInWater()) {
            this.updateVelocity(0.1F, vec3d);
            this.move(MoverType.SELF, this.m_94091929());
            this.m_28162558(this.m_94091929().scale(0.9));
            if (!this.isMoving() && this.getAttackTarget() == null) {
                this.m_28162558(this.m_94091929().add(0.0, -0.005, 0.0));
            }
        } else {
            super.moveRelative(vec3d);
        }
    }

    static class GuardianAttackEntityGoal extends Goal {
        private final GuardianEntity guardianEntity;
        private int attackChargeTicks;
        private final boolean elder;

        public GuardianAttackEntityGoal(GuardianEntity guardianEntity) {
            this.guardianEntity = guardianEntity;
            this.elder = guardianEntity instanceof ElderGuardianEntity;
            this.setControls(EnumSet.of(Goal.C_33472295.MOVE, Goal.C_33472295.LOOK));
        }

        @Override
        public boolean canStart() {
            LivingEntity livingEntity = this.guardianEntity.getAttackTarget();
            return livingEntity != null && livingEntity.isAlive();
        }

        @Override
        public boolean shouldContinue() {
            return super.shouldContinue() && (this.elder || this.guardianEntity.squaredDistanceTo(this.guardianEntity.getAttackTarget()) > 9.0);
        }

        @Override
        public void start() {
            this.attackChargeTicks = -10;
            this.guardianEntity.getNavigation().stop();
            this.guardianEntity.getLookControl().setLookatValues(this.guardianEntity.getAttackTarget(), 90.0F, 90.0F);
            this.guardianEntity.velocityDirty = true;
        }

        @Override
        public void stop() {
            this.guardianEntity.setBeamTag(0);
            this.guardianEntity.setAttackTarget(null);
            this.guardianEntity.wanderGoal.updateGoal();
        }

        @Override
        public void tick() {
            LivingEntity livingEntity = this.guardianEntity.getAttackTarget();
            this.guardianEntity.getNavigation().stop();
            this.guardianEntity.getLookControl().setLookatValues(livingEntity, 90.0F, 90.0F);
            if (!this.guardianEntity.canSee(livingEntity)) {
                this.guardianEntity.setAttackTarget(null);
            } else {
                this.attackChargeTicks++;
                if (this.attackChargeTicks == 0) {
                    this.guardianEntity.setBeamTag(this.guardianEntity.getAttackTarget().getNetworkId());
                    this.guardianEntity.world.doEntityEvent(this.guardianEntity, (byte)21);
                } else if (this.attackChargeTicks >= this.guardianEntity.getAttackChargeTime()) {
                    float f = 1.0F;
                    if (this.guardianEntity.world.getDifficulty() == Difficulty.HARD) {
                        f += 2.0F;
                    }

                    if (this.elder) {
                        f += 2.0F;
                    }

                    livingEntity.takeDamage(DamageSource.magic(this.guardianEntity, this.guardianEntity), f);
                    livingEntity.takeDamage(
                        DamageSource.mob(this.guardianEntity), (float)this.guardianEntity.getAttribute(EntityAttributes.ATTACK_DAMAGE).get()
                    );
                    this.guardianEntity.setAttackTarget(null);
                }

                super.tick();
            }
        }
    }

    static class GuardianMovementControl extends MovementControl {
        private final GuardianEntity guardianEntity;

        public GuardianMovementControl(GuardianEntity guardianEntity) {
            super(guardianEntity);
            this.guardianEntity = guardianEntity;
        }

        @Override
        public void tick() {
            if (this.operation == MovementControl.Operation.MOVE_TO && !this.guardianEntity.getNavigation().isDone()) {
                Vec3d vec3d = new Vec3d(this.x - this.guardianEntity.x, this.y - this.guardianEntity.y, this.z - this.guardianEntity.z);
                double d = vec3d.length();
                double e = vec3d.x / d;
                double f = vec3d.y / d;
                double g = vec3d.z / d;
                float h = (float)(MathHelper.fastAtan2(vec3d.z, vec3d.x) * 180.0F / (float)Math.PI) - 90.0F;
                this.guardianEntity.yaw = this.clampAndWrapAngle(this.guardianEntity.yaw, h, 90.0F);
                this.guardianEntity.bodyYaw = this.guardianEntity.yaw;
                float i = (float)(this.speed * this.guardianEntity.getAttribute(EntityAttributes.MOVEMENT_SPEED).get());
                float j = MathHelper.m_59757993(0.125F, this.guardianEntity.getSpeed(), i);
                this.guardianEntity.setSpeed(j);
                double k = Math.sin((this.guardianEntity.ticks + this.guardianEntity.getNetworkId()) * 0.5) * 0.05;
                double l = Math.cos(this.guardianEntity.yaw * (float) (Math.PI / 180.0));
                double m = Math.sin(this.guardianEntity.yaw * (float) (Math.PI / 180.0));
                double n = Math.sin((this.guardianEntity.ticks + this.guardianEntity.getNetworkId()) * 0.75) * 0.05;
                this.guardianEntity.m_28162558(this.guardianEntity.m_94091929().add(k * l, n * (m + l) * 0.25 + j * f * 0.1, k * m));
                LookControl lookControl = this.guardianEntity.getLookControl();
                double o = this.guardianEntity.x + e * 2.0;
                double p = this.guardianEntity.getEyeHeight() + this.guardianEntity.y + f / d;
                double q = this.guardianEntity.z + g * 2.0;
                double r = lookControl.getLookX();
                double s = lookControl.getLookY();
                double t = lookControl.getLookZ();
                if (!lookControl.isLookingAtSpecificPosition()) {
                    r = o;
                    s = p;
                    t = q;
                }

                this.guardianEntity
                    .getLookControl()
                    .lookAt(MathHelper.m_23874002(0.125, r, o), MathHelper.m_23874002(0.125, s, p), MathHelper.m_23874002(0.125, t, q), 10.0F, 40.0F);
                this.guardianEntity.setMoving(true);
            } else {
                this.guardianEntity.setSpeed(0.0F);
                this.guardianEntity.setMoving(false);
            }
        }
    }

    static class GuardianTargetValidator implements Predicate<LivingEntity> {
        private final GuardianEntity guardianEntity;

        public GuardianTargetValidator(GuardianEntity guardianEntity) {
            this.guardianEntity = guardianEntity;
        }

        public boolean test(@Nullable LivingEntity livingEntity) {
            return (livingEntity instanceof PlayerEntity || livingEntity instanceof SquidEntity) && livingEntity.squaredDistanceTo(this.guardianEntity) > 9.0;
        }
    }
}

