package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.BerryBushBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.control.MovementControl;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.EscapeSunlightGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.GoToBlockGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.PounceAtTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.ai.pathing.PathBlockingType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
import net.minecraft.entity.living.mob.passive.animal.TurtleEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.mob.water.FishEntity;
import net.minecraft.entity.living.mob.water.SchoolingFishEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ItemParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;

public class C_6710431 extends AnimalEntity {
    private static final DataAttribute<Integer> f_4235385 = SyncedData.registerSerializer(C_6710431.class, DataSerializers.INTEGER);
    private static final DataAttribute<Byte> f_8239598 = SyncedData.registerSerializer(C_6710431.class, DataSerializers.BYTE);
    private static final DataAttribute<Optional<UUID>> f_2998003 = SyncedData.registerSerializer(C_6710431.class, DataSerializers.UUID);
    private static final DataAttribute<Optional<UUID>> f_0169420 = SyncedData.registerSerializer(C_6710431.class, DataSerializers.UUID);
    private static final Predicate<ItemEntity> f_7810833 = itemEntity -> !itemEntity.hasPickUpDelay() && itemEntity.isAlive();
    private static final Predicate<Entity> f_3582465 = entity -> {
        if (!(entity instanceof LivingEntity)) {
            return false;
        }

        LivingEntity livingEntity = (LivingEntity)entity;
        return livingEntity.getLastAttackedMob() != null && livingEntity.getLastAttackTime() < livingEntity.ticks + 600;
    };
    private static final Predicate<Entity> f_0934442 = entity -> entity instanceof ChickenEntity || entity instanceof RabbitEntity;
    private static final Predicate<Entity> f_3864210 = entity -> !entity.isSneaking() && EntityFilter.NOT_SPECTATOR_NOT_CREATIVE.test(entity);
    private Goal f_4704506;
    private Goal f_5993919;
    private Goal f_9871305;
    private float f_9136742;
    private float f_6727829;
    private float f_4093528;
    private float f_4016620;
    private int f_4488338;

    public C_6710431(EntityType<? extends C_6710431> entityType, World world) {
        super(entityType, world);
        this.lookControl = new C_6710431.C_0811561();
        this.movementControl = new C_6710431.C_0093866();
        this.setPathfindingPenalty(PathBlockingType.DANGER_OTHER, 0.0F);
        this.setPathfindingPenalty(PathBlockingType.DAMAGE_OTHER, 0.0F);
        this.setCanPickupLoot(true);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(f_2998003, Optional.empty());
        this.syncedData.register(f_0169420, Optional.empty());
        this.syncedData.register(f_4235385, 0);
        this.syncedData.register(f_8239598, (byte)0);
    }

