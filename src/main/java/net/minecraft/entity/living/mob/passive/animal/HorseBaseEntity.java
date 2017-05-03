package net.minecraft.entity.living.mob.passive.animal;

import com.google.common.base.Optional;
import com.google.common.base.Predicate;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.JumpingMount;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.HorseBondWithPlayerGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttribute;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.attribute.RangedEntityAttribute;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.inventory.AnimalInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryListener;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.UserConverter;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntitySlotFix;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

public abstract class HorseBaseEntity extends AnimalEntity implements InventoryListener, JumpingMount {
    private static final Predicate<Entity> BREED_FILTER = new Predicate<Entity>() {
        public boolean apply(@Nullable Entity entity) {
            return entity instanceof HorseBaseEntity && ((HorseBaseEntity)entity).isBred();
        }
    };
    protected static final EntityAttribute JUMP_STRENGTH_ATTRIBUTE = new RangedEntityAttribute(null, "horse.jumpStrength", 0.7, 0.0, 2.0)
        .setDisplayName("Jump Strength")
        .setTrackable(true);
    private static final DataAttribute<Byte> HORSE_FLAGS = SyncedData.registerSerializer(HorseBaseEntity.class, DataSerializers.BYTE);
    private static final DataAttribute<Optional<UUID>> OWNER = SyncedData.registerSerializer(HorseBaseEntity.class, DataSerializers.UUID);
    private int eatingGrassTicks;
    private int eatingTicks;
    private int angryTicks;
    public int type;
    public int cooldown;
    protected boolean inAir;
    protected AnimalInventory inventory;
    protected int temper;
    protected float jumpStrength;
    private boolean jumping;
    private float eatingGrassAnimationProgress;
    private float lastEatingGrassAnimationProgress;
    private float angryAnimationProgress;
    private float lastAngryAnimationProgress;
    private float eatingAnimationProgress;
    private float lastEatingAnimationProgress;
    protected boolean canRun = true;
    protected int soundTicks;

