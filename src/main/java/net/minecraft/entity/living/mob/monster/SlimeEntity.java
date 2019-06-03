package net.minecraft.entity.living.mob.monster;

import java.util.EnumSet;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class SlimeEntity extends MobEntity implements Monster {
    private static final DataAttribute<Integer> SIZE = SyncedData.registerSerializer(SlimeEntity.class, DataSerializers.INTEGER);
    public float targetStretch;
    public float stretch;
    public float lastStretch;
    private boolean wasOnGround;

    public SlimeEntity(EntityType<? extends SlimeEntity> entityType, World world) {
        super(entityType, world);
        this.movementControl = new SlimeEntity.MovementControl(this);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(1, new SlimeEntity.SwimAroundGoal(this));
        this.goalSelector.addGoal(2, new SlimeEntity.AttackGoal(this));
        this.goalSelector.addGoal(3, new SlimeEntity.RandomDirectionGoal(this));
        this.goalSelector.addGoal(5, new SlimeEntity.JumpAroundGoal(this));
        this.targetSelector
            .addGoal(1, new ActiveTargetGoal<>(this, PlayerEntity.class, 10, true, false, livingEntity -> Math.abs(livingEntity.y - this.y) <= 4.0));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, IronGolemEntity.class, true));
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(SIZE, 1);
    }

    protected void setSize(int i, boolean bl) {
        this.syncedData.set(SIZE, i);
        this.setPosition(this.x, this.y, this.z);
        this.m_84943753();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(i * i);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.2F + 0.1F * i);
        if (bl) {
            this.setHealth(this.getMaxHealth());
        }

        this.xpDrop = i;
    }

    public int getSize() {
        return this.syncedData.get(SIZE);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("Size", this.getSize() - 1);
        nbtCompound.putBoolean("wasOnGround", this.wasOnGround);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        int i = nbtCompound.getInt("Size");
        if (i < 0) {
            i = 0;
        }

        this.setSize(i + 1, false);
        this.wasOnGround = nbtCompound.getBoolean("wasOnGround");
    }

    public boolean isTiny() {
        return this.getSize() <= 1;
    }

    protected ParticleOptions getParticleType() {
        return ParticleTypes.ITEM_SLIME;
    }

    @Override
    public void tick() {
        if (!this.world.isClient && this.world.getDifficulty() == Difficulty.PEACEFUL && this.getSize() > 0) {
            this.removed = true;
        }

        this.stretch = this.stretch + (this.targetStretch - this.stretch) * 0.5F;
        this.lastStretch = this.stretch;
        super.tick();
        if (this.onGround && !this.wasOnGround) {
            int i = this.getSize();

            for (int j = 0; j < i * 8; j++) {
                float f = this.random.nextFloat() * (float) (Math.PI * 2);
                float g = this.random.nextFloat() * 0.5F + 0.5F;
                float h = MathHelper.sin(f) * i * 0.5F * g;
                float k = MathHelper.cos(f) * i * 0.5F * g;
                World var10000 = this.world;
                ParticleOptions var10001 = this.getParticleType();
                double var10002 = this.x + h;
                double var10004 = this.z + k;
                var10000.addParticle(var10001, var10002, this.getShape().minY, var10004, 0.0, 0.0, 0.0);
            }

            this.playSound(this.getSoundName(), this.getSoundVolume(), ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) / 0.8F);
            this.targetStretch = -0.5F;
        } else if (!this.onGround && this.wasOnGround) {
            this.targetStretch = 1.0F;
        }

        this.wasOnGround = this.onGround;
        this.updateStretch();
    }

    protected void updateStretch() {
        this.targetStretch *= 0.6F;
    }

    protected int getTicksUntilNextJump() {
        return this.random.nextInt(20) + 10;
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        if (SIZE.equals(dataAttribute)) {
            this.m_84943753();
            this.yaw = this.headYaw;
            this.bodyYaw = this.headYaw;
            if (this.isInWater() && this.random.nextInt(20) == 0) {
                this.doSplashEffect();
            }
        }

        super.onDataValueChanged(dataAttribute);
    }

    @Override
    public EntityType<? extends SlimeEntity> getType() {
        return (EntityType<? extends SlimeEntity>)super.getType();
    }

    @Override
    public void remove() {
        int i = this.getSize();
        if (!this.world.isClient && i > 1 && this.getHealth() <= 0.0F) {
            int j = 2 + this.random.nextInt(3);

            for (int k = 0; k < j; k++) {
                float f = (k % 2 - 0.5F) * i / 4.0F;
                float g = (k / 2 - 0.5F) * i / 4.0F;
                SlimeEntity slimeEntity = this.getType().create(this.world);
                if (this.m_60429993()) {
                    slimeEntity.setCustomName(this.getCustomName());
                }

                if (this.isPersistent()) {
                    slimeEntity.setPersistent();
                }

                slimeEntity.setSize(i / 2, true);
                slimeEntity.setPositionAndAngles(this.x + f, this.y + 0.5, this.z + g, this.random.nextFloat() * 360.0F, 0.0F);
                this.world.addEntity(slimeEntity);
            }
        }

        super.remove();
    }

    @Override
    public void push(Entity entity) {
        super.push(entity);
        if (entity instanceof IronGolemEntity && this.isBig()) {
            this.damageTargetEntity((LivingEntity)entity);
        }
    }

    @Override
    public void onPlayerCollision(PlayerEntity playerEntity) {
        if (this.isBig()) {
            this.damageTargetEntity(playerEntity);
        }
    }

    protected void damageTargetEntity(LivingEntity livingEntity) {
        if (this.isAlive()) {
            int i = this.getSize();
            if (this.squaredDistanceTo(livingEntity) < 0.6 * i * (0.6 * i)
                && this.canSee(livingEntity)
                && livingEntity.takeDamage(DamageSource.mob(this), this.getDamageAmount())) {
                this.playSound(SoundEvents.ENTITY_SLIME_ATTACK, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
                this.damageEntity(this, livingEntity);
            }
        }
    }

    @Override
    protected float m_86089714(C_76709098 c_76709098, C_40419101 c_40419101) {
        return 0.625F * c_40419101.f_84971353;
    }

    protected boolean isBig() {
        return !this.isTiny() && this.isLocallyControlled();
    }

    protected int getDamageAmount() {
        return this.getSize();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return this.isTiny() ? SoundEvents.ENTITY_SMALL_SLIME_HURT : SoundEvents.ENTITY_SLIME_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isTiny() ? SoundEvents.ENTITY_SMALL_SLIME_DEATH : SoundEvents.ENTITY_SLIME_DEATH;
    }

    protected SoundEvent getSoundName() {
        return this.isTiny() ? SoundEvents.ENTITY_SMALL_SLIME_SQUISH : SoundEvents.ENTITY_SLIME_SQUISH;
    }

    @Override
    protected Identifier getDefaultLootTable() {
        return this.getSize() == 1 ? this.getType().m_97928943() : BuiltInLootTables.EMPTY;
    }

    public static boolean m_75613397(EntityType<SlimeEntity> entityType, WorldAccess worldAccess, C_31453009 c_31453009, BlockPos blockPos, Random random) {
        if (worldAccess.getData().getGeneratorType() == WorldGeneratorType.FLAT && random.nextInt(4) != 1) {
            return false;
        }

        if (worldAccess.getDifficulty() != Difficulty.PEACEFUL) {
            Biome biome = worldAccess.getBiome(blockPos);
            if (biome == Biomes.SWAMPLAND
                && blockPos.getY() > 50
                && blockPos.getY() < 70
                && random.nextFloat() < 0.5F
                && random.nextFloat() < worldAccess.getMoonSize()
                && worldAccess.getRawBrightness(blockPos) <= random.nextInt(8)) {
                return m_06938210(entityType, worldAccess, c_31453009, blockPos, random);
            }

            ChunkPos chunkPos = new ChunkPos(blockPos);
            boolean bl = WorldGenRandom.seedSlimeChunk(chunkPos.x, chunkPos.z, worldAccess.getSeed(), 987234911L).nextInt(10) == 0;
            if (random.nextInt(10) == 0 && bl && blockPos.getY() < 40) {
                return m_06938210(entityType, worldAccess, c_31453009, blockPos, random);
            }
        }

        return false;
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F * this.getSize();
    }

    @Override
    public int getLookPitchSpeed() {
        return 0;
    }

    protected boolean makesJumpSound() {
        return this.getSize() > 0;
    }

    @Override
    protected void jump() {
        Vec3d vec3d = this.m_94091929();
        this.m_32166403(vec3d.x, 0.42F, vec3d.z);
        this.velocityDirty = true;
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        int i = this.random.nextInt(3);
        if (i < 2 && this.random.nextFloat() < 0.5F * localDifficulty.getMultiplier()) {
            i++;
        }

        int j = 1 << i;
        this.setSize(j, true);
        return super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
    }

    protected SoundEvent getJumpSound() {
        return this.isTiny() ? SoundEvents.ENTITY_SMALL_SLIME_JUMP : SoundEvents.ENTITY_SLIME_JUMP;
    }

    @Override
    public C_40419101 m_60586373(C_76709098 c_76709098) {
        return super.m_60586373(c_76709098).m_49182340(0.255F * this.getSize());
    }

    static class AttackGoal extends Goal {
        private final SlimeEntity slime;
        private int stopTimer;

        public AttackGoal(SlimeEntity slimeEntity) {
            this.slime = slimeEntity;
            this.setControls(EnumSet.of(Goal.C_33472295.LOOK));
        }

        @Override
        public boolean canStart() {
            LivingEntity livingEntity = this.slime.getAttackTarget();
            if (livingEntity == null) {
                return false;
            } else if (!livingEntity.isAlive()) {
                return false;
            } else {
                return livingEntity instanceof PlayerEntity && ((PlayerEntity)livingEntity).abilities.invulnerable
                    ? false
                    : this.slime.getMovementControl() instanceof SlimeEntity.MovementControl;
            }
        }

        @Override
        public void start() {
            this.stopTimer = 300;
            super.start();
        }

        @Override
        public boolean shouldContinue() {
            LivingEntity livingEntity = this.slime.getAttackTarget();
            if (livingEntity == null) {
                return false;
            } else if (!livingEntity.isAlive()) {
                return false;
            } else {
                return livingEntity instanceof PlayerEntity && ((PlayerEntity)livingEntity).abilities.invulnerable ? false : --this.stopTimer > 0;
            }
        }

        @Override
        public void tick() {
            this.slime.lookAt(this.slime.getAttackTarget(), 10.0F, 10.0F);
            ((SlimeEntity.MovementControl)this.slime.getMovementControl()).setDirection(this.slime.yaw, this.slime.isBig());
        }
    }

    static class JumpAroundGoal extends Goal {
        private final SlimeEntity slime;

        public JumpAroundGoal(SlimeEntity slimeEntity) {
            this.slime = slimeEntity;
            this.setControls(EnumSet.of(Goal.C_33472295.JUMP, Goal.C_33472295.MOVE));
        }

        @Override
        public boolean canStart() {
            return !this.slime.isRiding();
        }

        @Override
        public void tick() {
            ((SlimeEntity.MovementControl)this.slime.getMovementControl()).setSpeed(1.0);
        }
    }

    static class MovementControl extends net.minecraft.entity.ai.control.MovementControl {
        private float yaw;
        private int jumpCooldownTicks;
        private final SlimeEntity entity;
        private boolean aggressive;

        public MovementControl(SlimeEntity slimeEntity) {
            super(slimeEntity);
            this.entity = slimeEntity;
            this.yaw = 180.0F * slimeEntity.yaw / (float) Math.PI;
        }

        public void setDirection(float f, boolean bl) {
            this.yaw = f;
            this.aggressive = bl;
        }

        public void setSpeed(double d) {
            this.speed = d;
            this.operation = net.minecraft.entity.ai.control.MovementControl.Operation.MOVE_TO;
        }

        @Override
        public void tick() {
            this.mob.yaw = this.clampAndWrapAngle(this.mob.yaw, this.yaw, 90.0F);
            this.mob.headYaw = this.mob.yaw;
            this.mob.bodyYaw = this.mob.yaw;
            if (this.operation != net.minecraft.entity.ai.control.MovementControl.Operation.MOVE_TO) {
                this.mob.setForwardsSpeed(0.0F);
            } else {
                this.operation = net.minecraft.entity.ai.control.MovementControl.Operation.WAIT;
                if (this.mob.onGround) {
                    this.mob.setSpeed((float)(this.speed * this.mob.getAttribute(EntityAttributes.MOVEMENT_SPEED).get()));
                    if (this.jumpCooldownTicks-- <= 0) {
                        this.jumpCooldownTicks = this.entity.getTicksUntilNextJump();
                        if (this.aggressive) {
                            this.jumpCooldownTicks /= 3;
                        }

                        this.entity.getJumpControl().setActive();
                        if (this.entity.makesJumpSound()) {
                            this.entity
                                .playSound(
                                    this.entity.getJumpSound(),
                                    this.entity.getSoundVolume(),
                                    ((this.entity.getRandom().nextFloat() - this.entity.getRandom().nextFloat()) * 0.2F + 1.0F) * 0.8F
                                );
                        }
                    } else {
                        this.entity.sidewaysSpeed = 0.0F;
                        this.entity.forwardSpeed = 0.0F;
                        this.mob.setSpeed(0.0F);
                    }
                } else {
                    this.mob.setSpeed((float)(this.speed * this.mob.getAttribute(EntityAttributes.MOVEMENT_SPEED).get()));
                }
            }
        }
    }

    static class RandomDirectionGoal extends Goal {
        private final SlimeEntity entity;
        private float direction;
        private int cooldown;

        public RandomDirectionGoal(SlimeEntity slimeEntity) {
            this.entity = slimeEntity;
            this.setControls(EnumSet.of(Goal.C_33472295.LOOK));
        }

        @Override
        public boolean canStart() {
            return this.entity.getAttackTarget() == null
                && (this.entity.onGround || this.entity.isInWater() || this.entity.isInLava() || this.entity.hasStatusEffect(StatusEffects.LEVITATION))
                && this.entity.getMovementControl() instanceof SlimeEntity.MovementControl;
        }

        @Override
        public void tick() {
            if (--this.cooldown <= 0) {
                this.cooldown = 40 + this.entity.getRandom().nextInt(60);
                this.direction = this.entity.getRandom().nextInt(360);
            }

            ((SlimeEntity.MovementControl)this.entity.getMovementControl()).setDirection(this.direction, false);
        }
    }

    static class SwimAroundGoal extends Goal {
        private final SlimeEntity slime;

        public SwimAroundGoal(SlimeEntity slimeEntity) {
            this.slime = slimeEntity;
            this.setControls(EnumSet.of(Goal.C_33472295.JUMP, Goal.C_33472295.MOVE));
            slimeEntity.getNavigation().setCanFloat(true);
        }

        @Override
        public boolean canStart() {
            return (this.slime.isInWater() || this.slime.isInLava()) && this.slime.getMovementControl() instanceof SlimeEntity.MovementControl;
        }

        @Override
        public void tick() {
            if (this.slime.getRandom().nextFloat() < 0.8F) {
                this.slime.getJumpControl().setActive();
            }

            ((SlimeEntity.MovementControl)this.slime.getMovementControl()).setSpeed(1.2);
        }
    }
}

