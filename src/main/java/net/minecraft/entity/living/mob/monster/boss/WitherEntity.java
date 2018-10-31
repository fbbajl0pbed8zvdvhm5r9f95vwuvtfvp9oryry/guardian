package net.minecraft.entity.living.mob.monster.boss;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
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
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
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
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerBossEvent;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class WitherEntity extends MonsterEntity implements RangedAttackMob {
    private static final DataAttribute<Integer> TRACKED_ENTITY_ID_1 = SyncedData.registerSerializer(WitherEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Integer> TRACKED_ENTITY_ID_2 = SyncedData.registerSerializer(WitherEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Integer> TRACKED_ENTITY_ID_3 = SyncedData.registerSerializer(WitherEntity.class, DataSerializers.INTEGER);
    private static final List<DataAttribute<Integer>> TRACKED_ENTITY_IDS = ImmutableList.of(TRACKED_ENTITY_ID_1, TRACKED_ENTITY_ID_2, TRACKED_ENTITY_ID_3);
    private static final DataAttribute<Integer> INVUL_TIMER = SyncedData.registerSerializer(WitherEntity.class, DataSerializers.INTEGER);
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
    private static final Predicate<Entity> UNDEAD_FILTER = entity -> entity instanceof LivingEntity
        && ((LivingEntity)entity).getMobType() != MobType.UNDEAD
        && ((LivingEntity)entity).canAttack();

    public WitherEntity(World world) {
        super(EntityType.WITCHER, world);
        this.setHealth(this.getMaxHealth());
        this.setSize(0.9F, 3.5F);
        this.immuneToFire = true;
        ((GroundPathNavigation)this.getNavigation()).setCanFloat(true);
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
        if (this.hasCustomName()) {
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
        this.velocityY *= 0.6F;
        if (!this.world.isClient && this.getTrackedEntityId(0) > 0) {
            Entity entity = this.world.getEntity(this.getTrackedEntityId(0));
            if (entity != null) {
                if (this.y < entity.y || !this.isAtHalfHealth() && this.y < entity.y + 5.0) {
                    if (this.velocityY < 0.0) {
                        this.velocityY = 0.0;
                    }

                    this.velocityY = this.velocityY + (0.5 - this.velocityY) * 0.6F;
                }

                double d = entity.x - this.x;
                double e = entity.z - this.z;
                double f = d * d + e * e;
                if (f > 9.0) {
                    double g = MathHelper.sqrt(f);
                    this.velocityX = this.velocityX + (d / g * 0.5 - this.velocityX) * 0.6F;
                    this.velocityZ = this.velocityZ + (e / g * 0.5 - this.velocityZ) * 0.6F;
                }
            }
        }

        if (this.velocityX * this.velocityX + this.velocityZ * this.velocityZ > 0.05F) {
            this.yaw = (float)MathHelper.fastAtan2(this.velocityZ, this.velocityX) * (180.0F / (float)Math.PI) - 90.0F;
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
                double h = this.getHeadX(j + 1);
                double l = this.getHeadY(j + 1);
                double m = this.getHeadZ(j + 1);
                double n = entity2.x - h;
                double o = entity2.y + entity2.getEyeHeight() - l;
                double p = entity2.z - m;
                double q = MathHelper.sqrt(n * n + p * p);
                float r = (float)(MathHelper.fastAtan2(p, n) * 180.0F / (float)Math.PI) - 90.0F;
                float s = (float)(-(MathHelper.fastAtan2(o, q) * 180.0F / (float)Math.PI));
                this.sideHeadPitches[j] = this.getNextAngle(this.sideHeadPitches[j], s, 40.0F);
                this.sideHeadYaws[j] = this.getNextAngle(this.sideHeadYaws[j], r, 10.0F);
            } else {
                this.sideHeadYaws[j] = this.getNextAngle(this.sideHeadYaws[j], this.bodyYaw, 10.0F);
            }
        }

        boolean bl = this.isAtHalfHealth();

        for (int t = 0; t < 3; t++) {
            double u = this.getHeadX(t);
            double v = this.getHeadY(t);
            double w = this.getHeadZ(t);
            this.world
                .addParticle(
                    ParticleTypes.SMOKE,
                    u + this.random.nextGaussian() * 0.3F,
                    v + this.random.nextGaussian() * 0.3F,
                    w + this.random.nextGaussian() * 0.3F,
                    0.0,
                    0.0,
                    0.0
                );
            if (bl && this.world.random.nextInt(4) == 0) {
                this.world
                    .addParticle(
                        ParticleTypes.ENTITY_EFFECT,
                        u + this.random.nextGaussian() * 0.3F,
                        v + this.random.nextGaussian() * 0.3F,
                        w + this.random.nextGaussian() * 0.3F,
                        0.7F,
                        0.7F,
                        0.5
                    );
            }
        }

        if (this.getInvulnerabilityTimer() > 0) {
            for (int x = 0; x < 3; x++) {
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
                this.world.explode(this, this.x, this.y + this.getEyeHeight(), this.z, 7.0F, false, this.world.getGameRules().getBoolean("mobGriefing"));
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
                        List<LivingEntity> list = this.world
                            .getEntities(LivingEntity.class, this.getShape().grown(20.0, 8.0, 20.0), UNDEAD_FILTER.and(EntityFilter.NOT_SPECTATOR));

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
                                Block block = blockState.getBlock();
                                if (!blockState.isAir() && canDestroy(block)) {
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

    public static boolean canDestroy(Block block) {
        return block != Blocks.BEDROCK
            && block != Blocks.END_PORTAL
            && block != Blocks.END_PORTAL_FRAME
            && block != Blocks.COMMAND_BLOCK
            && block != Blocks.REPEATING_COMMAND_BLOCK
            && block != Blocks.CHAIN_COMMAND_BLOCK
            && block != Blocks.BARRIER
            && block != Blocks.STRUCTURE_BLOCK
            && block != Blocks.STRUCTURE_VOID
            && block != Blocks.MOVING_BLOCK
            && block != Blocks.END_GATEWAY;
    }

    public void onSummoned() {
        this.setInvulnerabilityTimer(220);
        this.setHealth(this.getMaxHealth() / 3.0F);
    }

    @Override
    public void onCobwebCollision() {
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
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.WITHER_ENTITIE;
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

    @Override
    public boolean canHaveStatusEffect(StatusEffectInstance statusEffectInstance) {
        return statusEffectInstance.getEffect() == StatusEffects.WITHER ? false : super.canHaveStatusEffect(statusEffectInstance);
    }

    class DescendAtHalfHealthGoal extends Goal {
        public DescendAtHalfHealthGoal() {
            this.setControls(7);
        }

        @Override
        public boolean canStart() {
            return WitherEntity.this.getInvulnerabilityTimer() > 0;
        }
    }
}