    public HorseBaseEntity(World world) {
        super(world);
        this.setSize(1.3964844F, 1.6F);
        this.stepHeight = 1.0F;
        this.updateInventory();
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new EscapeDangerGoal(this, 1.2));
        this.goalSelector.addGoal(1, new HorseBondWithPlayerGoal(this, 1.2));
        this.goalSelector.addGoal(2, new AnimalBreedGoal(this, 1.0, HorseBaseEntity.class));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.0));
        this.goalSelector.addGoal(6, new WaterAvoidingWanderAroundGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(HORSE_FLAGS, (byte)0);
        this.syncedData.register(OWNER, Optional.absent());
    }

    protected boolean getHorseFlag(int i) {
        return (this.syncedData.get(HORSE_FLAGS) & i) != 0;
    }

    protected void setHorseFlag(int i, boolean bl) {
        byte b = this.syncedData.get(HORSE_FLAGS);
        if (bl) {
            this.syncedData.set(HORSE_FLAGS, (byte)(b | i));
        } else {
            this.syncedData.set(HORSE_FLAGS, (byte)(b & ~i));
        }
    }

    public boolean isTame() {
        return this.getHorseFlag(2);
    }

    @Nullable
    public UUID getOwnerUuid() {
        return this.syncedData.get(OWNER).orNull();
    }

    public void setOwnerName(@Nullable UUID uUID) {
        this.syncedData.set(OWNER, Optional.fromNullable(uUID));
    }

    public float getSize() {
        return 0.5F;
    }

    @Override
    public void setAgeSize(boolean bl) {
        this.resizeBounds(bl ? this.getSize() : 1.0F);
    }

    public boolean isInAir() {
        return this.inAir;
    }

    public void setTame(boolean bl) {
        this.setHorseFlag(2, bl);
    }

    public void setInAir(boolean bl) {
        this.inAir = bl;
    }

    @Override
    public boolean isTameable(PlayerEntity playerEntity) {
        return super.isTameable(playerEntity) && this.getMobType() != MobType.UNDEAD;
    }

    @Override
    protected void updateForLeashLength(float f) {
        if (f > 6.0F && this.isEatingHay()) {
            this.setEatingHay(false);
        }
    }

    public boolean isEatingHay() {
        return this.getHorseFlag(16);
    }

    public boolean isAngry() {
        return this.getHorseFlag(32);
    }

    public boolean isBred() {
        return this.getHorseFlag(8);
    }

    public void setBred(boolean bl) {
        this.setHorseFlag(8, bl);
    }

    public void setSaddled(boolean bl) {
        this.setHorseFlag(4, bl);
    }

    public int getTemper() {
        return this.temper;
    }

    public void setTemper(int i) {
        this.temper = i;
    }

    public int addTemper(int i) {
        int j = MathHelper.clamp(this.getTemper() + i, 0, this.getMaxTemper());
        this.setTemper(j);
        return j;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        Entity entity = damageSource.getAttacker();
        return this.hasPassengers() && entity != null && this.isPassenger(entity) ? false : super.takeDamage(damageSource, f);
    }

    @Override
    public boolean isPushable() {
        return !this.hasPassengers();
    }

    private void playEatingAnimation() {
        this.setEating();
        if (!this.isSilent()) {
            this.world
                .playSound(
                    null,
                    this.x,
                    this.y,
                    this.z,
                    SoundEvents.ENTITY_HORSE_EAT,
                    this.getSoundCategory(),
                    1.0F,
                    1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F
                );
        }
    }

    @Override
    public void takeFallDamage(float f, float g) {
        if (f > 1.0F) {
            this.playSound(SoundEvents.ENTITY_HORSE_LAND, 0.4F, 1.0F);
        }

        int i = MathHelper.ceil((f * 0.5F - 3.0F) * g);
        if (i > 0) {
            this.takeDamage(DamageSource.FALL, i);
            if (this.hasPassengers()) {
                for (Entity entity : this.getAllUniquePassengers()) {
                    entity.takeDamage(DamageSource.FALL, i);
                }
            }

            BlockState blockState = this.world.getBlockState(new BlockPos(this.x, this.y - 0.2 - this.lastYaw, this.z));
            Block block = blockState.getBlock();
            if (blockState.getMaterial() != Material.AIR && !this.isSilent()) {
                BlockSounds blockSounds = block.getSounds();
                this.world
                    .playSound(
                        null,
                        this.x,
                        this.y,
                        this.z,
                        blockSounds.getStepping(),
                        this.getSoundCategory(),
                        blockSounds.getVolume() * 0.5F,
                        blockSounds.getPitch() * 0.75F
                    );
            }
        }
    }

    protected int getInventorySize() {
        return 2;
    }

    protected void updateInventory() {
        AnimalInventory animalInventory = this.inventory;
        this.inventory = new AnimalInventory("HorseChest", this.getInventorySize());
        this.inventory.setCustomName(this.getName());
        if (animalInventory != null) {
            animalInventory.removeListener(this);
            int i = Math.min(animalInventory.getSize(), this.inventory.getSize());

            for (int j = 0; j < i; j++) {
                ItemStack itemStack = animalInventory.getItem(j);
                if (!itemStack.isEmpty()) {
                    this.inventory.setItem(j, itemStack.copy());
                }
            }
        }

        this.inventory.addListener(this);
        this.updateSaddle();
    }

    protected void updateSaddle() {
        if (!this.world.isClient) {
            this.setSaddled(!this.inventory.getItem(0).isEmpty() && this.shouldAmbientStand());
        }
    }

    @Override
    public void onInventoryChanged(Inventory inventory) {
        boolean bl = this.isSaddled();
        this.updateSaddle();
        if (this.ticks > 20 && !bl && this.isSaddled()) {
            this.playSound(SoundEvents.ENTITY_HORSE_SADDLE, 0.5F, 1.0F);
        }
    }

    @Nullable
    protected HorseBaseEntity findNearestEntity(Entity entity, double d) {
        double e = Double.MAX_VALUE;
        Entity entity2 = null;

        for (Entity entity3 : this.world.getEntities(entity, entity.getShape().expanded(d, d, d), BREED_FILTER)) {
            double f = entity3.squaredDistanceTo(entity.x, entity.y, entity.z);
            if (f < e) {
                entity2 = entity3;
                e = f;
            }
        }

        return (HorseBaseEntity)entity2;
    }

    public double getCustomJumpStrength() {
        return this.getAttribute(JUMP_STRENGTH_ATTRIBUTE).get();
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        this.setEating();
        return null;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        this.setEating();
        if (this.random.nextInt(3) == 0) {
            this.updateAnger();
        }

        return null;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        this.setEating();
        if (this.random.nextInt(10) == 0 && !this.isDead()) {
            this.updateAnger();
        }

        return null;
    }

    public boolean shouldAmbientStand() {
        return true;
    }

    public boolean isSaddled() {
        return this.getHorseFlag(4);
    }

    @Nullable
    protected SoundEvent getAngrySound() {
        this.setEating();
        this.updateAnger();
        return null;
    }

    @Override
    protected void playStepSound(BlockPos blockPos, Block block) {
        if (!block.defaultState().getMaterial().isLiquid()) {
            BlockSounds blockSounds = block.getSounds();
            if (this.world.getBlockState(blockPos.up()).getBlock() == Blocks.SNOW_LAYER) {
                blockSounds = Blocks.SNOW_LAYER.getSounds();
            }

            if (this.hasPassengers() && this.canRun) {
                this.soundTicks++;
                if (this.soundTicks > 5 && this.soundTicks % 3 == 0) {
                    this.playWalkSound(blockSounds);
                } else if (this.soundTicks <= 5) {
                    this.playSound(SoundEvents.ENTITY_HORSE_STEP_WOOD, blockSounds.getVolume() * 0.15F, blockSounds.getPitch());
                }
            } else if (blockSounds == BlockSounds.WOOD) {
                this.playSound(SoundEvents.ENTITY_HORSE_STEP_WOOD, blockSounds.getVolume() * 0.15F, blockSounds.getPitch());
            } else {
                this.playSound(SoundEvents.ENTITY_HORSE_STEP, blockSounds.getVolume() * 0.15F, blockSounds.getPitch());
            }
        }
    }

    protected void playWalkSound(BlockSounds blockSounds) {
        this.playSound(SoundEvents.ENTITY_HORSE_GALLOP, blockSounds.getVolume() * 0.15F, blockSounds.getPitch());
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttributes().register(JUMP_STRENGTH_ATTRIBUTE);
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(53.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.225F);
    }

    @Override
    public int getLimitPerChunk() {
        return 6;
    }

    public int getMaxTemper() {
        return 100;
    }

    @Override
    protected float getSoundVolume() {
        return 0.8F;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }

    public void openInventory(PlayerEntity playerEntity) {
        if (!this.world.isClient && (!this.hasPassengers() || this.hasPassenger(playerEntity)) && this.isTame()) {
            this.inventory.setCustomName(this.getName());
            playerEntity.openHorseMenu(this, this.inventory);
        }
    }

    protected boolean receiveFood(PlayerEntity playerEntity, ItemStack itemStack) {
        boolean bl = false;
        float f = 0.0F;
        int i = 0;
        int j = 0;
        Item item = itemStack.getItem();
        if (item == Items.WHEAT) {
            f = 2.0F;
            i = 20;
            j = 3;
        } else if (item == Items.SUGAR) {
            f = 1.0F;
            i = 30;
            j = 3;
        } else if (item == Item.byBlock(Blocks.HAY)) {
            f = 20.0F;
            i = 180;
        } else if (item == Items.APPLE) {
            f = 3.0F;
            i = 60;
            j = 3;
        } else if (item == Items.GOLDEN_CARROT) {
            f = 4.0F;
            i = 60;
            j = 5;
            if (this.isTame() && this.getBreedingAge() == 0 && !this.isInLove()) {
                bl = true;
                this.lovePlayer(playerEntity);
            }
        } else if (item == Items.GOLDEN_APPLE) {
            f = 10.0F;
            i = 240;
            j = 10;
            if (this.isTame() && this.getBreedingAge() == 0 && !this.isInLove()) {
                bl = true;
                this.lovePlayer(playerEntity);
            }
        }

        if (this.getHealth() < this.getMaxHealth() && f > 0.0F) {
            this.heal(f);
            bl = true;
        }

        if (this.isBaby() && i > 0) {
            this.world
                .addParticle(
                    ParticleType.VILLAGER_HAPPY,
                    this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                    this.y + 0.5 + this.random.nextFloat() * this.height,
                    this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                    0.0,
                    0.0,
                    0.0
                );
            if (!this.world.isClient) {
                this.growUp(i);
            }

            bl = true;
        }

        if (j > 0 && (bl || !this.isTame()) && this.getTemper() < this.getMaxTemper()) {
            bl = true;
            if (!this.world.isClient) {
                this.addTemper(j);
            }
        }

        if (bl) {
            this.playEatingAnimation();
        }

        return bl;
    }

    protected void putPlayerOnBack(PlayerEntity playerEntity) {
        playerEntity.yaw = this.yaw;
        playerEntity.pitch = this.pitch;
        this.setEatingHay(false);
        this.setAngry(false);
        if (!this.world.isClient) {
            playerEntity.startRiding(this);
        }
    }

    @Override
    protected boolean isDead() {
        return super.isDead() && this.hasPassengers() && this.isSaddled() || this.isEatingHay() || this.isAngry();
    }

    @Override
    public boolean isBreedingItem(ItemStack itemStack) {
        return false;
    }

    private void setType() {
        this.type = 1;
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (!this.world.isClient && this.inventory != null) {
            for (int i = 0; i < this.inventory.getSize(); i++) {
                ItemStack itemStack = this.inventory.getItem(i);
                if (!itemStack.isEmpty()) {
                    this.dropItem(itemStack, 0.0F);
                }
            }
        }
    }

    @Override
    public void mobTick() {
        if (this.random.nextInt(200) == 0) {
            this.setType();
        }

        super.mobTick();
        if (!this.world.isClient) {
            if (this.random.nextInt(900) == 0 && this.deathTicks == 0) {
                this.heal(1.0F);
            }

            if (this.eatsGrass()) {
                if (!this.isEatingHay()
                    && !this.hasPassengers()
                    && this.random.nextInt(300) == 0
                    && this.world.getBlockState(new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.y) - 1, MathHelper.floor(this.z))).getBlock()
                        == Blocks.GRASS) {
                    this.setEatingHay(true);
                }

                if (this.isEatingHay() && ++this.eatingGrassTicks > 50) {
                    this.eatingGrassTicks = 0;
                    this.setEatingHay(false);
                }
            }

            this.walkToParent();
        }
    }

    protected void walkToParent() {
        if (this.isBred() && this.isBaby() && !this.isEatingHay()) {
            HorseBaseEntity horseBaseEntity = this.findNearestEntity(this, 16.0);
            if (horseBaseEntity != null && this.squaredDistanceTo(horseBaseEntity) > 4.0) {
                this.entityNavigation.findPath(horseBaseEntity);
            }
        }
    }

    public boolean eatsGrass() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.eatingTicks > 0 && ++this.eatingTicks > 30) {
            this.eatingTicks = 0;
            this.setHorseFlag(64, false);
        }

        if (this.isLogicalSideForUpdatingMovement() && this.angryTicks > 0 && ++this.angryTicks > 20) {
            this.angryTicks = 0;
            this.setAngry(false);
        }

        if (this.type > 0 && ++this.type > 8) {
            this.type = 0;
        }

        if (this.cooldown > 0) {
            this.cooldown++;
            if (this.cooldown > 300) {
                this.cooldown = 0;
            }
        }

        this.lastEatingGrassAnimationProgress = this.eatingGrassAnimationProgress;
        if (this.isEatingHay()) {
            this.eatingGrassAnimationProgress = this.eatingGrassAnimationProgress + ((1.0F - this.eatingGrassAnimationProgress) * 0.4F + 0.05F);
            if (this.eatingGrassAnimationProgress > 1.0F) {
                this.eatingGrassAnimationProgress = 1.0F;
            }
        } else {
            this.eatingGrassAnimationProgress = this.eatingGrassAnimationProgress + ((0.0F - this.eatingGrassAnimationProgress) * 0.4F - 0.05F);
            if (this.eatingGrassAnimationProgress < 0.0F) {
                this.eatingGrassAnimationProgress = 0.0F;
            }
        }

        this.lastAngryAnimationProgress = this.angryAnimationProgress;
        if (this.isAngry()) {
            this.eatingGrassAnimationProgress = 0.0F;
            this.lastEatingGrassAnimationProgress = this.eatingGrassAnimationProgress;
            this.angryAnimationProgress = this.angryAnimationProgress + ((1.0F - this.angryAnimationProgress) * 0.4F + 0.05F);
            if (this.angryAnimationProgress > 1.0F) {
                this.angryAnimationProgress = 1.0F;
            }
        } else {
            this.jumping = false;
            this.angryAnimationProgress = this.angryAnimationProgress
                + (
                    (0.8F * this.angryAnimationProgress * this.angryAnimationProgress * this.angryAnimationProgress - this.angryAnimationProgress) * 0.6F
                        - 0.05F
                );
            if (this.angryAnimationProgress < 0.0F) {
                this.angryAnimationProgress = 0.0F;
            }
        }

        this.lastEatingAnimationProgress = this.eatingAnimationProgress;
        if (this.getHorseFlag(64)) {
            this.eatingAnimationProgress = this.eatingAnimationProgress + ((1.0F - this.eatingAnimationProgress) * 0.7F + 0.05F);
            if (this.eatingAnimationProgress > 1.0F) {
                this.eatingAnimationProgress = 1.0F;
            }
        } else {
            this.eatingAnimationProgress = this.eatingAnimationProgress + ((0.0F - this.eatingAnimationProgress) * 0.7F - 0.05F);
            if (this.eatingAnimationProgress < 0.0F) {
                this.eatingAnimationProgress = 0.0F;
            }
        }
    }

    private void setEating() {
        if (!this.world.isClient) {
            this.eatingTicks = 1;
            this.setHorseFlag(64, true);
        }
    }

    public void setEatingHay(boolean bl) {
        this.setHorseFlag(16, bl);
    }

    public void setAngry(boolean bl) {
        if (bl) {
            this.setEatingHay(false);
        }

        this.setHorseFlag(32, bl);
    }

    private void updateAnger() {
        if (this.isLogicalSideForUpdatingMovement()) {
            this.angryTicks = 1;
            this.setAngry(true);
        }
    }

    public void playAngrySound() {
        this.updateAnger();
        SoundEvent soundEvent = this.getAngrySound();
        if (soundEvent != null) {
            this.playSound(soundEvent, this.getSoundVolume(), this.getSoundPitch());
        }
    }

    public boolean bondWithPlayer(PlayerEntity playerEntity) {
        this.setOwnerName(playerEntity.getUuid());
        this.setTame(true);
        if (playerEntity instanceof ServerPlayerEntity) {
            CriterionTriggers.TAME_ANIMAL.run((ServerPlayerEntity)playerEntity, this);
        }

        this.world.doEntityEvent(this, (byte)7);
        return true;
    }

    @Override
    public void moveRelative(float f, float g, float h) {
        if (this.hasPassengers() && this.canBeControlledByRider() && this.isSaddled()) {
            LivingEntity livingEntity = (LivingEntity)this.getControllingPassenger();
            this.yaw = livingEntity.yaw;
            this.lastYaw = this.yaw;
            this.pitch = livingEntity.pitch * 0.5F;
            this.setRotation(this.yaw, this.pitch);
            this.bodyYaw = this.yaw;
            this.headYaw = this.bodyYaw;
            f = livingEntity.sidewaysSpeed * 0.5F;
            h = livingEntity.forwardSpeed;
            if (h <= 0.0F) {
                h *= 0.25F;
                this.soundTicks = 0;
            }

            if (this.onGround && this.jumpStrength == 0.0F && this.isAngry() && !this.jumping) {
                f = 0.0F;
                h = 0.0F;
            }

            if (this.jumpStrength > 0.0F && !this.isInAir() && this.onGround) {
                this.velocityY = this.getCustomJumpStrength() * this.jumpStrength;
                if (this.hasStatusEffect(StatusEffects.JUMP_BOOST)) {
                    this.velocityY = this.velocityY + (this.getEffectInstance(StatusEffects.JUMP_BOOST).getAmplifier() + 1) * 0.1F;
                }

                this.setInAir(true);
                this.velocityDirty = true;
                if (h > 0.0F) {
                    float i = MathHelper.sin(this.yaw * (float) (Math.PI / 180.0));
                    float j = MathHelper.cos(this.yaw * (float) (Math.PI / 180.0));
                    this.velocityX = this.velocityX + -0.4F * i * this.jumpStrength;
                    this.velocityZ = this.velocityZ + 0.4F * j * this.jumpStrength;
                    this.playSound(SoundEvents.ENTITY_HORSE_JUMP, 0.4F, 1.0F);
                }

                this.jumpStrength = 0.0F;
            }

            this.flyingSpeed = this.getSpeed() * 0.1F;
            if (this.isLogicalSideForUpdatingMovement()) {
                this.setSpeed((float)this.getAttribute(EntityAttributes.MOVEMENT_SPEED).get());
                super.moveRelative(f, g, h);
            } else if (livingEntity instanceof PlayerEntity) {
                this.velocityX = 0.0;
                this.velocityY = 0.0;
                this.velocityZ = 0.0;
            }

            if (this.onGround) {
                this.jumpStrength = 0.0F;
                this.setInAir(false);
            }

            this.lastWalkAnimationSpeed = this.walkAnimationSpeed;
            double d = this.x - this.lastX;
            double e = this.z - this.lastZ;
            float k = MathHelper.sqrt(d * d + e * e) * 4.0F;
            if (k > 1.0F) {
                k = 1.0F;
            }

            this.walkAnimationSpeed = this.walkAnimationSpeed + (k - this.walkAnimationSpeed) * 0.4F;
            this.walkAnimationProgress = this.walkAnimationProgress + this.walkAnimationSpeed;
        } else {
            this.flyingSpeed = 0.02F;
            super.moveRelative(f, g, h);
        }
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper, Class<?> class_) {
        MobEntity.registerSchema(dataFixerUpper, class_);
        dataFixerUpper.register(References.ENTITY, new EntitySlotFix(class_, "SaddleItem"));
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putBoolean("EatingHaystack", this.isEatingHay());
        nbtCompound.putBoolean("Bred", this.isBred());
        nbtCompound.putInt("Temper", this.getTemper());
        nbtCompound.putBoolean("Tame", this.isTame());
        if (this.getOwnerUuid() != null) {
            nbtCompound.putString("OwnerUUID", this.getOwnerUuid().toString());
        }

        if (!this.inventory.getItem(0).isEmpty()) {
            nbtCompound.put("SaddleItem", this.inventory.getItem(0).writeNbt(new NbtCompound()));
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setEatingHay(nbtCompound.getBoolean("EatingHaystack"));
        this.setBred(nbtCompound.getBoolean("Bred"));
        this.setTemper(nbtCompound.getInt("Temper"));
        this.setTame(nbtCompound.getBoolean("Tame"));
        String string;
        if (nbtCompound.contains("OwnerUUID", 8)) {
            string = nbtCompound.getString("OwnerUUID");
        } else {
            String string2 = nbtCompound.getString("Owner");
            string = UserConverter.convertMobOwner(this.getServer(), string2);
        }

        if (!string.isEmpty()) {
            this.setOwnerName(UUID.fromString(string));
        }

        EntityAttributeInstance entityAttributeInstance = this.getAttributes().get("Speed");
        if (entityAttributeInstance != null) {
            this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(entityAttributeInstance.getBase() * 0.25);
        }

        if (nbtCompound.contains("SaddleItem", 10)) {
            ItemStack itemStack = new ItemStack(nbtCompound.getCompound("SaddleItem"));
            if (itemStack.getItem() == Items.SADDLE) {
                this.inventory.setItem(0, itemStack);
            }
        }

        this.updateSaddle();
    }

    @Override
    public boolean canBreedWith(AnimalEntity animalEntity) {
        return false;
    }

    protected boolean canBreed() {
        return !this.hasPassengers() && !this.isRiding() && this.isTame() && !this.isBaby() && this.getHealth() >= this.getMaxHealth() && this.isInLove();
    }

    @Nullable
    @Override
    public PassiveEntity makeChild(PassiveEntity passiveEntity) {
        return null;
    }

    protected void setChildAttributes(PassiveEntity passiveEntity, HorseBaseEntity horseBaseEntity) {
        double d = this.getAttribute(EntityAttributes.MAX_HEALTH).getBase()
            + passiveEntity.getAttribute(EntityAttributes.MAX_HEALTH).getBase()
            + this.getChildHealthBonus();
        horseBaseEntity.getAttribute(EntityAttributes.MAX_HEALTH).setBase(d / 3.0);
        double e = this.getAttribute(JUMP_STRENGTH_ATTRIBUTE).getBase()
            + passiveEntity.getAttribute(JUMP_STRENGTH_ATTRIBUTE).getBase()
            + this.getChildJumpStrengthBonus();
        horseBaseEntity.getAttribute(JUMP_STRENGTH_ATTRIBUTE).setBase(e / 3.0);
        double f = this.getAttribute(EntityAttributes.MOVEMENT_SPEED).getBase()
            + passiveEntity.getAttribute(EntityAttributes.MOVEMENT_SPEED).getBase()
            + this.getMovementSpeedBonus();
        horseBaseEntity.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(f / 3.0);
    }

    @Override
    public boolean canBeControlledByRider() {
        return this.getControllingPassenger() instanceof LivingEntity;
    }

    @Environment(EnvType.CLIENT)
    public float getGrassAnimationProgress(float f) {
        return this.lastEatingGrassAnimationProgress + (this.eatingGrassAnimationProgress - this.lastEatingGrassAnimationProgress) * f;
    }

    @Environment(EnvType.CLIENT)
    public float getAngryAnimationProgress(float f) {
        return this.lastAngryAnimationProgress + (this.angryAnimationProgress - this.lastAngryAnimationProgress) * f;
    }

    @Environment(EnvType.CLIENT)
    public float getEatingAnimationProgress(float f) {
        return this.lastEatingAnimationProgress + (this.eatingAnimationProgress - this.lastEatingAnimationProgress) * f;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setJumpStrength(int i) {
        if (this.isSaddled()) {
            if (i < 0) {
                i = 0;
            } else {
                this.jumping = true;
                this.updateAnger();
            }

            if (i >= 90) {
                this.jumpStrength = 1.0F;
            } else {
                this.jumpStrength = 0.4F + 0.4F * i / 90.0F;
            }
        }
    }

    @Override
    public boolean canJump() {
        return this.isSaddled();
    }

    @Override
    public void startJumping(int i) {
        this.jumping = true;
        this.updateAnger();
    }

    @Override
    public void stopJumping() {
    }

    @Override
    public void updateRiderPositon(Entity entity) {
        super.updateRiderPositon(entity);
        if (entity instanceof MobEntity) {
            MobEntity mobEntity = (MobEntity)entity;
            this.bodyYaw = mobEntity.bodyYaw;
        }

        if (this.lastAngryAnimationProgress > 0.0F) {
            float f = MathHelper.sin(this.bodyYaw * (float) (Math.PI / 180.0));
            float g = MathHelper.cos(this.bodyYaw * (float) (Math.PI / 180.0));
            float h = 0.7F * this.lastAngryAnimationProgress;
            float i = 0.15F * this.lastAngryAnimationProgress;
            entity.setPosition(this.x + h * f, this.y + this.getMountHeight() + entity.getRideHeight() + i, this.z - h * g);
            if (entity instanceof LivingEntity) {
                ((LivingEntity)entity).bodyYaw = this.bodyYaw;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    protected void addTamingParticles(boolean bl) {
        ParticleType particleType = bl ? ParticleType.HEART : ParticleType.SMOKE_NORMAL;

        for (int i = 0; i < 7; i++) {
            double d = this.random.nextGaussian() * 0.02;
            double e = this.random.nextGaussian() * 0.02;
            double f = this.random.nextGaussian() * 0.02;
            this.world
                .addParticle(
                    particleType,
                    this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                    this.y + 0.5 + this.random.nextFloat() * this.height,
                    this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                    d,
                    e,
                    f
                );
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 7) {
            this.addTamingParticles(true);
        } else if (b == 6) {
            this.addTamingParticles(false);
        } else {
            super.doEvent(b);
        }
    }

    protected float getChildHealthBonus() {
        return 15.0F + this.random.nextInt(8) + this.random.nextInt(9);
    }

    protected double getChildJumpStrengthBonus() {
        return 0.4F + this.random.nextDouble() * 0.2 + this.random.nextDouble() * 0.2 + this.random.nextDouble() * 0.2;
    }

    protected double getMovementSpeedBonus() {
        return (0.45F + this.random.nextDouble() * 0.3 + this.random.nextDouble() * 0.3 + this.random.nextDouble() * 0.3) * 0.25;
    }

    @Override
    public boolean isClimbing() {
        return false;
    }

    @Override
    public float getEyeHeight() {
        return this.height;
    }

    public boolean hasArmorSlot() {
        return false;
    }

    public boolean isHorseArmor(ItemStack itemStack) {
        return false;
    }

    @Override
    public boolean replaceItem(int i, ItemStack itemStack) {
        int j = i - 400;
        if (j >= 0 && j < 2 && j < this.inventory.getSize()) {
            if (j == 0 && itemStack.getItem() != Items.SADDLE) {
                return false;
            } else if (j != 1 || this.hasArmorSlot() && this.isHorseArmor(itemStack)) {
                this.inventory.setItem(j, itemStack);
                this.updateSaddle();
                return true;
            } else {
                return false;
            }
        } else {
            int k = i - 500 + 2;
            if (k >= 2 && k < this.inventory.getSize()) {
                this.inventory.setItem(k, itemStack);
                return true;
            } else {
                return false;
            }
        }
    }

    @Nullable
    @Override
    public Entity getControllingPassenger() {
        return this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
    }

    @Nullable
    @Override
    public EntityData initialize(LocalDifficulty localDifficulty, @Nullable EntityData entityData) {
        entityData = super.initialize(localDifficulty, entityData);
        if (this.random.nextInt(5) == 0) {
            this.setBreedingAge(-24000);
        }

        return entityData;
    }
}

