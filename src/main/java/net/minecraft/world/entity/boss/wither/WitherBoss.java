package net.minecraft.world.entity.boss.wither;

import com.google.common.collect.ImmutableList;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvironmentInterface;
import net.fabricmc.api.EnvironmentInterfaces;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.PowerableMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@EnvironmentInterfaces({@EnvironmentInterface(
    value = EnvType.CLIENT,
    itf = PowerableMob.class
)})
public class WitherBoss extends Monster implements PowerableMob, RangedAttackMob {
    private static final EntityDataAccessor<Integer> DATA_TARGET_A;
    private static final EntityDataAccessor<Integer> DATA_TARGET_B;
    private static final EntityDataAccessor<Integer> DATA_TARGET_C;
    private static final List<EntityDataAccessor<Integer>> DATA_TARGETS;
    private static final EntityDataAccessor<Integer> DATA_ID_INV;
    private final float[] xRotHeads = new float[2];
    private final float[] yRotHeads = new float[2];
    private final float[] xRotOHeads = new float[2];
    private final float[] yRotOHeads = new float[2];
    private final int[] nextHeadUpdate = new int[2];
    private final int[] idleHeadUpdates = new int[2];
    private int destroyBlocksTick;
    private final ServerBossEvent bossEvent;
    private static final Predicate<LivingEntity> LIVING_ENTITY_SELECTOR;
    private static final TargetingConditions TARGETING_CONDITIONS;