    @Override
    protected void initGoals() {
        this.f_4704506 = new ActiveTargetGoal<>(
            this, AnimalEntity.class, 10, false, false, livingEntity -> livingEntity instanceof ChickenEntity || livingEntity instanceof RabbitEntity
        );
        this.f_5993919 = new ActiveTargetGoal<>(this, TurtleEntity.class, 10, false, false, TurtleEntity.BABY_TURTLE_ON_LAND_FILTER);
        this.f_9871305 = new ActiveTargetGoal<>(this, FishEntity.class, 20, false, false, livingEntity -> livingEntity instanceof SchoolingFishEntity);
        this.goalSelector.addGoal(0, new C_6710431.C_2104111());
        this.goalSelector.addGoal(1, new C_6710431.C_9981121());
        this.goalSelector.addGoal(2, new C_6710431.C_0455928(2.2));
        this.goalSelector
            .addGoal(
                3,
                new FleeEntityGoal<>(
                    this,
                    PlayerEntity.class,
                    16.0F,
                    1.6,
                    1.4,
                    livingEntity -> f_3864210.test(livingEntity) && !this.m_4658082(livingEntity.getUuid()) && !this.m_3045464()
                )
            );
        this.goalSelector
            .addGoal(
                3, new FleeEntityGoal<>(this, WolfEntity.class, 8.0F, 1.6, 1.4, livingEntity -> !((WolfEntity)livingEntity).isTamed() && !this.m_3045464())
            );
        this.goalSelector.addGoal(4, new C_6710431.C_3198485());
        this.goalSelector.addGoal(5, new C_6710431.C_4895538());
        this.goalSelector.addGoal(5, new C_6710431.C_8280602(1.0));
        this.goalSelector.addGoal(5, new C_6710431.C_8080399(1.25));
        this.goalSelector.addGoal(6, new C_6710431.C_9016947(1.2F, true));
        this.goalSelector.addGoal(6, new C_6710431.C_2173880());
        this.goalSelector.addGoal(7, new C_6710431.C_1514065(this, 1.25));
        this.goalSelector.addGoal(8, new C_6710431.C_6222634(32, 200));
        this.goalSelector.addGoal(9, new C_6710431.C_6040834(1.2F, 12, 2));
        this.goalSelector.addGoal(9, new PounceAtTargetGoal(this, 0.4F));
        this.goalSelector.addGoal(10, new WaterAvoidingWanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(10, new C_6710431.C_5109045());
        this.goalSelector.addGoal(11, new C_6710431.C_6982856(this, PlayerEntity.class, 24.0F));
        this.goalSelector.addGoal(12, new C_6710431.C_8329482());
        this.targetSelector
            .addGoal(
                3,
                new C_6710431.C_0672537(
                    LivingEntity.class, false, false, livingEntity -> f_3582465.test(livingEntity) && !this.m_4658082(livingEntity.getUuid())
                )
            );
    }

    @Override
    public SoundEvent m_8303661(ItemStack itemStack) {
        return SoundEvents.f_7592356;
    }

    @Override
    public void mobTick() {
        if (!this.world.isClient && this.isAlive() && this.isLocallyControlled()) {
            this.f_4488338++;
            ItemStack itemStack = this.getEquipment(EquipmentSlot.MAIN_HAND);
            if (this.m_3656386(itemStack)) {
                if (this.f_4488338 > 600) {
                    ItemStack itemStack2 = itemStack.finishUsing(this.world, this);
                    if (!itemStack2.isEmpty()) {
                        this.setEquipment(EquipmentSlot.MAIN_HAND, itemStack2);
                    }

                    this.f_4488338 = 0;
                } else if (this.f_4488338 > 560 && this.random.nextFloat() < 0.1F) {
                    this.playSound(this.m_8303661(itemStack), 1.0F, 1.0F);
                    this.world.doEntityEvent(this, (byte)45);
                }
            }

            LivingEntity livingEntity = this.getAttackTarget();
            if (livingEntity == null || !livingEntity.isAlive()) {
                this.m_6975091(false);
                this.m_6298017(false);
            }
        }

        if (this.isSleeping() || this.isDead()) {
            this.jumping = false;
            this.sidewaysSpeed = 0.0F;
            this.forwardSpeed = 0.0F;
            this.rotationSpeed = 0.0F;
        }

        super.mobTick();
        if (this.m_3045464() && this.random.nextFloat() < 0.05F) {
            this.playSound(SoundEvents.f_1517830, 1.0F, 1.0F);
        }
    }

    @Override
    protected boolean isDead() {
        return this.getHealth() <= 0.0F;
    }

    private boolean m_3656386(ItemStack itemStack) {
        return itemStack.getItem().m_8639798() && this.getAttackTarget() == null && this.onGround && !this.isSleeping();
    }

    @Override
    protected void addRandomEquipment(LocalDifficulty localDifficulty) {
        if (this.random.nextFloat() < 0.2F) {
            float f = this.random.nextFloat();
            ItemStack itemStack;
            if (f < 0.05F) {
                itemStack = new ItemStack(Items.EMERALD);
            } else if (f < 0.2F) {
                itemStack = new ItemStack(Items.EGG);
            } else if (f < 0.4F) {
                itemStack = this.random.nextBoolean() ? new ItemStack(Items.RABBIT_FOOT) : new ItemStack(Items.RABBIT_HIDE);
            } else if (f < 0.6F) {
                itemStack = new ItemStack(Items.WHEAT);
            } else if (f < 0.8F) {
                itemStack = new ItemStack(Items.LEATHER);
            } else {
                itemStack = new ItemStack(Items.FEATHER);
            }

            this.setEquipment(EquipmentSlot.MAIN_HAND, itemStack);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 45) {
            ItemStack itemStack = this.getEquipment(EquipmentSlot.MAIN_HAND);
            if (!itemStack.isEmpty()) {
                for (int i = 0; i < 8; i++) {
                    Vec3d vec3d = new Vec3d((this.random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0)
                        .rotateX(-this.pitch * (float) (Math.PI / 180.0))
                        .rotateY(-this.yaw * (float) (Math.PI / 180.0));
                    this.world
                        .addParticle(
                            new ItemParticleOptions(ParticleTypes.ITEM, itemStack),
                            this.x + this.getLookVector().x / 2.0,
                            this.y,
                            this.z + this.getLookVector().z / 2.0,
                            vec3d.x,
                            vec3d.y + 0.05,
                            vec3d.z
                        );
                }
            }
        } else {
            super.doEvent(b);
        }
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3F);
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(10.0);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(32.0);
        this.getAttributes().register(EntityAttributes.ATTACK_DAMAGE).setBase(2.0);
    }

    public C_6710431 makeChild(PassiveEntity passiveEntity) {
        C_6710431 c_6710431 = EntityType.f_5152503.create(this.world);
        c_6710431.m_1906329(this.random.nextBoolean() ? this.m_6599754() : ((C_6710431)passiveEntity).m_6599754());
        return c_6710431;
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_6558498 c_6558498, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        Biome biome = worldAccess.getBiome(new BlockPos(this));
        C_6710431.C_1247161 c_1247161 = C_6710431.C_1247161.m_5560504(biome);
        boolean bl = false;
        if (entityData instanceof C_6710431.C_6705172) {
            c_1247161 = ((C_6710431.C_6705172)entityData).f_4649234;
            if (((C_6710431.C_6705172)entityData).f_1698872 >= 2) {
                bl = true;
            } else {
                ((C_6710431.C_6705172)entityData).f_1698872++;
            }
        } else {
            entityData = new C_6710431.C_6705172(c_1247161);
            ((C_6710431.C_6705172)entityData).f_1698872++;
        }

        this.m_1906329(c_1247161);
        if (bl) {
            this.setBreedingAge(-24000);
        }

        this.m_2353064();
        this.addRandomEquipment(localDifficulty);
        return super.initialize(worldAccess, localDifficulty, c_6558498, entityData, nbtCompound);
    }

    private void m_2353064() {
        if (this.m_6599754() == C_6710431.C_1247161.f_3414106) {
            this.targetSelector.addGoal(4, this.f_4704506);
            this.targetSelector.addGoal(4, this.f_5993919);
            this.targetSelector.addGoal(6, this.f_9871305);
        } else {
            this.targetSelector.addGoal(4, this.f_9871305);
            this.targetSelector.addGoal(6, this.f_4704506);
            this.targetSelector.addGoal(6, this.f_5993919);
        }
    }

    @Override
    protected void eat(PlayerEntity playerEntity, ItemStack itemStack) {
        if (this.isBreedingItem(itemStack)) {
            this.playSound(this.m_8303661(itemStack), 1.0F, 1.0F);
        }

        super.eat(playerEntity, itemStack);
    }

    @Override
    protected float m_3397386(C_7147563 c_7147563, C_9864909 c_9864909) {
        return this.isBaby() ? c_9864909.f_2243091 * 0.85F : 0.4F;
    }

    public C_6710431.C_1247161 m_6599754() {
        return C_6710431.C_1247161.m_4456453(this.syncedData.get(f_4235385));
    }

    private void m_1906329(C_6710431.C_1247161 c_1247161) {
        this.syncedData.set(f_4235385, c_1247161.m_1724432());
    }

    private List<UUID> m_5358850() {
        List<UUID> list = Lists.newArrayList();
        list.add(this.syncedData.get(f_2998003).orElse(null));
        list.add(this.syncedData.get(f_0169420).orElse(null));
        return list;
    }

    private void m_6864257(@Nullable UUID uUID) {
        if (this.syncedData.get(f_2998003).isPresent()) {
            this.syncedData.set(f_0169420, Optional.ofNullable(uUID));
        } else {
            this.syncedData.set(f_2998003, Optional.ofNullable(uUID));
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        List<UUID> list = this.m_5358850();
        NbtList nbtList = new NbtList();

        for (UUID uUID : list) {
            if (uUID != null) {
                nbtList.add(NbtUtils.writeUuid(uUID));
            }
        }

        nbtCompound.put("TrustedUUIDs", nbtList);
        nbtCompound.putBoolean("Sleeping", this.isSleeping());
        nbtCompound.putString("Type", this.m_6599754().m_4292895());
        nbtCompound.putBoolean("Sitting", this.m_6056360());
        nbtCompound.putBoolean("Crouching", this.m_5214707());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        NbtList nbtList = nbtCompound.getList("TrustedUUIDs", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            this.m_6864257(NbtUtils.readUuid(nbtList.getCompound(i)));
        }

        this.m_5162198(nbtCompound.getBoolean("Sleeping"));
        this.m_1906329(C_6710431.C_1247161.m_4258468(nbtCompound.getString("Type")));
        this.m_9323446(nbtCompound.getBoolean("Sitting"));
        this.m_6975091(nbtCompound.getBoolean("Crouching"));
        this.m_2353064();
    }

    public boolean m_6056360() {
        return this.m_3357246(1);
    }

    public void m_9323446(boolean bl) {
        this.m_5986095(1, bl);
    }

    public boolean m_2799996() {
        return this.m_3357246(64);
    }

    private void m_1828769(boolean bl) {
        this.m_5986095(64, bl);
    }

    private boolean m_3045464() {
        return this.m_3357246(128);
    }

    private void m_5937358(boolean bl) {
        this.m_5986095(128, bl);
    }

    @Override
    public boolean isSleeping() {
        return this.m_3357246(32);
    }

    private void m_5162198(boolean bl) {
        this.m_5986095(32, bl);
    }

    private void m_5986095(int i, boolean bl) {
        if (bl) {
            this.syncedData.set(f_8239598, (byte)(this.syncedData.get(f_8239598) | i));
        } else {
            this.syncedData.set(f_8239598, (byte)(this.syncedData.get(f_8239598) & ~i));
        }
    }

    private boolean m_3357246(int i) {
        return (this.syncedData.get(f_8239598) & i) != 0;
    }

    @Override
    public boolean m_5148894(ItemStack itemStack) {
        EquipmentSlot equipmentSlot = MobEntity.getEquipmentSlot(itemStack);
        return !this.getEquipment(equipmentSlot).isEmpty() ? false : equipmentSlot == EquipmentSlot.MAIN_HAND && super.m_5148894(itemStack);
    }

    @Override
    protected boolean canHoldItem(ItemStack itemStack) {
        Item item = itemStack.getItem();
        ItemStack itemStack2 = this.getEquipment(EquipmentSlot.MAIN_HAND);
        return itemStack2.isEmpty() || this.f_4488338 > 0 && item.m_8639798() && !itemStack2.getItem().m_8639798();
    }

    private void m_9021667(ItemStack itemStack) {
        if (!itemStack.isEmpty() && !this.world.isClient) {
            ItemEntity itemEntity = new ItemEntity(this.world, this.x + this.getLookVector().x, this.y + 1.0, this.z + this.getLookVector().z, itemStack);
            itemEntity.setPickUpDelay(40);
            itemEntity.setThrower(this.getUuid());
            this.playSound(SoundEvents.f_7107102, 1.0F, 1.0F);
            this.world.addEntity(itemEntity);
        }
    }

    private void m_9791566(ItemStack itemStack) {
        ItemEntity itemEntity = new ItemEntity(this.world, this.x, this.y, this.z, itemStack);
        this.world.addEntity(itemEntity);
    }

    @Override
    protected void updateInventory(ItemEntity itemEntity) {
        ItemStack itemStack = itemEntity.getItem();
        if (this.canHoldItem(itemStack)) {
            int i = itemStack.getSize();
            if (i > 1) {
                this.m_9791566(itemStack.split(i - 1));
            }

            this.m_9021667(this.getEquipment(EquipmentSlot.MAIN_HAND));
            this.setEquipment(EquipmentSlot.MAIN_HAND, itemStack.split(1));
            this.handDropChances[EquipmentSlot.MAIN_HAND.getId()] = 2.0F;
            this.sendPickup(itemEntity, itemStack.getSize());
            itemEntity.remove();
            this.f_4488338 = 0;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isLocallyControlled()) {
            boolean bl = this.isInWater();
            if (bl || this.getAttackTarget() != null || this.world.isThundering()) {
                this.m_7119999();
            }

            if (bl || this.isSleeping()) {
                this.m_9323446(false);
            }

            if (this.m_2799996() && this.world.random.nextFloat() < 0.2F) {
                BlockPos blockPos = new BlockPos(this.x, this.y, this.z);
                BlockState blockState = this.world.getBlockState(blockPos);
                this.world.m_5097261(2001, blockPos, Block.serialize(blockState));
            }
        }

        this.f_6727829 = this.f_9136742;
        if (this.m_0578231()) {
            this.f_9136742 = this.f_9136742 + (1.0F - this.f_9136742) * 0.4F;
        } else {
            this.f_9136742 = this.f_9136742 + (0.0F - this.f_9136742) * 0.4F;
        }

        this.f_4016620 = this.f_4093528;
        if (this.m_5214707()) {
            this.f_4093528 += 0.2F;
            if (this.f_4093528 > 3.0F) {
                this.f_4093528 = 3.0F;
            }
        } else {
            this.f_4093528 = 0.0F;
        }
    }

    @Override
    public boolean isBreedingItem(ItemStack itemStack) {
        return itemStack.getItem() == Items.SWEET_BERRIES;
    }

    @Override
    protected void m_7999798(PlayerEntity playerEntity, PassiveEntity passiveEntity) {
        ((C_6710431)passiveEntity).m_6864257(playerEntity.getUuid());
    }

    public boolean m_7801500() {
        return this.m_3357246(16);
    }

    public void m_3161276(boolean bl) {
        this.m_5986095(16, bl);
    }

    public boolean m_6014911() {
        return this.f_4093528 == 3.0F;
    }

    public void m_6975091(boolean bl) {
        this.m_5986095(4, bl);
    }

    public boolean m_5214707() {
        return this.m_3357246(4);
    }

    public void m_6298017(boolean bl) {
        this.m_5986095(8, bl);
    }

    public boolean m_0578231() {
        return this.m_3357246(8);
    }

    @Override
    public void setAttackTarget(@Nullable LivingEntity livingEntity) {
        if (this.m_3045464() && livingEntity == null) {
            this.m_5937358(false);
        }

        super.setAttackTarget(livingEntity);
    }

    @Environment(EnvType.CLIENT)
    public float m_0745143(float f) {
        return MathHelper.m_0266501(f, this.f_6727829, this.f_9136742) * 0.11F * (float) Math.PI;
    }

    @Environment(EnvType.CLIENT)
    public float m_3828221(float f) {
        return MathHelper.m_0266501(f, this.f_4016620, this.f_4093528);
    }

    @Override
    public void takeFallDamage(float f, float g) {
        int i = MathHelper.ceil((f - 5.0F) * g);
        if (i > 0) {
            this.takeDamage(DamageSource.FALL, i);
            if (this.hasPassengers()) {
                for (Entity entity : this.getAllUniquePassengers()) {
                    entity.takeDamage(DamageSource.FALL, i);
                }
            }

            BlockState blockState = this.world.getBlockState(new BlockPos(this.x, this.y - 0.2 - this.lastYaw, this.z));
            if (!blockState.isAir() && !this.isSilent()) {
                BlockSounds blockSounds = blockState.m_2759403();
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

    private void m_7119999() {
        this.m_5162198(false);
    }

    private void m_6283300() {
        this.m_6298017(false);
        this.m_6975091(false);
        this.m_9323446(false);
        this.m_5162198(false);
        this.m_5937358(false);
        this.m_1828769(false);
    }

    private boolean m_2008193() {
        return !this.isSleeping() && !this.m_6056360() && !this.m_2799996();
    }

    @Override
    public void playAmbientSound() {
        SoundEvent soundEvent = this.getAmbientSound();
        if (soundEvent == SoundEvents.f_0000380) {
            this.playSound(soundEvent, 2.0F, this.getSoundPitch());
        } else {
            super.playAmbientSound();
        }
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        if (this.isSleeping()) {
            return SoundEvents.f_8584511;
        }

        if (!this.world.isSunny() && this.random.nextFloat() < 0.1F) {
            List<PlayerEntity> list = this.world.m_1263396(PlayerEntity.class, this.getShape().grown(16.0, 16.0, 16.0), EntityFilter.NOT_SPECTATOR);
            if (list.isEmpty()) {
                return SoundEvents.f_0000380;
            }
        }

        return SoundEvents.f_1013815;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.f_6664538;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.f_8105402;
    }

    private boolean m_4658082(UUID uUID) {
        return this.m_5358850().contains(uUID);
    }

    @Override
    protected void m_6911118(DamageSource damageSource) {
        ItemStack itemStack = this.getEquipment(EquipmentSlot.MAIN_HAND);
        if (!itemStack.isEmpty()) {
            this.dropItem(itemStack);
            this.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
        }

        super.m_6911118(damageSource);
    }

    public static boolean m_8485960(C_6710431 c_6710431, LivingEntity livingEntity) {
        double d = livingEntity.z - c_6710431.z;
        double e = livingEntity.x - c_6710431.x;
        double f = d / e;
        int i = 6;

        for (int j = 0; j < 6; j++) {
            double g = f == 0.0 ? 0.0 : d * (j / 6.0F);
            double h = f == 0.0 ? e * (j / 6.0F) : g / f;

            for (int k = 1; k < 4; k++) {
                if (!c_6710431.world.getBlockState(new BlockPos(c_6710431.x + h, c_6710431.y + k, c_6710431.z + g)).getMaterial().isReplaceable()) {
                    return false;
                }
            }
        }

        return true;
    }

    class C_0093866 extends MovementControl {
        public C_0093866() {
            super(C_6710431.this);
        }

        @Override
        public void tick() {
            if (C_6710431.this.m_2008193()) {
                super.tick();
            }
        }
    }

    class C_0455928 extends EscapeDangerGoal {
        public C_0455928(double d) {
            super(C_6710431.this, d);
        }

        @Override
        public boolean canStart() {
            return !C_6710431.this.m_3045464() && super.canStart();
        }
    }

    class C_0672537 extends ActiveTargetGoal<LivingEntity> {
        @Nullable
        private LivingEntity f_9423514;
        private LivingEntity f_7933574;
        private int f_8844525;

        public C_0672537(Class<LivingEntity> class_, boolean bl, boolean bl2, Predicate<LivingEntity> predicate) {
            super(C_6710431.this, class_, 10, bl, bl2, predicate);
        }

        @Override
        public boolean canStart() {
            if (this.chanceToStartGoal > 0 && this.mob.getRandom().nextInt(this.chanceToStartGoal) != 0) {
                return false;
            }

            for (UUID uUID : C_6710431.this.m_5358850()) {
                if (uUID != null && C_6710431.this.world instanceof ServerWorld) {
                    Entity entity = ((ServerWorld)C_6710431.this.world).getEntity(uUID);
                    if (entity instanceof LivingEntity) {
                        LivingEntity livingEntity = (LivingEntity)entity;
                        this.f_7933574 = livingEntity;
                        this.f_9423514 = livingEntity.getAttacker();
                        int i = livingEntity.getLastAttackedTime();
                        return i != this.f_8844525 && this.canTarget(this.f_9423514, C_8688443.f_1903911);
                    }
                }
            }

            return false;
        }

        @Override
        public void start() {
            C_6710431.this.setAttackTarget(this.f_9423514);
            this.target = this.f_9423514;
            if (this.f_7933574 != null) {
                this.f_8844525 = this.f_7933574.getLastAttackedTime();
            }

            C_6710431.this.playSound(SoundEvents.f_1517830, 1.0F, 1.0F);
            C_6710431.this.m_5937358(true);
            C_6710431.this.m_7119999();
            super.start();
        }
    }

    public class C_0811561 extends net.minecraft.entity.ai.control.LookControl {
        public C_0811561() {
            super(C_6710431.this);
        }

        @Override
        public void tick() {
            if (!C_6710431.this.isSleeping()) {
                super.tick();
            }
        }

        @Override
        protected boolean m_9304001() {
            return !C_6710431.this.m_7801500() && !C_6710431.this.m_5214707() && !C_6710431.this.m_0578231() & !C_6710431.this.m_2799996();
        }
    }

    public class C_1081953 implements Predicate<LivingEntity> {
        public boolean test(LivingEntity livingEntity) {
            if (livingEntity instanceof C_6710431) {
                return false;
            } else if (livingEntity instanceof ChickenEntity || livingEntity instanceof RabbitEntity || livingEntity instanceof MonsterEntity) {
                return true;
            } else if (livingEntity instanceof TameableEntity) {
                return !((TameableEntity)livingEntity).isTamed();
            } else if (!(livingEntity instanceof PlayerEntity) || !livingEntity.isSpectator() && !((PlayerEntity)livingEntity).isCreative()) {
                return C_6710431.this.m_4658082(livingEntity.getUuid()) ? false : !livingEntity.isSleeping() && !livingEntity.isSneaking();
            } else {
                return false;
            }
        }
    }

    public enum C_1247161 {
        f_3414106(
            0,
            "red",
            Biomes.TAIGA,
            Biomes.TAIGA_HILLS,
            Biomes.MUTATED_TAIGA,
            Biomes.REDWOOD_TAIGA,
            Biomes.MUTATED_REDWOOD_TAIGA,
            Biomes.REDWOOD_TAIGA_HILLS,
            Biomes.MUTATED_REDWOOD_TAIGA_HILLS
        ),
        f_3076194(1, "snow", Biomes.TAIGA_COLD, Biomes.TAIGA_COLD_HILLS, Biomes.MUTATED_TAIGA_COLD);

        private static final C_6710431.C_1247161[] f_9794923 = Arrays.stream(values())
            .sorted(Comparator.comparingInt(C_6710431.C_1247161::m_1724432))
            .toArray(C_6710431.C_1247161[]::new);
        private static final Map<String, C_6710431.C_1247161> f_9343911 = Arrays.stream(values())
            .collect(Collectors.toMap(C_6710431.C_1247161::m_4292895, c_1247161 -> (C_6710431.C_1247161)c_1247161));
        private final int f_3741877;
        private final String f_8518093;
        private final List<Biome> f_5865439;

        C_1247161(int i, String string, Biome... biomes) {
            this.f_3741877 = i;
            this.f_8518093 = string;
            this.f_5865439 = Arrays.asList(biomes);
        }

        public String m_4292895() {
            return this.f_8518093;
        }

        public List<Biome> m_8470291() {
            return this.f_5865439;
        }

        public int m_1724432() {
            return this.f_3741877;
        }

        public static C_6710431.C_1247161 m_4258468(String string) {
            return f_9343911.getOrDefault(string, f_3414106);
        }

        public static C_6710431.C_1247161 m_4456453(int i) {
            if (i < 0 || i > f_9794923.length) {
                i = 0;
            }

            return f_9794923[i];
        }

        public static C_6710431.C_1247161 m_5560504(Biome biome) {
            return f_3076194.m_8470291().contains(biome) ? f_3076194 : f_3414106;
        }
    }

    class C_1514065 extends FollowParentGoal {
        private final C_6710431 f_8480000;

        public C_1514065(C_6710431 c_6710431, double d) {
            super(c_6710431, d);
            this.f_8480000 = c_6710431;
        }

        @Override
        public boolean canStart() {
            return !this.f_8480000.m_3045464() && super.canStart();
        }

        @Override
        public boolean shouldContinue() {
            return !this.f_8480000.m_3045464() && super.shouldContinue();
        }

        @Override
        public void start() {
            this.f_8480000.m_6283300();
            super.start();
        }
    }

    abstract class C_1878031 extends Goal {
        private final C_8688443 f_5107927 = new C_8688443().m_6070274(12.0).m_4720291().m_9525494(C_6710431.this.new C_1081953());

        private C_1878031() {
        }

        protected boolean m_6227169() {
            BlockPos blockPos = new BlockPos(C_6710431.this);
            return !C_6710431.this.world.hasSkyAccess(blockPos) && C_6710431.this.m_1135392(blockPos) >= 0.0F;
        }

        protected boolean m_5129308() {
            return !C_6710431.this.world
                .m_8888128(LivingEntity.class, this.f_5107927, C_6710431.this, C_6710431.this.getShape().grown(12.0, 6.0, 12.0))
                .isEmpty();
        }
    }

    class C_2104111 extends SwimGoal {
        public C_2104111() {
            super(C_6710431.this);
        }

        @Override
        public void start() {
            super.start();
            C_6710431.this.m_6283300();
        }

        @Override
        public boolean canStart() {
            return C_6710431.this.isInWater() && C_6710431.this.m_7604535() > 0.25 || C_6710431.this.isInLava();
        }
    }

    class C_2173880 extends C_6710431.C_1878031 {
        private int f_4628517 = C_6710431.this.random.nextInt(140);

        public C_2173880() {
            this.setControls(EnumSet.of(Goal.C_6614172.f_0740888, Goal.C_6614172.f_7007310, Goal.C_6614172.f_8551593));
        }

        @Override
        public boolean canStart() {
            return C_6710431.this.sidewaysSpeed == 0.0F && C_6710431.this.verticalSpeed == 0.0F && C_6710431.this.forwardSpeed == 0.0F
                ? this.m_1527383() || C_6710431.this.isSleeping()
                : false;
        }

        @Override
        public boolean shouldContinue() {
            return this.m_1527383();
        }

        private boolean m_1527383() {
            if (this.f_4628517 > 0) {
                this.f_4628517--;
                return false;
            } else {
                return C_6710431.this.world.isSunny() && this.m_6227169() && !this.m_5129308();
            }
        }

        @Override
        public void stop() {
            this.f_4628517 = C_6710431.this.random.nextInt(140);
            C_6710431.this.m_6283300();
        }

        @Override
        public void start() {
            C_6710431.this.m_9323446(false);
            C_6710431.this.m_6975091(false);
            C_6710431.this.m_6298017(false);
            C_6710431.this.setJumping(false);
            C_6710431.this.m_5162198(true);
            C_6710431.this.getNavigation().stop();
            C_6710431.this.getMovementControl().update(C_6710431.this.x, C_6710431.this.y, C_6710431.this.z, 0.0);
        }
    }

    class C_3198485 extends Goal {
        public C_3198485() {
            this.setControls(EnumSet.of(Goal.C_6614172.f_0740888, Goal.C_6614172.f_7007310));
        }

        @Override
        public boolean canStart() {
            if (C_6710431.this.isSleeping()) {
                return false;
            }

            LivingEntity livingEntity = C_6710431.this.getAttackTarget();
            return livingEntity != null
                && livingEntity.isAlive()
                && C_6710431.f_0934442.test(livingEntity)
                && C_6710431.this.squaredDistanceTo(livingEntity) > 36.0
                && !C_6710431.this.m_5214707()
                && !C_6710431.this.m_0578231()
                && !C_6710431.this.jumping;
        }

        @Override
        public void start() {
            C_6710431.this.m_9323446(false);
            C_6710431.this.m_1828769(false);
        }

        @Override
        public void stop() {
            LivingEntity livingEntity = C_6710431.this.getAttackTarget();
            if (livingEntity != null && C_6710431.m_8485960(C_6710431.this, livingEntity)) {
                C_6710431.this.m_6298017(true);
                C_6710431.this.m_6975091(true);
                C_6710431.this.getNavigation().stop();
                C_6710431.this.getLookControl().setLookatValues(livingEntity, C_6710431.this.getMaxHeadRotation(), C_6710431.this.getLookPitchSpeed());
            } else {
                C_6710431.this.m_6298017(false);
                C_6710431.this.m_6975091(false);
            }
        }

        @Override
        public void tick() {
            LivingEntity livingEntity = C_6710431.this.getAttackTarget();
            C_6710431.this.getLookControl().setLookatValues(livingEntity, C_6710431.this.getMaxHeadRotation(), C_6710431.this.getLookPitchSpeed());
            if (C_6710431.this.squaredDistanceTo(livingEntity) <= 36.0) {
                C_6710431.this.m_6298017(true);
                C_6710431.this.m_6975091(true);
                C_6710431.this.getNavigation().stop();
            } else {
                C_6710431.this.getNavigation().moveTo(livingEntity, 1.5);
            }
        }
    }

    public class C_4895538 extends C_7188936 {
        @Override
        public boolean canStart() {
            if (!C_6710431.this.m_6014911()) {
                return false;
            }

            LivingEntity livingEntity = C_6710431.this.getAttackTarget();
            if (livingEntity != null && livingEntity.isAlive()) {
                if (livingEntity.getMovementDirection() != livingEntity.getHorizontalFacing()) {
                    return false;
                }

                boolean bl = C_6710431.m_8485960(C_6710431.this, livingEntity);
                if (!bl) {
                    C_6710431.this.getNavigation().findPath(livingEntity, 0);
                    C_6710431.this.m_6975091(false);
                    C_6710431.this.m_6298017(false);
                }

                return bl;
            } else {
                return false;
            }
        }

        @Override
        public boolean shouldContinue() {
            LivingEntity livingEntity = C_6710431.this.getAttackTarget();
            if (livingEntity != null && livingEntity.isAlive()) {
                double d = C_6710431.this.m_9899189().y;
                return (!(d * d < 0.05F) || !(Math.abs(C_6710431.this.pitch) < 15.0F) || !C_6710431.this.onGround) && !C_6710431.this.m_2799996();
            } else {
                return false;
            }
        }

        @Override
        public boolean canStop() {
            return false;
        }

        @Override
        public void start() {
            C_6710431.this.setJumping(true);
            C_6710431.this.m_3161276(true);
            C_6710431.this.m_6298017(false);
            LivingEntity livingEntity = C_6710431.this.getAttackTarget();
            C_6710431.this.getLookControl().setLookatValues(livingEntity, 60.0F, 30.0F);
            Vec3d vec3d = new Vec3d(livingEntity.x - C_6710431.this.x, livingEntity.y - C_6710431.this.y, livingEntity.z - C_6710431.this.z).normalize();
            C_6710431.this.m_5189207(C_6710431.this.m_9899189().add(vec3d.x * 0.8, 0.9, vec3d.z * 0.8));
            C_6710431.this.getNavigation().stop();
        }

        @Override
        public void stop() {
            C_6710431.this.m_6975091(false);
            C_6710431.this.f_4093528 = 0.0F;
            C_6710431.this.f_4016620 = 0.0F;
            C_6710431.this.m_6298017(false);
            C_6710431.this.m_3161276(false);
        }

        @Override
        public void tick() {
            LivingEntity livingEntity = C_6710431.this.getAttackTarget();
            if (livingEntity != null) {
                C_6710431.this.getLookControl().setLookatValues(livingEntity, 60.0F, 30.0F);
            }

            if (!C_6710431.this.m_2799996()) {
                Vec3d vec3d = C_6710431.this.m_9899189();
                if (vec3d.y * vec3d.y < 0.03F && C_6710431.this.pitch != 0.0F) {
                    C_6710431.this.pitch = this.m_1437338(C_6710431.this.pitch, 0.0F, 0.2F);
                } else {
                    double d = Math.sqrt(Entity.m_5371521(vec3d));
                    double e = Math.signum(-vec3d.y) * Math.acos(d / vec3d.length()) * 180.0F / (float)Math.PI;
                    C_6710431.this.pitch = (float)e;
                }
            }

            if (livingEntity != null && C_6710431.this.distanceTo(livingEntity) <= 2.0F) {
                C_6710431.this.tryDamage(livingEntity);
            } else if (C_6710431.this.pitch > 0.0F
                && C_6710431.this.onGround
                && (float)C_6710431.this.m_9899189().y != 0.0F
                && C_6710431.this.world.getBlockState(new BlockPos(C_6710431.this)).getBlock() == Blocks.SNOW_LAYER) {
                C_6710431.this.pitch = 60.0F;
                C_6710431.this.setAttackTarget(null);
                C_6710431.this.m_1828769(true);
            }
        }
    }

    class C_5109045 extends Goal {
        public C_5109045() {
            this.setControls(EnumSet.of(Goal.C_6614172.f_0740888));
        }

        @Override
        public boolean canStart() {
            if (!C_6710431.this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty()) {
                return false;
            }

            if (C_6710431.this.getAttackTarget() != null || C_6710431.this.getAttacker() != null) {
                return false;
            }

            if (!C_6710431.this.m_2008193()) {
                return false;
            }

            if (C_6710431.this.getRandom().nextInt(10) != 0) {
                return false;
            }

            List<ItemEntity> list = C_6710431.this.world.m_1263396(ItemEntity.class, C_6710431.this.getShape().grown(8.0, 8.0, 8.0), C_6710431.f_7810833);
            return !list.isEmpty() && C_6710431.this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty();
        }

        @Override
        public void tick() {
            List<ItemEntity> list = C_6710431.this.world.m_1263396(ItemEntity.class, C_6710431.this.getShape().grown(8.0, 8.0, 8.0), C_6710431.f_7810833);
            ItemStack itemStack = C_6710431.this.getEquipment(EquipmentSlot.MAIN_HAND);
            if (itemStack.isEmpty() && !list.isEmpty()) {
                C_6710431.this.getNavigation().moveTo(list.get(0), 1.2F);
            }
        }

        @Override
        public void start() {
            List<ItemEntity> list = C_6710431.this.world.m_1263396(ItemEntity.class, C_6710431.this.getShape().grown(8.0, 8.0, 8.0), C_6710431.f_7810833);
            if (!list.isEmpty()) {
                C_6710431.this.getNavigation().moveTo(list.get(0), 1.2F);
            }
        }
    }

    public class C_6040834 extends GoToBlockGoal {
        protected int f_7854540;

        public C_6040834(double d, int i, int j) {
            super(C_6710431.this, d, i, j);
        }

        @Override
        public double getDesiredDistanceToTarget() {
            return 2.0;
        }

        @Override
        public boolean shouldResetPath() {
            return this.activeTicks % 100 == 0;
        }

        @Override
        protected boolean isValidTarget(WorldView worldView, BlockPos blockPos) {
            BlockState blockState = worldView.getBlockState(blockPos);
            return blockState.getBlock() == Blocks.SWEET_BERRY_BUSH && blockState.get(BerryBushBlock.AGE) >= 2;
        }

        @Override
        public void tick() {
            if (this.hasReachedTarget()) {
                if (this.f_7854540 >= 40) {
                    this.m_4876757();
                } else {
                    this.f_7854540++;
                }
            } else if (!this.hasReachedTarget() && C_6710431.this.random.nextFloat() < 0.05F) {
                C_6710431.this.playSound(SoundEvents.f_1954116, 1.0F, 1.0F);
            }

            super.tick();
        }

        protected void m_4876757() {
            if (C_6710431.this.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING)) {
                BlockState blockState = C_6710431.this.world.getBlockState(this.target);
                if (blockState.getBlock() == Blocks.SWEET_BERRY_BUSH) {
                    int i = blockState.get(BerryBushBlock.AGE);
                    blockState.set(BerryBushBlock.AGE, 1);
                    int j = 1 + C_6710431.this.world.random.nextInt(2) + (i == 3 ? 1 : 0);
                    ItemStack itemStack = C_6710431.this.getEquipment(EquipmentSlot.MAIN_HAND);
                    if (itemStack.isEmpty()) {
                        C_6710431.this.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(Items.SWEET_BERRIES));
                        j--;
                    }

                    if (j > 0) {
                        Block.dropItem(C_6710431.this.world, this.target, new ItemStack(Items.SWEET_BERRIES, j));
                    }

                    C_6710431.this.playSound(SoundEvents.f_2689278, 1.0F, 1.0F);
                    C_6710431.this.world.setBlockState(this.target, blockState.set(BerryBushBlock.AGE, 1), 2);
                }
            }
        }

        @Override
        public boolean canStart() {
            return !C_6710431.this.isSleeping() && super.canStart();
        }

        @Override
        public void start() {
            this.f_7854540 = 0;
            C_6710431.this.m_9323446(false);
            super.start();
        }
    }

    class C_6222634 extends C_2593738 {
        public C_6222634(int i, int j) {
            super(C_6710431.this, j);
        }

        @Override
        public void start() {
            C_6710431.this.m_6283300();
            super.start();
        }

        @Override
        public boolean canStart() {
            return super.canStart() && this.m_6885991();
        }

        @Override
        public boolean shouldContinue() {
            return super.shouldContinue() && this.m_6885991();
        }

        private boolean m_6885991() {
            return !C_6710431.this.isSleeping() && !C_6710431.this.m_6056360() && !C_6710431.this.m_3045464() && C_6710431.this.getAttackTarget() == null;
        }
    }

    public static class C_6705172 implements EntityData {
        public final C_6710431.C_1247161 f_4649234;
        public int f_1698872;

        public C_6705172(C_6710431.C_1247161 c_1247161) {
            this.f_4649234 = c_1247161;
        }
    }

    class C_6982856 extends LookAtEntityGoal {
        public C_6982856(MobEntity mobEntity, Class<? extends LivingEntity> class_, float f) {
            super(mobEntity, class_, f);
        }

        @Override
        public boolean canStart() {
            return super.canStart() && !C_6710431.this.m_2799996() && !C_6710431.this.m_0578231();
        }

        @Override
        public boolean shouldContinue() {
            return super.shouldContinue() && !C_6710431.this.m_2799996() && !C_6710431.this.m_0578231();
        }
    }

    class C_8080399 extends EscapeSunlightGoal {
        private int f_3753385 = 100;

        public C_8080399(double d) {
            super(C_6710431.this, d);
        }

        @Override
        public boolean canStart() {
            if (C_6710431.this.isSleeping() || this.entity.getAttackTarget() != null) {
                return false;
            } else if (C_6710431.this.world.isThundering()) {
                return true;
            } else if (this.f_3753385 > 0) {
                this.f_3753385--;
                return false;
            } else {
                this.f_3753385 = 100;
                BlockPos blockPos = new BlockPos(this.entity);
                return C_6710431.this.world.isSunny()
                    && C_6710431.this.world.hasSkyAccess(blockPos)
                    && !((ServerWorld)C_6710431.this.world).m_9130187(blockPos)
                    && this.m_8813593();
            }
        }

        @Override
        public void start() {
            C_6710431.this.m_6283300();
            super.start();
        }
    }

    class C_8280602 extends AnimalBreedGoal {
        public C_8280602(double d) {
            super(C_6710431.this, d);
        }

        @Override
        public void start() {
            ((C_6710431)this.animal).m_6283300();
            ((C_6710431)this.mate).m_6283300();
            super.start();
        }

        @Override
        protected void breed() {
            C_6710431 c_6710431 = (C_6710431)this.animal.makeChild(this.mate);
            if (c_6710431 != null) {
                ServerPlayerEntity serverPlayerEntity = this.animal.getLoveCausingPlayer();
                ServerPlayerEntity serverPlayerEntity2 = this.mate.getLoveCausingPlayer();
                ServerPlayerEntity serverPlayerEntity3 = serverPlayerEntity;
                if (serverPlayerEntity != null) {
                    c_6710431.m_6864257(serverPlayerEntity.getUuid());
                } else {
                    serverPlayerEntity3 = serverPlayerEntity2;
                }

                if (serverPlayerEntity2 != null && serverPlayerEntity != serverPlayerEntity2) {
                    c_6710431.m_6864257(serverPlayerEntity2.getUuid());
                }

                if (serverPlayerEntity3 != null) {
                    serverPlayerEntity3.incrementStat(Stats.ANIMALS_BRED);
                    CriterionTriggers.BRED_ANIMALS.run(serverPlayerEntity3, this.animal, this.mate, c_6710431);
                }

                int i = 6000;
                this.animal.setBreedingAge(6000);
                this.mate.setBreedingAge(6000);
                this.animal.resetLoveTicks();
                this.mate.resetLoveTicks();
                c_6710431.setBreedingAge(-24000);
                c_6710431.setPositionAndAngles(this.animal.x, this.animal.y, this.animal.z, 0.0F, 0.0F);
                this.world.addEntity(c_6710431);
                this.world.doEntityEvent(this.animal, (byte)18);
                if (this.world.getGameRules().getBoolean(GameRules.DO_MOB_LOOT)) {
                    this.world
                        .addEntity(new ExperienceOrbEntity(this.world, this.animal.x, this.animal.y, this.animal.z, this.animal.getRandom().nextInt(7) + 1));
                }
            }
        }
    }

    class C_8329482 extends C_6710431.C_1878031 {
        private double f_7454702;
        private double f_4173022;
        private int f_4593673;
        private int f_2595722;

        public C_8329482() {
            this.setControls(EnumSet.of(Goal.C_6614172.f_0740888, Goal.C_6614172.f_7007310));
        }

        @Override
        public boolean canStart() {
            return C_6710431.this.getAttacker() == null
                && C_6710431.this.getRandom().nextFloat() < 0.02F
                && !C_6710431.this.isSleeping()
                && C_6710431.this.getAttackTarget() == null
                && C_6710431.this.getNavigation().isDone()
                && !this.m_5129308()
                && !C_6710431.this.m_7801500()
                && !C_6710431.this.m_5214707();
        }

        @Override
        public boolean shouldContinue() {
            return this.f_2595722 > 0;
        }

        @Override
        public void start() {
            this.m_7389518();
            this.f_2595722 = 2 + C_6710431.this.getRandom().nextInt(3);
            C_6710431.this.m_9323446(true);
            C_6710431.this.getNavigation().stop();
        }

        @Override
        public void stop() {
            C_6710431.this.m_9323446(false);
        }

        @Override
        public void tick() {
            this.f_4593673--;
            if (this.f_4593673 <= 0) {
                this.f_2595722--;
                this.m_7389518();
            }

            C_6710431.this.getLookControl()
                .lookAt(
                    C_6710431.this.x + this.f_7454702,
                    C_6710431.this.y + C_6710431.this.getEyeHeight(),
                    C_6710431.this.z + this.f_4173022,
                    C_6710431.this.getMaxHeadRotation(),
                    C_6710431.this.getLookPitchSpeed()
                );
        }

        private void m_7389518() {
            double d = (Math.PI * 2) * C_6710431.this.getRandom().nextDouble();
            this.f_7454702 = Math.cos(d);
            this.f_4173022 = Math.sin(d);
            this.f_4593673 = 80 + C_6710431.this.getRandom().nextInt(20);
        }
    }

    class C_9016947 extends MeleeAttackGoal {
        public C_9016947(double d, boolean bl) {
            super(C_6710431.this, d, bl);
        }

        @Override
        protected void tryAttack(LivingEntity livingEntity, double d) {
            double e = this.getReach(livingEntity);
            if (d <= e && this.attackCooldown <= 0) {
                this.attackCooldown = 20;
                this.entity.tryDamage(livingEntity);
                C_6710431.this.playSound(SoundEvents.f_9769196, 1.0F, 1.0F);
            }
        }

        @Override
        public void start() {
            C_6710431.this.m_6298017(false);
            super.start();
        }

        @Override
        public boolean canStart() {
            return !C_6710431.this.m_6056360()
                && !C_6710431.this.isSleeping()
                && !C_6710431.this.m_5214707()
                && !C_6710431.this.m_2799996()
                && super.canStart();
        }
    }

    class C_9981121 extends Goal {
        int f_3309495;

        public C_9981121() {
            this.setControls(EnumSet.of(Goal.C_6614172.f_7007310, Goal.C_6614172.f_8551593, Goal.C_6614172.f_0740888));
        }

        @Override
        public boolean canStart() {
            return C_6710431.this.m_2799996();
        }

        @Override
        public boolean shouldContinue() {
            return this.canStart() && this.f_3309495 > 0;
        }

        @Override
        public void start() {
            this.f_3309495 = 40;
        }

        @Override
        public void stop() {
            C_6710431.this.m_1828769(false);
        }

        @Override
        public void tick() {
            this.f_3309495--;
        }
    }
}

