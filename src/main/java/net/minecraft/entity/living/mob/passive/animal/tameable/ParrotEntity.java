package net.minecraft.entity.living.mob.passive.animal.tameable;

import com.google.common.base.Predicate;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.ai.control.FlyingMovementControl;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FlyingFollowOwnerGoal;
import net.minecraft.entity.ai.goal.FlyingWaterAvoidingWanderAroundGoal;
import net.minecraft.entity.ai.goal.FollowMobGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.PerchOnShoulderGoal;
import net.minecraft.entity.ai.goal.SitGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.pathing.AirPathNavigation;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.passive.animal.FlyingAnimal;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_33560435;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class ParrotEntity extends PerchableTameableEntity implements FlyingAnimal {
    private static final DataAttribute<Integer> VARIANT = SyncedData.registerSerializer(ParrotEntity.class, DataSerializers.INTEGER);
    private static final Predicate<MobEntity> CAN_IMITATE = new Predicate<MobEntity>() {
        public boolean apply(@Nullable MobEntity mobEntity) {
            return mobEntity != null && ParrotEntity.SOUND_EVENTS.containsKey(Entities.REGISTRY.getId((Class<? extends Entity>)mobEntity.getClass()));
        }
    };
    private static final Item POISON_ITEM = Items.COOKIE;
    private static final Set<Item> TAMING_ITEMS = Sets.newHashSet(Items.WHEAT_SEEDS, Items.MELON_SEEDS, Items.PUMPKIN_SEEDS, Items.BEETROOT_SEEDS);
    private static final Int2ObjectMap<SoundEvent> SOUND_EVENTS = new Int2ObjectOpenHashMap<>(32);
    public float flapProgress;
    public float flapSpeed;
    public float lastFlapSpeed;
    public float lastFlapProgress;
    public float flapping = 1.0F;
    private boolean party;
    private BlockPos nearbyRecordPos;

    public ParrotEntity(World world) {
        super(world);
        this.setSize(0.5F, 0.9F);
        this.movementControl = new FlyingMovementControl(this);
    }

    @Nullable
    @Override
    public EntityData initialize(LocalDifficulty localDifficulty, @Nullable EntityData entityData) {
        this.setVariant(this.random.nextInt(5));
        return super.initialize(localDifficulty, entityData);
    }

    @Override
    protected void initGoals() {
        this.sitGoal = new SitGoal(this);
        this.goalSelector.addGoal(0, new EscapeDangerGoal(this, 1.25));
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(2, this.sitGoal);
        this.goalSelector.addGoal(2, new FlyingFollowOwnerGoal(this, 1.0, 5.0F, 1.0F));
        this.goalSelector.addGoal(2, new FlyingWaterAvoidingWanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(3, new PerchOnShoulderGoal(this));
        this.goalSelector.addGoal(3, new FollowMobGoal(this, 1.0, 3.0F, 20.0F));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(6.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.4F);
    }

    @Override
    protected PathNavigation createNavigation(World world) {
        AirPathNavigation airPathNavigation = new AirPathNavigation(this, world);
        airPathNavigation.setCanOpenDoors(false);
        airPathNavigation.setCanSwim(true);
        airPathNavigation.setCanPassThroughDoors(true);
        return airPathNavigation;
    }

    @Override
    public float getEyeHeight() {
        return this.height * 0.6F;
    }

    @Override
    public void mobTick() {
        shouldImitateNearbyMob(this.world, this);
        if (this.nearbyRecordPos == null
            || this.nearbyRecordPos.squaredDistanceTo(this.x, this.y, this.z) > 12.0
            || this.world.getBlockState(this.nearbyRecordPos).getBlock() != Blocks.JUKEBOX) {
            this.party = false;
            this.nearbyRecordPos = null;
        }

        super.mobTick();
        this.tickFlapping();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setRecordPlayingNearby(BlockPos blockPos, boolean bl) {
        this.nearbyRecordPos = blockPos;
        this.party = bl;
    }

    @Environment(EnvType.CLIENT)
    public boolean isPartyParrot() {
        return this.party;
    }

    private void tickFlapping() {
        this.lastFlapProgress = this.flapProgress;
        this.lastFlapSpeed = this.flapSpeed;
        this.flapSpeed = (float)(this.flapSpeed + (this.onGround ? -1 : 4) * 0.3);
        this.flapSpeed = MathHelper.clamp(this.flapSpeed, 0.0F, 1.0F);
        if (!this.onGround && this.flapping < 1.0F) {
            this.flapping = 1.0F;
        }

        this.flapping = (float)(this.flapping * 0.9);
        if (!this.onGround && this.velocityY < 0.0) {
            this.velocityY *= 0.6;
        }

        this.flapProgress = this.flapProgress + this.flapping * 2.0F;
    }

    private static boolean shouldImitateNearbyMob(World world, Entity entity) {
        if (!entity.isSilent() && world.random.nextInt(50) == 0) {
            List<MobEntity> list = world.getEntitiesOfType(MobEntity.class, entity.getShape().expand(20.0), CAN_IMITATE);
            if (!list.isEmpty()) {
                SoundEvent soundEvent = getImitationSound(
                    Entities.REGISTRY.getId((Class<? extends Entity>)list.get(world.random.nextInt(list.size())).getClass()),
                    Entities.getId(ParrotEntity.class)
                );
                world.playSound(null, entity.x, entity.y, entity.z, soundEvent, entity.getSoundCategory(), 0.7F, getPitch(world.random));
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (!this.world.isClient && this.isTamed() && this.isOwner(playerEntity)) {
            this.sitGoal.setEnabledWithOwner(!this.isSitting());
        }

        if (itemStack.getItem() == POISON_ITEM) {
            if (!playerEntity.abilities.creativeMode) {
                itemStack.decrease(1);
            }

            if (!this.isSilent()) {
                this.world
                    .playSound(
                        null,
                        this.x,
                        this.y,
                        this.z,
                        SoundEvents.ENTITY_PARROT_EAT,
                        this.getSoundCategory(),
                        1.0F,
                        1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F
                    );
            }

            if (!this.isTamed() && !this.world.isClient) {
                if (this.random.nextInt(3) == 0) {
                    this.setTamed(true);
                    this.setOwnerUuid(playerEntity.getUuid());
                    this.addTamingParticles(true);
                    this.world.doEntityEvent(this, (byte)7);
                } else {
                    this.addTamingParticles(false);
                    this.world.doEntityEvent(this, (byte)6);
                }
            }
        } else if (TAMING_ITEMS.contains(itemStack.getItem()) && !playerEntity.abilities.creativeMode) {
            itemStack.decrease(1);
        }

        return super.interactMob(playerEntity, interactionHand);
    }

    @Override
    public boolean isBreedingItem(ItemStack itemStack) {
        return false;
    }

    @Override
    public void takeFallDamage(float f, float g) {
    }

    @Override
    protected void checkFallDamage(double d, boolean bl, BlockState blockState, BlockPos blockPos) {
    }

    @Override
    public boolean canBreedWith(AnimalEntity animalEntity) {
        return false;
    }

    @Nullable
    @Override
    public PassiveEntity makeChild(PassiveEntity passiveEntity) {
        return null;
    }

    public static void playAmbientSound(World world, Entity entity) {
        if (!entity.isSilent() && !shouldImitateNearbyMob(world, entity) && world.random.nextInt(200) == 0) {
            SoundEvent soundEvent = pickAmbientSound(world.random, Entities.getId(ParrotEntity.class));
            float f = SOUND_EVENTS.containsValue(soundEvent) ? 0.7F : 1.0F;
            world.playSound(null, entity.x, entity.y, entity.z, soundEvent, entity.getSoundCategory(), f, getPitch(world.random));
        }
    }

    @Override
    public boolean tryDamage(Entity entity) {
        return entity.takeDamage(DamageSource.mob(this), 3.0F);
    }

    @Nullable
    @Override
    public SoundEvent getAmbientSound() {
        return pickAmbientSound(this.random, Entities.getKey(this));
    }

    private static SoundEvent pickAmbientSound(Random random, Identifier identifier) {
        if (random.nextInt(1000) == 0) {
            List<Integer> list = new ArrayList<>(SOUND_EVENTS.keySet());
            return getImitationSound(list.get(random.nextInt(list.size())), identifier);
        } else {
            return SoundEvents.ENTITY_PARROT_AMBIENT;
        }
    }

    public static SoundEvent getImitationSound(int i, Identifier identifier) {
        if (SOUND_EVENTS.containsKey(i)) {
            SoundEvent soundEvent = SOUND_EVENTS.get(i);
            return new C_33560435(soundEvent.getLocation(), identifier, SoundEvent.REGISTRY.getId(soundEvent));
        } else {
            return SoundEvents.ENTITY_PARROT_AMBIENT;
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_PARROT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_PARROT_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos blockPos, Block block) {
        this.playSound(SoundEvents.ENTITY_PARROT_STEP, 0.15F, 1.0F);
    }

    @Override
    protected float playFlapSound(float f) {
        this.playSound(SoundEvents.ENTITY_PARROT_FLY, 0.15F, 1.0F);
        return f + this.flapSpeed / 2.0F;
    }

    @Override
    protected boolean makesFlapSounds() {
        return true;
    }

    @Override
    protected float getSoundPitch() {
        return getPitch(this.random);
    }

    private static float getPitch(Random random) {
        return (random.nextFloat() - random.nextFloat()) * 0.2F + 2.0F;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.ANIMALS;
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    @Override
    protected void pushAway(Entity entity) {
        if (!(entity instanceof PlayerEntity)) {
            super.pushAway(entity);
        }
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if (this.sitGoal != null) {
            this.sitGoal.setEnabledWithOwner(false);
        }

        return super.takeDamage(damageSource, f);
    }

    public int getVariant() {
        return MathHelper.clamp(this.syncedData.get(VARIANT), 0, 4);
    }

    public void setVariant(int i) {
        this.syncedData.set(VARIANT, i);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(VARIANT, 0);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("Variant", this.getVariant());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setVariant(nbtCompound.getInt("Variant"));
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.PARROT;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFlying() {
        return this.world.getBlockState(new BlockPos(this.x, this.y, this.z).down()).isFullBlock();
    }

    static {
        SOUND_EVENTS.put(4, SoundEvents.ENTITY_ELDER_GUARDIAN_AMBIENT_LAND);
        SOUND_EVENTS.put(5, SoundEvents.ENTITY_WITHER_SKELETON_AMBIENT);
        SOUND_EVENTS.put(6, SoundEvents.ENTITY_STRAY_AMBIENT);
        SOUND_EVENTS.put(23, SoundEvents.ENTITY_HUSK_AMBIENT);
        SOUND_EVENTS.put(27, SoundEvents.ENTITY_ZOMBIE_VILLAGER_AMBIENT);
        SOUND_EVENTS.put(34, SoundEvents.ENTITY_EVOCATION_ILLAGER_AMBIENT);
        SOUND_EVENTS.put(35, SoundEvents.ENTITY_VEX_AMBIENT);
        SOUND_EVENTS.put(36, SoundEvents.ENTITY_VINDICATION_ILLAGER_AMBIENT);
        SOUND_EVENTS.put(37, SoundEvents.ENTITY_ILLUSION_ILLAGER_AMBIENT);
        SOUND_EVENTS.put(50, SoundEvents.ENTITY_CREEPER_PRIMED);
        SOUND_EVENTS.put(51, SoundEvents.ENTITY_SKELETON_AMBIENT);
        SOUND_EVENTS.put(52, SoundEvents.ENTITY_SPIDER_AMBIENT);
        SOUND_EVENTS.put(54, SoundEvents.ENTITY_ZOMBIE_AMBIENT);
        SOUND_EVENTS.put(55, SoundEvents.ENTITY_SLIME_SQUISH);
        SOUND_EVENTS.put(56, SoundEvents.ENTITY_GHAST_AMBIENT);
        SOUND_EVENTS.put(57, SoundEvents.ENTITY_ZOMBIE_PIG_AMBIENT);
        SOUND_EVENTS.put(58, SoundEvents.ENTITY_ENDERMEN_AMBIENT);
        SOUND_EVENTS.put(59, SoundEvents.ENTITY_SPIDER_AMBIENT);
        SOUND_EVENTS.put(60, SoundEvents.ENTITY_SILVERFISH_AMBIENT);
        SOUND_EVENTS.put(61, SoundEvents.ENTITY_BLAZE_AMBIENT);
        SOUND_EVENTS.put(62, SoundEvents.ENTITY_MAGMACUBE_SQUISH);
        SOUND_EVENTS.put(63, SoundEvents.ENTITY_ENDERDRAGON_AMBIENT);
        SOUND_EVENTS.put(64, SoundEvents.ENTITY_WITHER_AMBIENT);
        SOUND_EVENTS.put(66, SoundEvents.ENTITY_WITCH_AMBIENT);
        SOUND_EVENTS.put(67, SoundEvents.ENTITY_ENDERMITE_AMBIENT);
        SOUND_EVENTS.put(68, SoundEvents.ENTITY_GUARDIAN_AMBIENT_LAND);
        SOUND_EVENTS.put(69, SoundEvents.ENTITY_SHULKER_AMBIENT);
        SOUND_EVENTS.put(95, SoundEvents.ENTITY_WOLF_AMBIENT);
        SOUND_EVENTS.put(102, SoundEvents.ENTITY_POLAR_BEAR_AMBIENT);
    }
}

