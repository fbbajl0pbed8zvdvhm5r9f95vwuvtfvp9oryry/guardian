package net.minecraft.entity.living.mob.passive.animal.tameable;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractLogBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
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
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.passive.animal.FlyingAnimal;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.BlockTags;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class ParrotEntity extends PerchableTameableEntity implements FlyingAnimal {
    private static final DataAttribute<Integer> VARIANT = SyncedData.registerSerializer(ParrotEntity.class, DataSerializers.INTEGER);
    private static final Predicate<MobEntity> CAN_IMITATE = new Predicate<MobEntity>() {
        public boolean test(@Nullable MobEntity mobEntity) {
            return mobEntity != null && ParrotEntity.SOUND_EVENTS.containsKey(mobEntity.getType());
        }
    };
    private static final Item POISON_ITEM = Items.COOKIE;
    private static final Set<Item> TAMING_ITEMS = Sets.newHashSet(Items.WHEAT_SEEDS, Items.MELON_SEEDS, Items.PUMPKIN_SEEDS, Items.BEETROOT_SEEDS);
    private static final Map<EntityType<?>, SoundEvent> SOUND_EVENTS = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put(EntityType.BLAZE, SoundEvents.ENTITY_PARROT_IMITATE_BLAZE);
        hashMap.put(EntityType.CAVE_SPIDER, SoundEvents.ENTITY_PARROT_IMITATE_SPIDER);
        hashMap.put(EntityType.CREEPER, SoundEvents.ENTITY_PARROT_IMITATE_CREEPER);
        hashMap.put(EntityType.DROWNED, SoundEvents.ENTITY_ENTITY_PARROT_IMITATE_DROWNED);
        hashMap.put(EntityType.ELDER_GUARDIAN, SoundEvents.ENTITY_PARROT_IMITATE_ELDER_GUARDIAN);
        hashMap.put(EntityType.ENDER_DRAGON, SoundEvents.ENTITY_PARROT_IMITATE_ENDERDRAGON);
        hashMap.put(EntityType.ENDERMAN, SoundEvents.ENTITY_PARROT_IMITATE_ENDERMAN);
        hashMap.put(EntityType.ENDERMITE, SoundEvents.ENTITY_PARROT_IMITATE_ENDERMITE);
        hashMap.put(EntityType.EVOCATION_ILLAGER, SoundEvents.ENTITY_PARROT_IMITATE_EVOCATION_ILLAGER);
        hashMap.put(EntityType.GHAST, SoundEvents.ENTITY_PARROT_IMITATE_GHAST);
        hashMap.put(EntityType.GUARDIAN, SoundEvents.ENTITY_PARROT_IMITATE_GUARDIAN);
        hashMap.put(EntityType.HUSK, SoundEvents.ENTITY_PARROT_IMITATE_HUSK);
        hashMap.put(EntityType.ILLUSION_ILLAGER, SoundEvents.ENTITY_PARROT_IMITATE_ILLUSION_ILLAGER);
        hashMap.put(EntityType.MAGMA_CUBE, SoundEvents.ENTITY_PARROT_IMITATE_MAGMACUBE);
        hashMap.put(EntityType.ZOMBIE_PIGMAN, SoundEvents.ENTITY_PARROT_IMITATE_ZOMBIE_PIGMAN);
        hashMap.put(EntityType.PANDA, SoundEvents.ENTITY_PARROT_IMITATE_PANDA);
        hashMap.put(EntityType.PHANTOM, SoundEvents.ENTITY_PARROT_IMITATE_PHANTOM);
        hashMap.put(EntityType.PILLAGER, SoundEvents.ENTITY_PARROT_IMITATE_PILLAGER);
        hashMap.put(EntityType.POLAR_BEAR, SoundEvents.ENTITY_PARROT_IMITATE_POLAR_BEAR);
        hashMap.put(EntityType.RAVAGER, SoundEvents.ENTITY_PARROT_IMITATE_RAVAGER);
        hashMap.put(EntityType.SHULKER, SoundEvents.ENTITY_PARROT_IMITATE_SHULKER);
        hashMap.put(EntityType.SILVERFISH, SoundEvents.ENTITY_PARROT_IMITATE_SILVERFISH);
        hashMap.put(EntityType.SKELETON, SoundEvents.ENTITY_PARROT_IMITATE_SKELETON);
        hashMap.put(EntityType.SLIME, SoundEvents.ENTITY_PARROT_IMITATE_SLIME);
        hashMap.put(EntityType.SPIDER, SoundEvents.ENTITY_PARROT_IMITATE_SPIDER);
        hashMap.put(EntityType.STRAY, SoundEvents.ENTITY_PARROT_IMITATE_STRAY);
        hashMap.put(EntityType.VEX, SoundEvents.ENTITY_PARROT_IMITATE_VEX);
        hashMap.put(EntityType.VINDICATION_ILLAGER, SoundEvents.ENTITY_PARROT_IMITATE_VINDICATION_ILLAGER);
        hashMap.put(EntityType.WITCH, SoundEvents.ENTITY_PARROT_IMITATE_WITCH);
        hashMap.put(EntityType.WITCHER, SoundEvents.ENTITY_PARROT_IMITATE_WITHER);
        hashMap.put(EntityType.WITHER_SKELETON, SoundEvents.ENTITY_PARROT_IMITATE_WITHER_SKELETON);
        hashMap.put(EntityType.WOLF, SoundEvents.ENTITY_PARROT_IMITATE_WOLF);
        hashMap.put(EntityType.ZOMBIE, SoundEvents.ENTITY_PARROT_IMITATE_ZOMBIE);
        hashMap.put(EntityType.ZOMBIE_VILLAGER, SoundEvents.ENTITY_PARROT_IMITATE_ZOMBIE_VILLAGER);
    });
    public float flapProgress;
    public float flapSpeed;
    public float lastFlapSpeed;
    public float lastFlapProgress;
    public float flapping = 1.0F;
    private boolean party;
    private BlockPos nearbyRecordPos;

    public ParrotEntity(EntityType<? extends ParrotEntity> entityType, World world) {
        super(entityType, world);
        this.movementControl = new FlyingMovementControl(this);
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        this.setVariant(this.random.nextInt(5));
        return super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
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
        this.goalSelector.addGoal(3, new FollowMobGoal(this, 1.0, 3.0F, 7.0F));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttributes().register(EntityAttributes.FLYING_SPEED);
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(6.0);
        this.getAttribute(EntityAttributes.FLYING_SPEED).setBase(0.4F);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.2F);
    }

    @Override
    protected PathNavigation createNavigation(World world) {
        AirPathNavigation airPathNavigation = new AirPathNavigation(this, world);
        airPathNavigation.setCanOpenDoors(false);
        airPathNavigation.setCanFloat(true);
        airPathNavigation.setCanPassThroughDoors(true);
        return airPathNavigation;
    }

    @Override
    protected float m_86089714(C_76709098 c_76709098, C_40419101 c_40419101) {
        return c_40419101.f_84971353 * 0.6F;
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
        Vec3d vec3d = this.m_94091929();
        if (!this.onGround && vec3d.y < 0.0) {
            this.m_28162558(vec3d.m_17023014(1.0, 0.6, 1.0));
        }

        this.flapProgress = this.flapProgress + this.flapping * 2.0F;
    }

    private static boolean shouldImitateNearbyMob(World world, Entity entity) {
        if (entity.isAlive() && !entity.isSilent() && world.random.nextInt(50) == 0) {
            List<MobEntity> list = world.m_07436051(MobEntity.class, entity.getShape().expand(20.0), CAN_IMITATE);
            if (!list.isEmpty()) {
                MobEntity mobEntity = list.get(world.random.nextInt(list.size()));
                if (!mobEntity.isSilent()) {
                    SoundEvent soundEvent = getImitationSound(mobEntity.getType());
                    world.playSound(null, entity.x, entity.y, entity.z, soundEvent, entity.getSoundCategory(), 0.7F, getPitch(world.random));
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (!this.isTamed() && TAMING_ITEMS.contains(itemStack.getItem())) {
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

            if (!this.world.isClient) {
                if (this.random.nextInt(10) == 0) {
                    this.setOwner(playerEntity);
                    this.addTamingParticles(true);
                    this.world.doEntityEvent(this, (byte)7);
                } else {
                    this.addTamingParticles(false);
                    this.world.doEntityEvent(this, (byte)6);
                }
            }

            return true;
        } else if (itemStack.getItem() == POISON_ITEM) {
            if (!playerEntity.abilities.creativeMode) {
                itemStack.decrease(1);
            }

            this.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 900));
            if (playerEntity.isCreative() || !this.isInvulnerable()) {
                this.takeDamage(DamageSource.player(playerEntity), Float.MAX_VALUE);
            }

            return true;
        } else {
            if (!this.world.isClient && !this.isFlying() && this.isTamed() && this.isOwner(playerEntity)) {
                this.sitGoal.setEnabledWithOwner(!this.isSitting());
            }

            return super.interactMob(playerEntity, interactionHand);
        }
    }

    @Override
    public boolean isBreedingItem(ItemStack itemStack) {
        return false;
    }

    @Override
    public boolean canSpawn(WorldAccess worldAccess, C_31453009 c_31453009) {
        int i = MathHelper.floor(this.x);
        int j = MathHelper.floor(this.getShape().minY);
        int k = MathHelper.floor(this.z);
        BlockPos blockPos = new BlockPos(i, j, k);
        Block block = worldAccess.getBlockState(blockPos.down()).getBlock();
        return block.is(BlockTags.LEAVES)
            || block == Blocks.GRASS
            || block instanceof AbstractLogBlock
            || block == Blocks.AIR && super.canSpawn(worldAccess, c_31453009);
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
            world.playSound(null, entity.x, entity.y, entity.z, pickAmbientSound(world.random), entity.getSoundCategory(), 1.0F, getPitch(world.random));
        }
    }

    @Override
    public boolean tryDamage(Entity entity) {
        return entity.takeDamage(DamageSource.mob(this), 3.0F);
    }

    @Nullable
    @Override
    public SoundEvent getAmbientSound() {
        return pickAmbientSound(this.random);
    }

    private static SoundEvent pickAmbientSound(Random random) {
        if (random.nextInt(1000) == 0) {
            List<EntityType<?>> list = Lists.newArrayList(SOUND_EVENTS.keySet());
            return getImitationSound(list.get(random.nextInt(list.size())));
        } else {
            return SoundEvents.ENTITY_PARROT_AMBIENT;
        }
    }

    public static SoundEvent getImitationSound(EntityType<?> entityType) {
        return SOUND_EVENTS.getOrDefault(entityType, SoundEvents.ENTITY_PARROT_AMBIENT);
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
    protected void playStepSound(BlockPos blockPos, BlockState blockState) {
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
        return (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F;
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

    public boolean isFlying() {
        return !this.onGround;
    }
}