    public WitherBoss(EntityType<? extends WitherBoss> entityType, Level level) {
        super(entityType, level);
        this.bossEvent = (ServerBossEvent)(new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS)).setDarkenScreen(true);
        this.setHealth(this.getMaxHealth());
        this.getNavigation().setCanFloat(true);
        this.xpReward = 50;
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new WitherDoNothingGoal());
        this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 40, 20.0F));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Mob.class, 0, false, false, LIVING_ENTITY_SELECTOR));
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_TARGET_A, 0);
        this.entityData.define(DATA_TARGET_B, 0);
        this.entityData.define(DATA_TARGET_C, 0);
        this.entityData.define(DATA_ID_INV, 0);
    }

    public void addAdditionalSaveData(CompoundTag compoundTag) {
        super.addAdditionalSaveData(compoundTag);
        compoundTag.putInt("Invul", this.getInvulnerableTicks());
    }

    public void readAdditionalSaveData(CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        this.setInvulnerableTicks(compoundTag.getInt("Invul"));
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getDisplayName());
        }

    }

    public void setCustomName(@Nullable Component component) {
        super.setCustomName(component);
        this.bossEvent.setName(this.getDisplayName());
    }

    protected SoundEvent getAmbientSound() {
        return SoundEvents.WITHER_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.WITHER_HURT;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }

    public void aiStep() {
        Vec3 vec3 = this.getDeltaMovement().multiply(1.0, 0.6, 1.0);
        if (!this.level.isClientSide && this.getAlternativeTarget(0) > 0) {
            Entity entity = this.level.getEntity(this.getAlternativeTarget(0));
            if (entity != null) {
                double d = vec3.y;
                if (this.getY() < entity.getY() || !this.isPowered() && this.getY() < entity.getY() + 5.0) {
                    d = Math.max(0.0, d);
                    d += 0.3 - d * 0.6000000238418579;
                }

                vec3 = new Vec3(vec3.x, d, vec3.z);
                Vec3 vec32 = new Vec3(entity.getX() - this.getX(), 0.0, entity.getZ() - this.getZ());
                if (getHorizontalDistanceSqr(vec32) > 9.0) {
                    Vec3 vec33 = vec32.normalize();
                    vec3 = vec3.add(vec33.x * 0.3 - vec3.x * 0.6, 0.0, vec33.z * 0.3 - vec3.z * 0.6);
                }
            }
        }

        this.setDeltaMovement(vec3);
        if (getHorizontalDistanceSqr(vec3) > 0.05) {
            this.yRot = (float)Mth.atan2(vec3.z, vec3.x) * 57.295776F - 90.0F;
        }

        super.aiStep();

        int j;
        for(j = 0; j < 2; ++j) {
            this.yRotOHeads[j] = this.yRotHeads[j];
            this.xRotOHeads[j] = this.xRotHeads[j];
        }

        int u;
        for(j = 0; j < 2; ++j) {
            u = this.getAlternativeTarget(j + 1);
            Entity entity2 = null;
            if (u > 0) {
                entity2 = this.level.getEntity(u);
            }

            if (entity2 != null) {
                double e = this.getHeadX(j + 1);
                double f = this.getHeadY(j + 1);
                double g = this.getHeadZ(j + 1);
                double h = entity2.getX() - e;
                double l = entity2.getEyeY() - f;
                double m = entity2.getZ() - g;
                double n = (double)Mth.sqrt(h * h + m * m);
                float o = (float)(Mth.atan2(m, h) * 57.2957763671875) - 90.0F;
                float p = (float)(-(Mth.atan2(l, n) * 57.2957763671875));
                this.xRotHeads[j] = this.rotlerp(this.xRotHeads[j], p, 40.0F);
                this.yRotHeads[j] = this.rotlerp(this.yRotHeads[j], o, 10.0F);
            } else {
                this.yRotHeads[j] = this.rotlerp(this.yRotHeads[j], this.yBodyRot, 10.0F);
            }
        }

        boolean bl = this.isPowered();

        for(u = 0; u < 3; ++u) {
            double r = this.getHeadX(u);
            double s = this.getHeadY(u);
            double t = this.getHeadZ(u);
            this.level.addParticle(ParticleTypes.SMOKE, r + this.random.nextGaussian() * 0.30000001192092896, s + this.random.nextGaussian() * 0.30000001192092896, t + this.random.nextGaussian() * 0.30000001192092896, 0.0, 0.0, 0.0);
            if (bl && this.level.random.nextInt(4) == 0) {
                this.level.addParticle(ParticleTypes.ENTITY_EFFECT, r + this.random.nextGaussian() * 0.30000001192092896, s + this.random.nextGaussian() * 0.30000001192092896, t + this.random.nextGaussian() * 0.30000001192092896, 0.699999988079071, 0.699999988079071, 0.5);
            }
        }

        if (this.getInvulnerableTicks() > 0) {
            for(u = 0; u < 3; ++u) {
                this.level.addParticle(ParticleTypes.ENTITY_EFFECT, this.getX() + this.random.nextGaussian(), this.getY() + (double)(this.random.nextFloat() * 3.3F), this.getZ() + this.random.nextGaussian(), 0.699999988079071, 0.699999988079071, 0.8999999761581421);
            }
        }

    }

    protected void customServerAiStep() {
        int j;
        if (this.getInvulnerableTicks() > 0) {
            j = this.getInvulnerableTicks() - 1;
            this.bossEvent.setProgress(1.0F - (float)j / 220.0F);
            if (j <= 0) {
                Explosion.BlockInteraction blockInteraction = this.level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) ? Explosion.BlockInteraction.DESTROY : Explosion.BlockInteraction.NONE;
                this.level.explode(this, this.getX(), this.getEyeY(), this.getZ(), 7.0F, false, blockInteraction);
                if (!this.isSilent()) {
                    this.level.globalLevelEvent(1023, this.blockPosition(), 0);
                }
            }

            this.setInvulnerableTicks(j);
            if (this.tickCount % 10 == 0) {
                this.heal(10.0F);
            }

        } else {
            super.customServerAiStep();

            int n;
            for(j = 1; j < 3; ++j) {
                if (this.tickCount >= this.nextHeadUpdate[j - 1]) {
                    this.nextHeadUpdate[j - 1] = this.tickCount + 10 + this.random.nextInt(10);
                    if (this.level.getDifficulty() == Difficulty.NORMAL || this.level.getDifficulty() == Difficulty.HARD) {
                        int[] var10000 = this.idleHeadUpdates;
                        int var10001 = j - 1;
                        int var10003 = var10000[j - 1];
                        var10000[var10001] = var10000[j - 1] + 1;
                        if (var10003 > 15) {
                            float f = 10.0F;
                            float g = 5.0F;
                            double d = Mth.nextDouble(this.random, this.getX() - 10.0, this.getX() + 10.0);
                            double e = Mth.nextDouble(this.random, this.getY() - 5.0, this.getY() + 5.0);
                            double h = Mth.nextDouble(this.random, this.getZ() - 10.0, this.getZ() + 10.0);
                            this.performRangedAttack(j + 1, d, e, h, true);
                            this.idleHeadUpdates[j - 1] = 0;
                        }
                    }

                    n = this.getAlternativeTarget(j);
                    if (n > 0) {
                        Entity entity = this.level.getEntity(n);
                        if (entity != null && entity.isAlive() && !(this.distanceToSqr(entity) > 900.0) && this.canSee(entity)) {
                            if (entity instanceof Player && ((Player)entity).getAbilities().invulnerable) {
                                this.setAlternativeTarget(j, 0);
                            } else {
                                this.performRangedAttack(j + 1, (LivingEntity)entity);
                                this.nextHeadUpdate[j - 1] = this.tickCount + 40 + this.random.nextInt(20);
                                this.idleHeadUpdates[j - 1] = 0;
                            }
                        } else {
                            this.setAlternativeTarget(j, 0);
                        }
                    } else {
                        List<LivingEntity> list = this.level.getNearbyEntities(LivingEntity.class, TARGETING_CONDITIONS, this, this.getBoundingBox().inflate(20.0, 8.0, 20.0));

                        for(int l = 0; l < 10 && !list.isEmpty(); ++l) {
                            LivingEntity livingEntity = (LivingEntity)list.get(this.random.nextInt(list.size()));
                            if (livingEntity != this && livingEntity.isAlive() && this.canSee(livingEntity)) {
                                if (livingEntity instanceof Player) {
                                    if (!((Player)livingEntity).getAbilities().invulnerable) {
                                        this.setAlternativeTarget(j, livingEntity.getId());
                                    }
                                } else {
                                    this.setAlternativeTarget(j, livingEntity.getId());
                                }
                                break;
                            }

                            list.remove(livingEntity);
                        }
                    }
                }
            }

            if (this.getTarget() != null) {
                this.setAlternativeTarget(0, this.getTarget().getId());
            } else {
                this.setAlternativeTarget(0, 0);
            }

            if (this.destroyBlocksTick > 0) {
                --this.destroyBlocksTick;
                if (this.destroyBlocksTick == 0 && this.level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
                    j = Mth.floor(this.getY());
                    n = Mth.floor(this.getX());
                    int o = Mth.floor(this.getZ());
                    boolean bl = false;

                    for(int p = -1; p <= 1; ++p) {
                        for(int q = -1; q <= 1; ++q) {
                            for(int r = 0; r <= 3; ++r) {
                                int s = n + p;
                                int t = j + r;
                                int u = o + q;
                                BlockPos blockPos = new BlockPos(s, t, u);
                                BlockState blockState = this.level.getBlockState(blockPos);
                                if (canDestroy(blockState)) {
                                    bl = this.level.destroyBlock(blockPos, true, this) || bl;
                                }
                            }
                        }
                    }

                    if (bl) {
                        this.level.levelEvent((Player)null, 1022, this.blockPosition(), 0);
                    }
                }
            }

            if (this.tickCount % 20 == 0) {
                this.heal(1.0F);
            }

            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        }
    }

    public static boolean canDestroy(BlockState blockState) {
        return !blockState.isAir() && !blockState.is(BlockTags.WITHER_IMMUNE);
    }

    public void makeInvulnerable() {
        this.setInvulnerableTicks(220);
        this.bossEvent.setProgress(0.0F);
        this.setHealth(this.getMaxHealth() / 3.0F);
    }

    public void makeStuckInBlock(BlockState blockState, Vec3 vec3) {
    }

    public void startSeenByPlayer(ServerPlayer serverPlayer) {
        super.startSeenByPlayer(serverPlayer);
        this.bossEvent.addPlayer(serverPlayer);
    }

    public void stopSeenByPlayer(ServerPlayer serverPlayer) {
        super.stopSeenByPlayer(serverPlayer);
        this.bossEvent.removePlayer(serverPlayer);
    }

    private double getHeadX(int i) {
        if (i <= 0) {
            return this.getX();
        } else {
            float f = (this.yBodyRot + (float)(180 * (i - 1))) * 0.017453292F;
            float g = Mth.cos(f);
            return this.getX() + (double)g * 1.3;
        }
    }

    private double getHeadY(int i) {
        return i <= 0 ? this.getY() + 3.0 : this.getY() + 2.2;
    }

    private double getHeadZ(int i) {
        if (i <= 0) {
            return this.getZ();
        } else {
            float f = (this.yBodyRot + (float)(180 * (i - 1))) * 0.017453292F;
            float g = Mth.sin(f);
            return this.getZ() + (double)g * 1.3;
        }
    }

    private float rotlerp(float f, float g, float h) {
        float i = Mth.wrapDegrees(g - f);
        if (i > h) {
            i = h;
        }

        if (i < -h) {
            i = -h;
        }

        return f + i;
    }

    private void performRangedAttack(int i, LivingEntity livingEntity) {
        this.performRangedAttack(i, livingEntity.getX(), livingEntity.getY() + (double)livingEntity.getEyeHeight() * 0.5, livingEntity.getZ(), i == 0 && this.random.nextFloat() < 0.001F);
    }

    private void performRangedAttack(int i, double d, double e, double f, boolean bl) {
        if (!this.isSilent()) {
            this.level.levelEvent((Player)null, 1024, this.blockPosition(), 0);
        }

        double g = this.getHeadX(i);
        double h = this.getHeadY(i);
        double j = this.getHeadZ(i);
        double k = d - g;
        double l = e - h;
        double m = f - j;
        WitherSkull witherSkull = new WitherSkull(this.level, this, k, l, m);
        witherSkull.setOwner(this);
        if (bl) {
            witherSkull.setDangerous(true);
        }

        witherSkull.setPosRaw(g, h, j);
        this.level.addFreshEntity(witherSkull);
    }

    public void performRangedAttack(LivingEntity livingEntity, float f) {
        this.performRangedAttack(0, livingEntity);
    }

    public boolean hurt(DamageSource damageSource, float f) {
        if (this.isInvulnerableTo(damageSource)) {
            return false;
        } else if (damageSource != DamageSource.DROWN && !(damageSource.getEntity() instanceof WitherBoss)) {
            if (this.getInvulnerableTicks() > 0 && damageSource != DamageSource.OUT_OF_WORLD) {
                return false;
            } else {
                Entity entity2;
                if (this.isPowered()) {
                    entity2 = damageSource.getDirectEntity();
                    if (entity2 instanceof AbstractArrow) {
                        return false;
                    }
                }

                entity2 = damageSource.getEntity();
                if (entity2 != null && !(entity2 instanceof Player) && entity2 instanceof LivingEntity && ((LivingEntity)entity2).getMobType() == this.getMobType()) {
                    return false;
                } else {
                    if (this.destroyBlocksTick <= 0) {
                        this.destroyBlocksTick = 20;
                    }

                    for(int i = 0; i < this.idleHeadUpdates.length; ++i) {
                        int[] var10000 = this.idleHeadUpdates;
                        var10000[i] += 3;
                    }

                    return super.hurt(damageSource, f);
                }
            }
        } else {
            return false;
        }
    }

    protected void dropCustomDeathLoot(DamageSource damageSource, int i, boolean bl) {
        super.dropCustomDeathLoot(damageSource, i, bl);
        ItemEntity itemEntity = this.spawnAtLocation(Items.NETHER_STAR);
        if (itemEntity != null) {
            itemEntity.setExtendedLifetime();
        }

    }

    public void checkDespawn() {
        if (this.level.getDifficulty() == Difficulty.PEACEFUL && this.shouldDespawnInPeaceful()) {
            this.discard();
        } else {
            this.noActionTime = 0;
        }
    }

    public boolean causeFallDamage(float f, float g, DamageSource damageSource) {
        return false;
    }

    public boolean addEffect(MobEffectInstance mobEffectInstance) {
        return false;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 300.0).add(Attributes.MOVEMENT_SPEED, 0.6000000238418579).add(Attributes.FOLLOW_RANGE, 40.0).add(Attributes.ARMOR, 4.0);
    }

    @Environment(EnvType.CLIENT)
    public float getHeadYRot(int i) {
        return this.yRotHeads[i];
    }

    @Environment(EnvType.CLIENT)
    public float getHeadXRot(int i) {
        return this.xRotHeads[i];
    }

    public int getInvulnerableTicks() {
        return (Integer)this.entityData.get(DATA_ID_INV);
    }

    public void setInvulnerableTicks(int i) {
        this.entityData.set(DATA_ID_INV, i);
    }

    public int getAlternativeTarget(int i) {
        return (Integer)this.entityData.get((EntityDataAccessor)DATA_TARGETS.get(i));
    }

    public void setAlternativeTarget(int i, int j) {
        this.entityData.set((EntityDataAccessor)DATA_TARGETS.get(i), j);
    }

    public boolean isPowered() {
        return this.getHealth() <= this.getMaxHealth() / 2.0F;
    }

    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    protected boolean canRide(Entity entity) {
        return false;
    }

    public boolean canChangeDimensions() {
        return false;
    }

    public boolean canBeAffected(MobEffectInstance mobEffectInstance) {
        return mobEffectInstance.getEffect() == MobEffects.WITHER ? false : super.canBeAffected(mobEffectInstance);
    }

    static {
        DATA_TARGET_A = SynchedEntityData.defineId(WitherBoss.class, EntityDataSerializers.INT);
        DATA_TARGET_B = SynchedEntityData.defineId(WitherBoss.class, EntityDataSerializers.INT);
        DATA_TARGET_C = SynchedEntityData.defineId(WitherBoss.class, EntityDataSerializers.INT);
        DATA_TARGETS = ImmutableList.of(DATA_TARGET_A, DATA_TARGET_B, DATA_TARGET_C);
        DATA_ID_INV = SynchedEntityData.defineId(WitherBoss.class, EntityDataSerializers.INT);
        LIVING_ENTITY_SELECTOR = (livingEntity) -> {
            return livingEntity.getMobType() != MobType.UNDEAD && livingEntity.attackable();
        };
        TARGETING_CONDITIONS = (new TargetingConditions()).range(20.0).selector(LIVING_ENTITY_SELECTOR);
    }

    class WitherDoNothingGoal extends Goal {
        public WitherDoNothingGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP, Goal.Flag.LOOK));
        }

        public boolean canUse() {
            return WitherBoss.this.getInvulnerableTicks() > 0;
        }
    }
}

