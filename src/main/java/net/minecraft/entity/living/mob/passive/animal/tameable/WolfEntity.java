package net.minecraft.entity.living.mob.passive.animal.tameable;

import java.util.UUID;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.AttackWithOwnerGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.OwnerHurtGoal;
import net.minecraft.entity.ai.goal.PounceAtTargetGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SitGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.UntamedActiveTargetGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.ai.goal.WolfBegGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.monster.AbstractSkeletonEntity;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.mob.monster.GhastEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.mob.passive.animal.LlamaEntity;
import net.minecraft.entity.living.mob.passive.animal.TurtleEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class WolfEntity extends TameableEntity {
    private static final DataAttribute<Float> HEALTH = SyncedData.registerSerializer(WolfEntity.class, DataSerializers.FLOAT);
    private static final DataAttribute<Boolean> BEGGING = SyncedData.registerSerializer(WolfEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Integer> COLLAR_COLOR = SyncedData.registerSerializer(WolfEntity.class, DataSerializers.INTEGER);
    public static final Predicate<LivingEntity> f_01288959 = livingEntity -> {
        EntityType<?> entityType = livingEntity.getType();
        return entityType == EntityType.SHEEP || entityType == EntityType.RABBIT || entityType == EntityType.FOX;
    };
    private float headRollAngle;
    private float lastHeadRollAngle;
    private boolean wet;
    private boolean shaking;
    private float shakeProgress;
    private float lastShakeProgress;

    public WolfEntity(EntityType<? extends WolfEntity> entityType, World world) {
        super(entityType, world);
        this.setTamed(false);
    }

    @Override
    protected void initGoals() {
        this.sitGoal = new SitGoal(this);
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(2, this.sitGoal);
        this.goalSelector.addGoal(3, new WolfEntity.AvoidLlamaGoal<>(this, LlamaEntity.class, 24.0F, 1.5, 1.5));
        this.goalSelector.addGoal(4, new PounceAtTargetGoal(this, 0.4F));
        this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(6, new FollowOwnerGoal(this, 1.0, 10.0F, 2.0F));
        this.goalSelector.addGoal(7, new AnimalBreedGoal(this, 1.0));
        this.goalSelector.addGoal(8, new WaterAvoidingWanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(9, new WolfBegGoal(this, 8.0F));
        this.goalSelector.addGoal(10, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(10, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new AttackWithOwnerGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtGoal(this));
        this.targetSelector.addGoal(3, new RevengeGoal(this).m_30474081());
        this.targetSelector.addGoal(4, new UntamedActiveTargetGoal<>(this, AnimalEntity.class, false, f_01288959));
        this.targetSelector.addGoal(4, new UntamedActiveTargetGoal<>(this, TurtleEntity.class, false, TurtleEntity.BABY_TURTLE_ON_LAND_FILTER));
        this.targetSelector.addGoal(5, new ActiveTargetGoal<>(this, AbstractSkeletonEntity.class, false));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3F);
        if (this.isTamed()) {
            this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(20.0);
        } else {
            this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(8.0);
        }

        this.getAttributes().register(EntityAttributes.ATTACK_DAMAGE).setBase(2.0);
    }

    @Override
    public void setAttackTarget(@Nullable LivingEntity livingEntity) {
        super.setAttackTarget(livingEntity);
        if (livingEntity == null) {
            this.setAngry(false);
        } else if (!this.isTamed()) {
            this.setAngry(true);
        }
    }

    @Override
    protected void mobAiTick() {
        this.syncedData.set(HEALTH, this.getHealth());
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(HEALTH, this.getHealth());
        this.syncedData.register(BEGGING, false);
        this.syncedData.register(COLLAR_COLOR, DyeColor.RED.getId());
    }

    @Override
    protected void playStepSound(BlockPos blockPos, BlockState blockState) {
        this.playSound(SoundEvents.ENTITY_WOLF_STEP, 0.15F, 1.0F);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putBoolean("Angry", this.isAngry());
        nbtCompound.putByte("CollarColor", (byte)this.getCollarColor().getId());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setAngry(nbtCompound.getBoolean("Angry"));
        if (nbtCompound.contains("CollarColor", 99)) {
            this.setCollarColor(DyeColor.byId(nbtCompound.getInt("CollarColor")));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        if (this.isAngry()) {
            return SoundEvents.ENTITY_WOLF_GROWL;
        } else if (this.random.nextInt(3) == 0) {
            return this.isTamed() && this.syncedData.get(HEALTH) < 10.0F ? SoundEvents.ENTITY_WOLF_WHINE : SoundEvents.ENTITY_WOLF_PANT;
        } else {
            return SoundEvents.ENTITY_WOLF_AMBIENT;
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_WOLF_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_WOLF_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F;
    }

    @Override
    public void mobTick() {
        super.mobTick();
        if (!this.world.isClient && this.wet && !this.shaking && !this.isNavigating() && this.onGround) {
            this.shaking = true;
            this.shakeProgress = 0.0F;
            this.lastShakeProgress = 0.0F;
            this.world.doEntityEvent(this, (byte)8);
        }

        if (!this.world.isClient && this.getAttackTarget() == null && this.isAngry()) {
            this.setAngry(false);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isAlive()) {
            this.lastHeadRollAngle = this.headRollAngle;
            if (this.isBegging()) {
                this.headRollAngle = this.headRollAngle + (1.0F - this.headRollAngle) * 0.4F;
            } else {
                this.headRollAngle = this.headRollAngle + (0.0F - this.headRollAngle) * 0.4F;
            }

            if (this.isWetOrInBubbleColumn()) {
                this.wet = true;
                this.shaking = false;
                this.shakeProgress = 0.0F;
                this.lastShakeProgress = 0.0F;
            } else if ((this.wet || this.shaking) && this.shaking) {
                if (this.shakeProgress == 0.0F) {
                    this.playSound(SoundEvents.ENTITY_WOLF_SHAKE, this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
                }

                this.lastShakeProgress = this.shakeProgress;
                this.shakeProgress += 0.05F;
                if (this.lastShakeProgress >= 2.0F) {
                    this.wet = false;
                    this.shaking = false;
                    this.lastShakeProgress = 0.0F;
                    this.shakeProgress = 0.0F;
                }

                if (this.shakeProgress > 0.4F) {
                    float f = (float)this.getShape().minY;
                    int i = (int)(MathHelper.sin((this.shakeProgress - 0.4F) * (float) Math.PI) * 7.0F);
                    Vec3d vec3d = this.m_94091929();

                    for (int j = 0; j < i; j++) {
                        float g = (this.random.nextFloat() * 2.0F - 1.0F) * this.m_64705399() * 0.5F;
                        float h = (this.random.nextFloat() * 2.0F - 1.0F) * this.m_64705399() * 0.5F;
                        this.world.addParticle(ParticleTypes.SPLASH, this.x + g, f + 0.8F, this.z + h, vec3d.x, vec3d.y, vec3d.z);
                    }
                }
            }
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        this.wet = false;
        this.shaking = false;
        this.lastShakeProgress = 0.0F;
        this.shakeProgress = 0.0F;
        super.die(damageSource);
    }

    @Environment(EnvType.CLIENT)
    public boolean isWet() {
        return this.wet;
    }

    @Environment(EnvType.CLIENT)
    public float getShakeProgress(float f) {
        return 0.75F + MathHelper.m_59757993(f, this.lastShakeProgress, this.shakeProgress) / 2.0F * 0.25F;
    }

    @Environment(EnvType.CLIENT)
    public float getShakeAngle(float f, float g) {
        float h = (MathHelper.m_59757993(f, this.lastShakeProgress, this.shakeProgress) + g) / 1.8F;
        if (h < 0.0F) {
            h = 0.0F;
        } else if (h > 1.0F) {
            h = 1.0F;
        }

        return MathHelper.sin(h * (float) Math.PI) * MathHelper.sin(h * (float) Math.PI * 11.0F) * 0.15F * (float) Math.PI;
    }

    @Environment(EnvType.CLIENT)
    public float getHeadRollAngle(float f) {
        return MathHelper.m_59757993(f, this.lastHeadRollAngle, this.headRollAngle) * 0.15F * (float) Math.PI;
    }

    @Override
    protected float m_86089714(C_76709098 c_76709098, C_40419101 c_40419101) {
        return c_40419101.f_84971353 * 0.8F;
    }

    @Override
    public int getLookPitchSpeed() {
        return this.isSitting() ? 20 : super.getLookPitchSpeed();
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        Entity entity = damageSource.getAttacker();
        if (this.sitGoal != null) {
            this.sitGoal.setEnabledWithOwner(false);
        }

        if (entity != null && !(entity instanceof PlayerEntity) && !(entity instanceof AbstractArrowEntity)) {
            f = (f + 1.0F) / 2.0F;
        }

        return super.takeDamage(damageSource, f);
    }

    @Override
    public boolean tryDamage(Entity entity) {
        boolean bl = entity.takeDamage(DamageSource.mob(this), (int)this.getAttribute(EntityAttributes.ATTACK_DAMAGE).get());
        if (bl) {
            this.damageEntity(this, entity);
        }

        return bl;
    }

    @Override
    public void setTamed(boolean bl) {
        super.setTamed(bl);
        if (bl) {
            this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(20.0);
        } else {
            this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(8.0);
        }

        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(4.0);
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        Item item = itemStack.getItem();
        if (this.isTamed()) {
            if (!itemStack.isEmpty()) {
                if (item.m_12968870()) {
                    if (item.m_17558683().m_53603012() && this.syncedData.get(HEALTH) < 20.0F) {
                        if (!playerEntity.abilities.creativeMode) {
                            itemStack.decrease(1);
                        }

                        this.heal(item.m_17558683().m_57930200());
                        return true;
                    }
                } else if (item instanceof DyeItem) {
                    DyeColor dyeColor = ((DyeItem)item).getColor();
                    if (dyeColor != this.getCollarColor()) {
                        this.setCollarColor(dyeColor);
                        if (!playerEntity.abilities.creativeMode) {
                            itemStack.decrease(1);
                        }

                        return true;
                    }
                }
            }

            if (this.isOwner(playerEntity) && !this.world.isClient && !this.isBreedingItem(itemStack)) {
                this.sitGoal.setEnabledWithOwner(!this.isSitting());
                this.jumping = false;
                this.entityNavigation.stop();
                this.setAttackTarget(null);
            }
        } else if (item == Items.BONE && !this.isAngry()) {
            if (!playerEntity.abilities.creativeMode) {
                itemStack.decrease(1);
            }

            if (!this.world.isClient) {
                if (this.random.nextInt(3) == 0) {
                    this.setOwner(playerEntity);
                    this.entityNavigation.stop();
                    this.setAttackTarget(null);
                    this.sitGoal.setEnabledWithOwner(true);
                    this.setHealth(20.0F);
                    this.addTamingParticles(true);
                    this.world.doEntityEvent(this, (byte)7);
                } else {
                    this.addTamingParticles(false);
                    this.world.doEntityEvent(this, (byte)6);
                }
            }

            return true;
        }

        return super.interactMob(playerEntity, interactionHand);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 8) {
            this.shaking = true;
            this.shakeProgress = 0.0F;
            this.lastShakeProgress = 0.0F;
        } else {
            super.doEvent(b);
        }
    }

    @Environment(EnvType.CLIENT)
    public float getTailBob() {
        if (this.isAngry()) {
            return 1.5393804F;
        } else {
            return this.isTamed() ? (0.55F - (this.getMaxHealth() - this.syncedData.get(HEALTH)) * 0.02F) * (float) Math.PI : (float) (Math.PI / 5);
        }
    }

    @Override
    public boolean isBreedingItem(ItemStack itemStack) {
        Item item = itemStack.getItem();
        return item.m_12968870() && item.m_17558683().m_53603012();
    }

    @Override
    public int getLimitPerChunk() {
        return 8;
    }

    public boolean isAngry() {
        return (this.syncedData.get(TAMEABLE_FLAGS) & 2) != 0;
    }

    public void setAngry(boolean bl) {
        byte b = this.syncedData.get(TAMEABLE_FLAGS);
        if (bl) {
            this.syncedData.set(TAMEABLE_FLAGS, (byte)(b | 2));
        } else {
            this.syncedData.set(TAMEABLE_FLAGS, (byte)(b & -3));
        }
    }

    public DyeColor getCollarColor() {
        return DyeColor.byId(this.syncedData.get(COLLAR_COLOR));
    }

    public void setCollarColor(DyeColor dyeColor) {
        this.syncedData.set(COLLAR_COLOR, dyeColor.getId());
    }

    public WolfEntity makeChild(PassiveEntity passiveEntity) {
        WolfEntity wolfEntity = EntityType.WOLF.create(this.world);
        UUID uUID = this.getOwnerUuid();
        if (uUID != null) {
            wolfEntity.setOwnerUuid(uUID);
            wolfEntity.setTamed(true);
        }

        return wolfEntity;
    }

    public void setBegging(boolean bl) {
        this.syncedData.set(BEGGING, bl);
    }

    @Override
    public boolean canBreedWith(AnimalEntity animalEntity) {
        if (animalEntity == this) {
            return false;
        } else if (!this.isTamed()) {
            return false;
        } else if (!(animalEntity instanceof WolfEntity)) {
            return false;
        } else {
            WolfEntity wolfEntity = (WolfEntity)animalEntity;
            if (!wolfEntity.isTamed()) {
                return false;
            } else {
                return wolfEntity.isSitting() ? false : this.isInLove() && wolfEntity.isInLove();
            }
        }
    }

    public boolean isBegging() {
        return this.syncedData.get(BEGGING);
    }

    @Override
    public boolean shouldAttack(LivingEntity livingEntity, LivingEntity livingEntity2) {
        if (!(livingEntity instanceof CreeperEntity) && !(livingEntity instanceof GhastEntity)) {
            if (livingEntity instanceof WolfEntity) {
                WolfEntity wolfEntity = (WolfEntity)livingEntity;
                if (wolfEntity.isTamed() && wolfEntity.getOwner() == livingEntity2) {
                    return false;
                }
            }

            if (livingEntity instanceof PlayerEntity
                && livingEntity2 instanceof PlayerEntity
                && !((PlayerEntity)livingEntity2).canAttack((PlayerEntity)livingEntity)) {
                return false;
            } else {
                return livingEntity instanceof HorseBaseEntity && ((HorseBaseEntity)livingEntity).isTame()
                    ? false
                    : !(livingEntity instanceof OcelotEntity) || !((OcelotEntity)livingEntity).isTamed();
            }
        } else {
            return false;
        }
    }

    @Override
    public boolean isTameable(PlayerEntity playerEntity) {
        return !this.isAngry() && super.isTameable(playerEntity);
    }

    class AvoidLlamaGoal<T extends LivingEntity> extends FleeEntityGoal<T> {
        private final WolfEntity wolf;

        public AvoidLlamaGoal(WolfEntity wolfEntity, Class<T> class_, float f, double d, double e) {
            super(wolfEntity, class_, f, d, e);
            this.wolf = wolfEntity;
        }

        @Override
        public boolean canStart() {
            return super.canStart() && this.target instanceof LlamaEntity ? !this.wolf.isTamed() && this.isScaredOf((LlamaEntity)this.target) : false;
        }

        private boolean isScaredOf(LlamaEntity llamaEntity) {
            return llamaEntity.getStrength() >= WolfEntity.this.random.nextInt(5);
        }

        @Override
        public void start() {
            WolfEntity.this.setAttackTarget(null);
            super.start();
        }

        @Override
        public void tick() {
            WolfEntity.this.setAttackTarget(null);
            super.tick();
        }
    }
}

