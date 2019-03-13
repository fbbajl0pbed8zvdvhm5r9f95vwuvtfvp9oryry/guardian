package net.minecraft.entity.living.mob.monster.boss;

import com.google.common.collect.ImmutableList;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.monster.RangedAttackMob;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerBossEvent;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.BlockTags;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_33411697;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public class WitherEntity extends MonsterEntity implements RangedAttackMob {
    private static final DataAttribute<Integer> TRACKED_ENTITY_ID_1 = SyncedData.registerSerializer(WitherEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Integer> TRACKED_ENTITY_ID_2 = SyncedData.registerSerializer(WitherEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Integer> TRACKED_ENTITY_ID_3 = SyncedData.registerSerializer(WitherEntity.class, DataSerializers.INTEGER);
    private static final List<DataAttribute<Integer>> TRACKED_ENTITY_IDS = ImmutableList.of(TRACKED_ENTITY_ID_1, TRACKED_ENTITY_ID_2, TRACKED_ENTITY_ID_3);
    private static final DataAttribute<Integer> INVUL_TIMER = SyncedData.registerSerializer(WitherEntity.class, DataSerializers.INTEGER);
    private static final C_33411697 f_28057034 = new C_33411697().m_19840068(20.0);
    private final float[] sideHeadPitches = new float[2];
    private final float[] sideHeadYaws = new float[2];
    private final float[] prevSideHeadPitches = new float[2];
    private final float[] prevSideHeadYaws = new float[2];
    private final int[] skullCooldowns = new int[2];
    private final int[] chargedSkullCooldowns = new int[2];
    private int blockBreakingCooldown;
    private final ServerBossEvent bossBar = (ServerBossEvent)new ServerBossEvent(
            this.getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS
        )
        .setHasScreenEffects(true);
    private static final Predicate<LivingEntity> UNDEAD_FILTER = livingEntity -> livingEntity.getMobType() != MobType.UNDEAD && livingEntity.canAttack();

    public WitherEntity(EntityType<? extends WitherEntity> entityType, World world) {
        super(entityType, world);
        this.setHealth(this.getMaxHealth());
        this.immuneToFire = true;
        this.getNavigation().setCanFloat(true);
        this.xpDrop = 50;
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new WitherEntity.DescendAtHalfHealthGoal());
        this.goalSelector.addGoal(2, new ProjectileAttackGoal(this, 1.0, 40, 20.0F));
        this.goalSelector.addGoal(5, new WaterAvoidingWanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(7, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this));
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, MobEntity.class, 0, false, false, UNDEAD_FILTER));
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(TRACKED_ENTITY_ID_1, 0);
        this.syncedData.register(TRACKED_ENTITY_ID_2, 0);
        this.syncedData.register(TRACKED_ENTITY_ID_3, 0);
        this.syncedData.register(INVUL_TIMER, 0);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("Invul", this.getInvulnerabilityTimer());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setInvulnerabilityTimer(nbtCompound.getInt("Invul"));
        if (this.m_60429993()) {
            this.bossBar.setName(this.getDisplayName());
        }
    }

    @Override
    public void setCustomName(@Nullable Text text) {
        super.setCustomName(text);
        this.bossBar.setName(this.getDisplayName());
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_WITHER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_WITHER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_WITHER_DEATH;
    }

    @Override
    public void mobTick() {
        Vec3d vec3d = this.m_94091929().m_17023014(1.0, 0.6, 1.0);
        if (!this.world.isClient && this.getTrackedEntityId(0) > 0) {
            Entity entity = this.world.getEntity(this.getTrackedEntityId(0));
            if (entity != null) {
                double d = vec3d.y;
                if (this.y < entity.y || !this.isAtHalfHealth() && this.y < entity.y + 5.0) {
                    d = Math.max(0.0, d);
                    d += 0.3 - d * 0.6F;
                }

                vec3d = new Vec3d(vec3d.x, d, vec3d.z);
                Vec3d vec3d2 = new Vec3d(entity.x - this.x, 0.0, entity.z - this.z);
                if (m_23572928(vec3d2) > 9.0) {
                    Vec3d vec3d3 = vec3d2.normalize();
                    vec3d = vec3d.add(vec3d3.x * 0.3 - vec3d.x * 0.6, 0.0, vec3d3.z * 0.3 - vec3d.z * 0.6);
                }
            }
        }

        this.m_28162558(vec3d);
        if (m_23572928(vec3d) > 0.05) {
            this.yaw = (float)MathHelper.fastAtan2(vec3d.z, vec3d.x) * (180.0F / (float)Math.PI) - 90.0F;
        }

        super.mobTick();

        for (int i = 0; i < 2; i++) {
            this.prevSideHeadYaws[i] = this.sideHeadYaws[i];
            this.prevSideHeadPitches[i] = this.sideHeadPitches[i];
        }

        for (int j = 0; j < 2; j++) {
            int k = this.getTrackedEntityId(j + 1);
            Entity entity2 = null;
            if (k > 0) {
                entity2 = this.world.getEntity(k);
            }

            if (entity2 != null) {
                double e = this.getHeadX(j + 1);
                double f = this.getHeadY(j + 1);
                double g = this.getHeadZ(j + 1);
                double h = entity2.x - e;
                double l = entity2.y + entity2.getEyeHeight() - f;
                double m = entity2.z - g;
                double n = MathHelper.sqrt(h * h + m * m);
                float o = (float)(MathHelper.fastAtan2(m, h) * 180.0F / (float)Math.PI) - 90.0F;
                float p = (float)(-(MathHelper.fastAtan2(l, n) * 180.0F / (float)Math.PI));
                this.sideHeadPitches[j] = this.getNextAngle(this.sideHeadPitches[j], p, 40.0F);
                this.sideHeadYaws[j] = this.getNextAngle(this.sideHeadYaws[j], o, 10.0F);
            } else {
                this.sideHeadYaws[j] = this.getNextAngle(this.sideHeadYaws[j], this.bodyYaw, 10.0F);
            }
        }

        boolean bl = this.isAtHalfHealth();

        for (int q = 0; q < 3; q++) {
            double r = this.getHeadX(q);
            double s = this.getHeadY(q);
            double t = this.getHeadZ(q);
            this.world
                .addParticle(
                    ParticleTypes.SMOKE,
                    r + this.random.nextGaussian() * 0.3F,
                    s + this.random.nextGaussian() * 0.3F,
                    t + this.random.nextGaussian() * 0.3F,
                    0.0,
                    0.0,
                    0.0
                );
            if (bl && this.world.random.nextInt(4) == 0) {
                this.world
                    .addParticle(
                        ParticleTypes.ENTITY_EFFECT,
                        r + this.random.nextGaussian() * 0.3F,
                        s + this.random.nextGaussian() * 0.3F,
                        t + this.random.nextGaussian() * 0.3F,
                        0.7F,
                        0.7F,
                        0.5
                    );
            }
        }

        if (this.getInvulnerabilityTimer() > 0) {
            for (int u = 0; u < 3; u++) {
                this.world
                    .addParticle(
                        ParticleTypes.ENTITY_EFFECT,
                        this.x + this.random.nextGaussian(),
                        this.y + this.random.nextFloat() * 3.3F,
                        this.z + this.random.nextGaussian(),
                        0.7F,
                        0.7F,
                        0.9F
                    );
            }
        }
    }

    @Override
    protected void mobAiTick() {
        if (this.getInvulnerabilityTimer() > 0) {
            int i = this.getInvulnerabilityTimer() - 1;
            if (i <= 0) {
                Explosion.C_95624445 c_95624445 = this.world.getGameRules().getBoolean("mobGriefing")
                    ? Explosion.C_95624445.DESTROY
                    : Explosion.C_95624445.NONE;
                this.world.explode(this, this.x, this.y + this.getEyeHeight(), this.z, 7.0F, false, c_95624445);
                this.world.doGlobalEvent(1023, new BlockPos(this), 0);
            }

            this.setInvulnerabilityTimer(i);
            if (this.ticks % 10 == 0) {
                this.heal(10.0F);
            }
        } else {
            super.mobAiTick();

            for (int j = 1; j < 3; j++) {
                if (this.ticks >= this.skullCooldowns[j - 1]) {
                    this.skullCooldowns[j - 1] = this.ticks + 10 + this.random.nextInt(10);
                    if ((this.world.getDifficulty() == Difficulty.NORMAL || this.world.getDifficulty() == Difficulty.HARD)
                        && this.chargedSkullCooldowns[j - 1]++ > 15) {
                        float f = 10.0F;
                        float g = 5.0F;
                        double d = MathHelper.nextDouble(this.random, this.x - 10.0, this.x + 10.0);
                        double e = MathHelper.nextDouble(this.random, this.y - 5.0, this.y + 5.0);
                        double h = MathHelper.nextDouble(this.random, this.z - 10.0, this.z + 10.0);
                        this.shootSkullAt(j + 1, d, e, h, true);
                        this.chargedSkullCooldowns[j - 1] = 0;
                    }

                    int k = this.getTrackedEntityId(j);
                    if (k > 0) {
                        Entity entity = this.world.getEntity(k);
                        if (entity == null || !entity.isAlive() || this.squaredDistanceTo(entity) > 900.0 || !this.canSee(entity)) {
                            this.setTrackedEntityId(j, 0);
                        } else if (entity instanceof PlayerEntity && ((PlayerEntity)entity).abilities.invulnerable) {
                            this.setTrackedEntityId(j, 0);
                        } else {
                            this.shootSkullAt(j + 1, (LivingEntity)entity);
                            this.skullCooldowns[j - 1] = this.ticks + 40 + this.random.nextInt(20);
                            this.chargedSkullCooldowns[j - 1] = 0;
                        }
                    } else {
                        List<LivingEntity> list = this.world.m_20074467(LivingEntity.class, f_28057034, this, this.getShape().grown(20.0, 8.0, 20.0));

                        for (int l = 0; l < 10 && !list.isEmpty(); l++) {
                            LivingEntity livingEntity = list.get(this.random.nextInt(list.size()));
                            if (livingEntity != this && livingEntity.isAlive() && this.canSee(livingEntity)) {
                                if (livingEntity instanceof PlayerEntity) {
                                    if (!((PlayerEntity)livingEntity).abilities.invulnerable) {
                                        this.setTrackedEntityId(j, livingEntity.getNetworkId());
                                    }
                                } else {
                                    this.setTrackedEntityId(j, livingEntity.getNetworkId());
                                }
                                break;
                            }

                            list.remove(livingEntity);
                        }
                    }
                }
            }

            if (this.getAttackTarget() != null) {
                this.setTrackedEntityId(0, this.getAttackTarget().getNetworkId());
            } else {
                this.setTrackedEntityId(0, 0);
            }

            if (this.blockBreakingCooldown > 0) {
                this.blockBreakingCooldown--;
                if (this.blockBreakingCooldown == 0 && this.world.getGameRules().getBoolean("mobGriefing")) {
                    int m = MathHelper.floor(this.y);
                    int n = MathHelper.floor(this.x);
                    int o = MathHelper.floor(this.z);
                    boolean bl = false;

                    for (int p = -1; p <= 1; p++) {
                        for (int q = -1; q <= 1; q++) {
                            for (int r = 0; r <= 3; r++) {
                                int s = n + p;
                                int t = m + r;
                                int u = o + q;
                                BlockPos blockPos = new BlockPos(s, t, u);
                                BlockState blockState = this.world.getBlockState(blockPos);
                                if (canDestroy(blockState)) {
                                    bl = this.world.breakBlock(blockPos, true) || bl;
                                }
                            }
                        }
                    }

                    if (bl) {
                        this.world.doEvent(null, 1022, new BlockPos(this), 0);
                    }
                }
            }

            if (this.ticks % 20 == 0) {
                this.heal(1.0F);
            }

            this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());
        }
    }

    public static boolean canDestroy(BlockState blockState) {
        return !blockState.isAir() && !BlockTags.WITHER_IMMUNE.contains(blockState.getBlock());
    }

    public void onSummoned() {
        this.setInvulnerabilityTimer(220);
        this.setHealth(this.getMaxHealth() / 3.0F);
    }

    @Override
    public void onCobwebCollision(BlockState blockState, Vec3d vec3d) {
    }

    @Override
    public void startTrackedBy(ServerPlayerEntity serverPlayerEntity) {
        super.startTrackedBy(serverPlayerEntity);
        this.bossBar.addPlayer(serverPlayerEntity);
    }

    @Override
    public void stopTrackedBy(ServerPlayerEntity serverPlayerEntity) {
        super.stopTrackedBy(serverPlayerEntity);
        this.bossBar.removePlayer(serverPlayerEntity);
    }

    private double getHeadX(int i) {
        if (i <= 0) {
            return this.x;
        }

        float f = (this.bodyYaw + 180 * (i - 1)) * (float) (Math.PI / 180.0);
        float g = MathHelper.cos(f);
        return this.x + g * 1.3;
    }

    private double getHeadY(int i) {
        return i <= 0 ? this.y + 3.0 : this.y + 2.2;
    }

    private double getHeadZ(int i) {
        if (i <= 0) {
            return this.z;
        }

        float f = (this.bodyYaw + 180 * (i - 1)) * (float) (Math.PI / 180.0);
        float g = MathHelper.sin(f);
        return this.z + g * 1.3;
    }

    private float getNextAngle(float f, float g, float h) {
        float i = MathHelper.wrapDegrees(g - f);
        if (i > h) {
            i = h;
        }

        if (i < -h) {
            i = -h;
        }

        return f + i;
    }

    private void shootSkullAt(int i, LivingEntity livingEntity) {
        this.shootSkullAt(i, livingEntity.x, livingEntity.y + livingEntity.getEyeHeight() * 0.5, livingEntity.z, i == 0 && this.random.nextFloat() < 0.001F);
    }

    private void shootSkullAt(int i, double d, double e, double f, boolean bl) {
        this.world.doEvent(null, 1024, new BlockPos(this), 0);
        double g = this.getHeadX(i);
        double h = this.getHeadY(i);
        double j = this.getHeadZ(i);
        double k = d - g;
        double l = e - h;
        double m = f - j;
        WitherSkullEntity witherSkullEntity = new WitherSkullEntity(this.world, this, k, l, m);
        if (bl) {
            witherSkullEntity.setCharged(true);
        }

        witherSkullEntity.y = h;
        witherSkullEntity.x = g;
        witherSkullEntity.z = j;
        this.world.addEntity(witherSkullEntity);
    }

    @Override
    public void doRangedAttack(LivingEntity livingEntity, float f) {
        this.shootSkullAt(0, livingEntity);
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if (damageSource == DamageSource.DROWN || damageSource.getAttacker() instanceof WitherEntity) {
            return false;
        }

        if (this.getInvulnerabilityTimer() > 0 && damageSource != DamageSource.OUT_OF_WORLD) {
            return false;
        }

        if (this.isAtHalfHealth()) {
            Entity entity = damageSource.getSource();
            if (entity instanceof AbstractArrowEntity) {
                return false;
            }
        }

        Entity entity2 = damageSource.getAttacker();
        if (entity2 != null
            && !(entity2 instanceof PlayerEntity)
            && entity2 instanceof LivingEntity
            && ((LivingEntity)entity2).getMobType() == this.getMobType()) {
            return false;
        }

        if (this.blockBreakingCooldown <= 0) {
            this.blockBreakingCooldown = 20;
        }

        for (int i = 0; i < this.chargedSkullCooldowns.length; i++) {
            this.chargedSkullCooldowns[i] = this.chargedSkullCooldowns[i] + 3;
        }

        return super.takeDamage(damageSource, f);
    }

    @Override
    protected void dropEquipment(DamageSource damageSource, int i, boolean bl) {
        super.dropEquipment(damageSource, i, bl);
        ItemEntity itemEntity = this.dropItem(Items.NETHER_STAR);
        if (itemEntity != null) {
            itemEntity.setNeverDespawn();
        }
    }

    @Override
    protected void checkDespawn() {
        this.farFromPlayerTicks = 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightLevel() {
        return 15728880;
    }

    @Override
    public void takeFallDamage(float f, float g) {
    }

    @Override
    public boolean addStatusEffect(StatusEffectInstance statusEffectInstance) {
        return false;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(300.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.6F);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(40.0);
        this.getAttribute(EntityAttributes.ARMOR).setBase(4.0);
    }

    public int getInvulnerabilityTimer() {
        return this.syncedData.get(INVUL_TIMER);
    }

    @Environment(EnvType.CLIENT)
    public float getHeadYaw(int i) {
        return this.sideHeadYaws[i];
    }

    @Environment(EnvType.CLIENT)
    public float getHeadPitch(int i) {
        return this.sideHeadPitches[i];
    }

    public void setInvulnerabilityTimer(int i) {
        this.syncedData.set(INVUL_TIMER, i);
    }

    public int getTrackedEntityId(int i) {
        return this.syncedData.get(TRACKED_ENTITY_IDS.get(i));
    }

    public void setTrackedEntityId(int i, int j) {
        this.syncedData.set(TRACKED_ENTITY_IDS.get(i), j);
    }

    public boolean isAtHalfHealth() {
        return this.getHealth() <= this.getMaxHealth() / 2.0F;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    protected boolean canRide(Entity entity) {
        return false;
    }

    @Override
    public boolean canUsePortals() {
        return false;
    }

    @Override
    public void setAggressive(boolean bl) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isAggressive() {
        return false;
    }

    @Override
    public boolean canHaveStatusEffect(StatusEffectInstance statusEffectInstance) {
        return statusEffectInstance.getEffect() == StatusEffects.WITHER ? false : super.canHaveStatusEffect(statusEffectInstance);
    }

    class DescendAtHalfHealthGoal extends Goal {
        public DescendAtHalfHealthGoal() {
            this.setControls(EnumSet.of(Goal.C_33472295.MOVE, Goal.C_33472295.JUMP, Goal.C_33472295.LOOK));
        }

        @Override
        public boolean canStart() {
            return WitherEntity.this.getInvulnerabilityTimer() > 0;
        }
    }
}

